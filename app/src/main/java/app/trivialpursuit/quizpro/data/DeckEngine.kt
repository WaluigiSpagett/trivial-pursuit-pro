package app.trivialpursuit.quizpro.data

import app.trivialpursuit.quizpro.model.CategoryCount
import app.trivialpursuit.quizpro.model.DifficultyFilter
import app.trivialpursuit.quizpro.model.EraFilter
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.model.TriviaQuestion
import java.security.SecureRandom
import java.util.Random

/**
 * Pure, always-randomised Trivial Pursuit deck engine.
 *
 * Uses Fisher-Yates shuffling backed by [SecureRandom] (default) so every deck build,
 * filter change, and category cycle yields an unpredictable, non-repeating order.
 */
class DeckEngine(
    private val allQuestions: List<TriviaQuestion>,
    initialSeenIds: Set<String> = emptySet(),
    private val rng: Random = SecureRandom(),
) {
    private val seenIds = LinkedHashSet<String>(initialSeenIds)
    private val shuffledQueues = mutableMapOf<TriviaCategory, ArrayDeque<TriviaQuestion>>()
    private var eraFilter: EraFilter = EraFilter.ALL
    private var difficultyFilter: DifficultyFilter = DifficultyFilter.ALL

    init {
        rebuildAllQueues()
    }

    fun getSeenIds(): Set<String> = seenIds.toSet()

    fun setFilters(era: EraFilter, difficulty: DifficultyFilter) {
        if (eraFilter == era && difficultyFilter == difficulty) return
        eraFilter = era
        difficultyFilter = difficulty
        rebuildAllQueues()
    }

    fun resetAllSeen() {
        seenIds.clear()
        rebuildAllQueues()
    }

    fun reshuffleRemaining() {
        rebuildAllQueues()
    }

    fun matchesFilters(q: TriviaQuestion): Boolean {
        val eraOk = when (eraFilter) {
            EraFilter.ALL -> true
            EraFilter.MODERN -> q.isModern
            EraFilter.CLASSIC -> !q.isModern
        }
        val diffOk = when (difficultyFilter) {
            DifficultyFilter.ALL -> true
            DifficultyFilter.STANDARD -> !q.isFiendish
            DifficultyFilter.FIENDISH -> q.isFiendish
        }
        return eraOk && diffOk
    }

    fun categoryCounts(): Map<TriviaCategory, CategoryCount> {
        return TriviaCategory.entries.associateWith { cat ->
            val matching = allQuestions.filter { it.category == cat.id && matchesFilters(it) }
            val unseen = matching.count { it.id !in seenIds }
            CategoryCount(unseen = unseen, total = matching.size)
        }
    }

    fun totalCounts(): CategoryCount {
        val matching = allQuestions.filter(::matchesFilters)
        val unseen = matching.count { it.id !in seenIds }
        return CategoryCount(unseen = unseen, total = matching.size)
    }

    data class DrawResult(
        val question: TriviaQuestion?,
        val reshuffledCategory: Boolean,
    )

    fun drawNext(category: TriviaCategory, avoidQuestionId: String? = null): DrawResult {
        val matching = allQuestions.filter { it.category == category.id && matchesFilters(it) }
        if (matching.isEmpty()) {
            return DrawResult(question = null, reshuffledCategory = false)
        }

        var reshuffled = false
        val queue = shuffledQueues.getOrPut(category) { ArrayDeque() }

        // Drop any stale IDs already seen or outside current filter
        while (queue.isNotEmpty() && (queue.first().id in seenIds || !matchesFilters(queue.first()))) {
            queue.removeFirst()
        }

        if (queue.isEmpty()) {
            // Check if any unseen matching items remain (e.g., if queue wasn't populated)
            val remainingUnseen = matching.filter { it.id !in seenIds }
            val pool = if (remainingUnseen.isNotEmpty()) {
                remainingUnseen
            } else {
                // Recycle ONLY this category's matching questions with a fresh cryptographic shuffle
                matching.forEach { seenIds.remove(it.id) }
                reshuffled = true
                matching
            }
            val freshlyShuffled = fisherYatesShuffle(pool)
            // Avoid immediately repeating the exact same question on boundary wrap
            if (avoidQuestionId != null && freshlyShuffled.size > 1 && freshlyShuffled.first().id == avoidQuestionId) {
                val swapIdx = 1 + rng.nextInt(freshlyShuffled.size - 1)
                val tmp = freshlyShuffled[0]
                freshlyShuffled[0] = freshlyShuffled[swapIdx]
                freshlyShuffled[swapIdx] = tmp
            }
            queue.addAll(freshlyShuffled)
        }

        val picked = queue.removeFirst()
        seenIds.add(picked.id)
        return DrawResult(question = picked, reshuffledCategory = reshuffled)
    }

    fun pickRandomCategory(): TriviaCategory {
        val counts = categoryCounts()
        val withUnseen = TriviaCategory.entries.filter { (counts[it]?.unseen ?: 0) > 0 }
        val withAny = TriviaCategory.entries.filter { (counts[it]?.total ?: 0) > 0 }
        val pool = when {
            withUnseen.isNotEmpty() -> withUnseen
            withAny.isNotEmpty() -> withAny
            else -> TriviaCategory.entries
        }
        return pool[rng.nextInt(pool.size)]
    }

    private fun rebuildAllQueues() {
        shuffledQueues.clear()
        for (cat in TriviaCategory.entries) {
            val unseen = allQuestions.filter {
                it.category == cat.id && matchesFilters(it) && it.id !in seenIds
            }
            shuffledQueues[cat] = ArrayDeque(fisherYatesShuffle(unseen))
        }
    }

    private fun <T> fisherYatesShuffle(items: List<T>): MutableList<T> {
        val list = items.toMutableList()
        for (i in list.lastIndex downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
        return list
    }
}
