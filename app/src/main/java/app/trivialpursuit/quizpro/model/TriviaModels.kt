package app.trivialpursuit.quizpro.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class TriviaCategory(
    val id: String,
    val displayName: String,
    val shortCode: String,
    val primaryColor: Color,
    val darkColor: Color,
    val usesDarkInk: Boolean = false,
) {
    GEOGRAPHY(
        id = "geography",
        displayName = "Geography",
        shortCode = "G",
        primaryColor = Color(0xFF1B6EC2),
        darkColor = Color(0xFF124D8C),
    ),
    ENTERTAINMENT(
        id = "entertainment",
        displayName = "TV & Movies",
        shortCode = "E",
        primaryColor = Color(0xFFDF5399),
        darkColor = Color(0xFFA92F6D),
    ),
    HISTORY(
        id = "history",
        displayName = "History",
        shortCode = "H",
        primaryColor = Color(0xFFE8B71A),
        darkColor = Color(0xFFB18705),
        usesDarkInk = true,
    ),
    ARTS(
        id = "arts",
        displayName = "Art & Lit",
        shortCode = "AL",
        primaryColor = Color(0xFF8E4B20),
        darkColor = Color(0xFF633111),
    ),
    SCIENCE(
        id = "science",
        displayName = "Science",
        shortCode = "SN",
        primaryColor = Color(0xFF1C8A4B),
        darkColor = Color(0xFF116133),
    ),
    SPORTS(
        id = "sports",
        displayName = "Sports",
        shortCode = "SL",
        primaryColor = Color(0xFFE86A17),
        darkColor = Color(0xFFB34B07),
    );

    companion object {
        fun fromId(id: String): TriviaCategory? = entries.firstOrNull { it.id == id }
    }
}

@Serializable
data class TriviaQuestion(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val detail: String,
    val source: String,
    val difficulty: String,
    val era: String,
    val subtopic: String? = null,
) {
    val categoryEnum: TriviaCategory?
        get() = TriviaCategory.fromId(category)

    val isFiendish: Boolean
        get() = difficulty.equals("fiendish", ignoreCase = true)

    val isModern: Boolean
        get() = era.equals("modern", ignoreCase = true)
}

enum class EraFilter(val label: String) {
    ALL("All Eras"),
    MODERN("Updated 1985–2026"),
    CLASSIC("Classic"),
}

enum class DifficultyFilter(val label: String) {
    STANDARD("Standard"),
    ALL("Incl. Fiendish"),
    FIENDISH("Fiendish Only"),
}

enum class PlayMode(val label: String) {
    SINGLE_COLOUR("Single"),
    FULL_SIX_CARD("6-Card"),
}

@Serializable
data class PlayerWedgeState(
    val id: String,
    val name: String,
    val earnedCategoryIds: List<String> = emptyList(),
)

data class CategoryCount(
    val unseen: Int,
    val total: Int,
)

data class FullCardEntry(
    val category: TriviaCategory,
    val question: TriviaQuestion?,
)
