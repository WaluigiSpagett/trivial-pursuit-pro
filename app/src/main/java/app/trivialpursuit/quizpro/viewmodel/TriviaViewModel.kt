package app.trivialpursuit.quizpro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.trivialpursuit.quizpro.data.DeckEngine
import app.trivialpursuit.quizpro.data.TriviaRepository
import app.trivialpursuit.quizpro.model.CategoryCount
import app.trivialpursuit.quizpro.model.DifficultyFilter
import app.trivialpursuit.quizpro.model.EraFilter
import app.trivialpursuit.quizpro.model.FullCardEntry
import app.trivialpursuit.quizpro.model.PlayMode
import app.trivialpursuit.quizpro.model.PlayerWedgeState
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.model.TriviaQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TriviaUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val mode: PlayMode = PlayMode.SINGLE_COLOUR,
    val eraFilter: EraFilter = EraFilter.ALL,
    val difficultyFilter: DifficultyFilter = DifficultyFilter.STANDARD,
    val activeCategory: TriviaCategory? = null,
    val currentQuestion: TriviaQuestion? = null,
    val isFlipped: Boolean = false,
    val drawCounter: Int = 0,
    val fullCardNumber: Int = 0,
    val fullCardEntries: List<FullCardEntry> = emptyList(),
    val isFullCardFlipped: Boolean = false,
    val categoryCounts: Map<TriviaCategory, CategoryCount> = emptyMap(),
    val totalCounts: CategoryCount = CategoryCount(0, 0),
    val players: List<PlayerWedgeState> = emptyList(),
    val bannerMessage: String? = null,
)

class TriviaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TriviaRepository(application.applicationContext)
    private var deckEngine: DeckEngine? = null

    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    init {
        loadDeck()
    }

    private fun loadDeck() {
        viewModelScope.launch {
            runCatching {
                val questions = repository.loadQuestions()
                val seenIds = repository.loadSeenIds()
                val players = repository.loadPlayers()
                val engine = DeckEngine(allQuestions = questions, initialSeenIds = seenIds)
                engine.setFilters(EraFilter.ALL, DifficultyFilter.STANDARD)
                deckEngine = engine

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = null,
                        categoryCounts = engine.categoryCounts(),
                        totalCounts = engine.totalCounts(),
                        players = players,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = err.message ?: "Failed to load question bank",
                    )
                }
            }
        }
    }

    fun selectCategory(category: TriviaCategory) {
        val engine = deckEngine ?: return
        val currentId = _uiState.value.currentQuestion?.id
        val result = engine.drawNext(category = category, avoidQuestionId = currentId)
        if (result.question == null) {
            _uiState.update {
                it.copy(bannerMessage = "No ${category.displayName} questions match this filter.")
            }
            return
        }

        repository.saveSeenIds(engine.getSeenIds())
        _uiState.update {
            it.copy(
                activeCategory = category,
                currentQuestion = result.question,
                isFlipped = false,
                drawCounter = it.drawCounter + 1,
                categoryCounts = engine.categoryCounts(),
                totalCounts = engine.totalCounts(),
                bannerMessage = if (result.reshuffledCategory) {
                    "All ${category.displayName} cards seen — reshuffled!"
                } else {
                    null
                },
            )
        }
    }

    fun nextInCurrentCategory() {
        val cat = _uiState.value.activeCategory ?: return
        selectCategory(cat)
    }

    fun rollRandomCategory() {
        val engine = deckEngine ?: return
        val picked = engine.pickRandomCategory()
        selectCategory(picked)
    }

    fun setFlipped(flipped: Boolean) {
        if (_uiState.value.currentQuestion == null) return
        _uiState.update { it.copy(isFlipped = flipped) }
    }

    fun toggleFlip() {
        if (_uiState.value.currentQuestion == null) return
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun setMode(mode: PlayMode) {
        _uiState.update { it.copy(mode = mode) }
        if (mode == PlayMode.FULL_SIX_CARD && _uiState.value.fullCardEntries.isEmpty()) {
            drawFullSixCard()
        }
    }

    fun drawFullSixCard() {
        val engine = deckEngine ?: return
        var anyReshuffled = false
        val entries = TriviaCategory.entries.map { cat ->
            val prevId = _uiState.value.fullCardEntries.firstOrNull { it.category == cat }?.question?.id
            val draw = engine.drawNext(category = cat, avoidQuestionId = prevId)
            if (draw.reshuffledCategory) anyReshuffled = true
            FullCardEntry(category = cat, question = draw.question)
        }
        repository.saveSeenIds(engine.getSeenIds())
        _uiState.update {
            it.copy(
                fullCardNumber = it.fullCardNumber + 1,
                fullCardEntries = entries,
                isFullCardFlipped = false,
                categoryCounts = engine.categoryCounts(),
                totalCounts = engine.totalCounts(),
                bannerMessage = if (anyReshuffled) "Reshuffled completed category deck(s)." else null,
            )
        }
    }

    fun toggleFullCardFlip() {
        if (_uiState.value.fullCardEntries.isEmpty()) return
        _uiState.update { it.copy(isFullCardFlipped = !it.isFullCardFlipped) }
    }

    fun setEraFilter(era: EraFilter) {
        val engine = deckEngine ?: return
        val diff = _uiState.value.difficultyFilter
        engine.setFilters(era, diff)
        _uiState.update {
            it.copy(
                eraFilter = era,
                categoryCounts = engine.categoryCounts(),
                totalCounts = engine.totalCounts(),
            )
        }
        if (_uiState.value.mode == PlayMode.FULL_SIX_CARD) {
            drawFullSixCard()
        }
    }

    fun setDifficultyFilter(difficulty: DifficultyFilter) {
        val engine = deckEngine ?: return
        val era = _uiState.value.eraFilter
        engine.setFilters(era, difficulty)
        _uiState.update {
            it.copy(
                difficultyFilter = difficulty,
                categoryCounts = engine.categoryCounts(),
                totalCounts = engine.totalCounts(),
            )
        }
        if (_uiState.value.mode == PlayMode.FULL_SIX_CARD) {
            drawFullSixCard()
        }
    }

    fun resetDeck() {
        val engine = deckEngine ?: return
        engine.resetAllSeen()
        repository.saveSeenIds(emptySet())
        val totals = engine.totalCounts()
        _uiState.update {
            it.copy(
                categoryCounts = engine.categoryCounts(),
                totalCounts = totals,
                bannerMessage = "Deck reset & freshly shuffled (${totals.total} questions ready).",
            )
        }
    }

    fun addPlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val updated = _uiState.value.players + PlayerWedgeState(
            id = "p_${System.currentTimeMillis()}",
            name = trimmed,
        )
        repository.savePlayers(updated)
        _uiState.update { it.copy(players = updated) }
    }

    fun removePlayer(playerId: String) {
        val updated = _uiState.value.players.filterNot { it.id == playerId }
        repository.savePlayers(updated)
        _uiState.update { it.copy(players = updated) }
    }

    fun toggleWedge(playerId: String, category: TriviaCategory) {
        var completedPlayerName: String? = null
        val updated = _uiState.value.players.map { player ->
            if (player.id != playerId) {
                player
            } else {
                val hasWedge = category.id in player.earnedCategoryIds
                val newWedges = if (hasWedge) {
                    player.earnedCategoryIds - category.id
                } else {
                    player.earnedCategoryIds + category.id
                }
                if (!hasWedge && newWedges.size == TriviaCategory.entries.size) {
                    completedPlayerName = player.name
                }
                player.copy(earnedCategoryIds = newWedges)
            }
        }
        repository.savePlayers(updated)
        _uiState.update {
            it.copy(
                players = updated,
                bannerMessage = completedPlayerName?.let { name -> "$name completed all 6 wedges!" } ?: it.bannerMessage,
            )
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }
}
