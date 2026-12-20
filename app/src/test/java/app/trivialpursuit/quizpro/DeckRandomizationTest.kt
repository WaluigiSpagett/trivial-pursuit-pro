package app.trivialpursuit.quizpro.data

import app.trivialpursuit.quizpro.model.DifficultyFilter
import app.trivialpursuit.quizpro.model.EraFilter
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.model.TriviaQuestion
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Random

class DeckRandomizationTest {

    private fun sampleQuestions(countPerCat: Int = 50): List<TriviaQuestion> {
        return TriviaCategory.entries.flatMap { cat ->
            (1..countPerCat).map { idx ->
                TriviaQuestion(
                    id = "${cat.shortCode.lowercase()}-${idx.toString().padStart(3, '0')}",
                    category = cat.id,
                    question = "Sample question $idx for ${cat.displayName}?",
                    answer = "Answer $idx",
                    detail = "Detailed quiz-pro explanation for item $idx.",
                    source = "Reddit r/trivia",
                    difficulty = if (idx % 4 == 0) "fiendish" else "tough",
                    era = if (idx % 2 == 0) "modern" else "classic",
                )
            }
        }
    }

    @Test
    fun drawsAreRandomisedAndNonRepeatingUntilExhausted() {
        val questions = sampleQuestions(50)
        val engine = DeckEngine(questions, rng = Random(42L))

        val drawnIds = mutableListOf<String>()
        repeat(50) {
            val res = engine.drawNext(TriviaCategory.SCIENCE)
            assertNotNull(res.question)
            assertFalse("Should not reshuffle before all 50 are drawn", res.reshuffledCategory)
            drawnIds.add(res.question!!.id)
        }

        // All 50 unique questions drawn
        assertEquals(50, drawnIds.toSet().size)

        // Not in sequential order
        val sequential = (1..50).map { "sci-${it.toString().padStart(3, '0')}" }
        assertNotEquals("Deck order must be randomised, not sequential", sequential, drawnIds)

        // 51st draw triggers automatic reshuffle and avoids repeating the 50th card
        val lastBeforeWrap = drawnIds.last()
        val wrapped = engine.drawNext(TriviaCategory.SCIENCE, avoidQuestionId = lastBeforeWrap)
        assertTrue("51st draw should reshuffle category", wrapped.reshuffledCategory)
        assertNotNull(wrapped.question)
        assertNotEquals("Should not immediately repeat the previous card", lastBeforeWrap, wrapped.question!!.id)
    }

    @Test
    fun filtersNarrowPoolAndPreserveRandomisation() {
        val questions = sampleQuestions(40)
        val engine = DeckEngine(questions, rng = Random(99L))
        engine.setFilters(EraFilter.MODERN, DifficultyFilter.FIENDISH)

        // Multiples of 4 are fiendish AND even (modern): 10 items per category
        val counts = engine.categoryCounts()
        assertEquals(10, counts[TriviaCategory.SCIENCE]?.total)
        assertEquals(10, counts[TriviaCategory.SCIENCE]?.unseen)

        val drawn = (1..10).map { engine.drawNext(TriviaCategory.SCIENCE).question!! }
        assertTrue(drawn.all { it.isModern && it.isFiendish })
        assertEquals(10, drawn.map { it.id }.toSet().size)
    }

    @Test
    fun bundledQuestionsAssetDeserializesAndMeetsTargets() {
        val assetFile = File("src/main/assets/questions.json")
        assertTrue("Expected bundled questions.json at ${assetFile.absolutePath}", assetFile.exists())

        val json = Json { ignoreUnknownKeys = true }
        val loaded = json.decodeFromString<List<TriviaQuestion>>(assetFile.readText(Charsets.UTF_8))

        assertTrue("Expected at least 2500 questions, got ${loaded.size}", loaded.size >= 2500)
        val byCat = loaded.groupBy { it.categoryEnum }
        assertTrue("Science must have >= 500 questions", (byCat[TriviaCategory.SCIENCE]?.size ?: 0) >= 500)
        TriviaCategory.entries.forEach { cat ->
            val size = byCat[cat]?.size ?: 0
            assertTrue("${cat.displayName} must have >= 350 questions, got $size", size >= 350)
        }

        // Verify two independent DeckEngine instances produce distinct randomised sequences
        val engineA = DeckEngine(loaded)
        val engineB = DeckEngine(loaded)
        val seqA = (1..25).map { engineA.drawNext(TriviaCategory.SCIENCE).question!!.id }
        val seqB = (1..25).map { engineB.drawNext(TriviaCategory.SCIENCE).question!!.id }
        assertNotEquals("Independent decks must draw different randomised sequences", seqA, seqB)
    }
}
