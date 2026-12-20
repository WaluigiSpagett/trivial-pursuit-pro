package app.trivialpursuit.quizpro.data

import android.content.Context
import app.trivialpursuit.quizpro.model.PlayerWedgeState
import app.trivialpursuit.quizpro.model.TriviaQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class TriviaRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun loadQuestions(): List<TriviaQuestion> = withContext(Dispatchers.IO) {
        context.assets.open(ASSETS_FILE).bufferedReader(Charsets.UTF_8).use { reader ->
            json.decodeFromString<List<TriviaQuestion>>(reader.readText())
        }
    }

    fun loadSeenIds(): Set<String> {
        return prefs.getStringSet(KEY_SEEN_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun saveSeenIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_SEEN_IDS, HashSet(ids)).apply()
    }

    fun loadPlayers(): List<PlayerWedgeState> {
        val raw = prefs.getString(KEY_PLAYERS, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                val decoded = json.decodeFromString<List<PlayerWedgeState>>(raw)
                if (decoded.isNotEmpty()) return decoded
            }
        }
        return listOf(
            PlayerWedgeState(id = "p1", name = "Player 1"),
            PlayerWedgeState(id = "p2", name = "Player 2"),
        )
    }

    fun savePlayers(players: List<PlayerWedgeState>) {
        val encoded = json.encodeToString(players)
        prefs.edit().putString(KEY_PLAYERS, encoded).apply()
    }

    companion object {
        private const val PREFS_NAME = "trivial_pursuit_pro_prefs"
        private const val ASSETS_FILE = "questions.json"
        private const val KEY_SEEN_IDS = "seen_question_ids_v1"
        private const val KEY_PLAYERS = "wedge_players_v1"
    }
}
