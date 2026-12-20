package app.trivialpursuit.quizpro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 1985 Trivial Pursuit Genus Edition visual theme:
 * Deep Heritage Royal Navy box & board trim, Antique Gold filigree,
 * and warm vintage parchment card stock.
 */
object TabletopColors {
    val NavyDeep = Color(0xFF081224)
    val NavyHeritage = Color(0xFF0E1E3B)
    val NavyPanel = Color(0xFF15294D)
    val NavyPanelElevated = Color(0xFF1C3563)

    val BorderSubtle = Color(0x2EEAD49A)
    val BorderGold = Color(0x99D5B05A)

    val Gold = Color(0xFFD5B05A)
    val GoldBright = Color(0xFFEED28D)
    val GoldDeep = Color(0xFF967328)

    val Ivory = Color(0xFFFBF6E8)
    val IvoryDeep = Color(0xFFF1E7CE)
    val CardBorderTan = Color(0xFFCBB279)
    val InkPrimary = Color(0xFF172030)
    val InkMuted = Color(0xFF4F5A6B)

    val TextLight = Color(0xFFF7F2E4)
    val TextDim = Color(0xFFADB9CE)
}

private val Heritage1985ColorScheme = darkColorScheme(
    primary = TabletopColors.Gold,
    onPrimary = Color(0xFF101929),
    secondary = TabletopColors.GoldBright,
    onSecondary = Color(0xFF101929),
    background = TabletopColors.NavyDeep,
    onBackground = TabletopColors.TextLight,
    surface = TabletopColors.NavyPanel,
    onSurface = TabletopColors.TextLight,
    surfaceVariant = TabletopColors.NavyPanelElevated,
    onSurfaceVariant = TabletopColors.TextDim,
    outline = TabletopColors.BorderSubtle,
)

@Composable
fun TrivialPursuitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Heritage1985ColorScheme,
        content = content,
    )
}
