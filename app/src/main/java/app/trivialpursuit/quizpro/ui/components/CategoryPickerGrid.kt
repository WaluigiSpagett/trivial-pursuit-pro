package app.trivialpursuit.quizpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.trivialpursuit.quizpro.model.CategoryCount
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.ui.theme.TabletopColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle 1985 circular Trivial Pursuit wheel watermark in antique gold lines.
 */
@Composable
fun VintageBoardBackground(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(TabletopColors.NavyHeritage, TabletopColors.NavyDeep),
                ),
            ),
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val maxR = size.minDimension * 0.62f
        val lineGold = TabletopColors.Gold.copy(alpha = 0.075f)
        val ringGold = TabletopColors.Gold.copy(alpha = 0.095f)

        // Outer & inner concentric rings like the classic 1985 circular board
        drawCircle(color = ringGold, radius = maxR, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
        drawCircle(color = lineGold, radius = maxR * 0.94f, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = lineGold, radius = maxR * 0.24f, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))

        // 6 classic board spokes
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60 - 90).toDouble())
            val start = Offset(
                x = cx + (maxR * 0.24f * cos(angle)).toFloat(),
                y = cy + (maxR * 0.24f * sin(angle)).toFloat(),
            )
            val end = Offset(
                x = cx + (maxR * cos(angle)).toFloat(),
                y = cy + (maxR * sin(angle)).toFloat(),
            )
            drawLine(color = lineGold, start = start, end = end, strokeWidth = 1.5.dp.toPx())
        }
    }
}

@Composable
fun PieEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val outerRadius = this.size.minDimension / 2f
        val wedgeRadius = outerRadius - 3.dp.toPx()
        val categories = TriviaCategory.entries

        drawCircle(color = TabletopColors.Gold, radius = outerRadius)
        drawCircle(color = TabletopColors.NavyDeep, radius = outerRadius - 1.8.dp.toPx())

        categories.forEachIndexed { idx, cat ->
            drawArc(
                color = cat.primaryColor,
                startAngle = -90f + idx * 60f,
                sweepAngle = 60f,
                useCenter = true,
                topLeft = Offset(center.x - wedgeRadius, center.y - wedgeRadius),
                size = Size(wedgeRadius * 2f, wedgeRadius * 2f),
            )
        }

        drawCircle(color = TabletopColors.NavyDeep, radius = outerRadius * 0.32f)
        drawCircle(
            color = TabletopColors.Gold,
            radius = outerRadius * 0.32f,
            style = Stroke(width = 1.3.dp.toPx()),
        )
    }
}

@Composable
fun CategoryPickerGrid(
    activeCategory: TriviaCategory?,
    counts: Map<TriviaCategory, CategoryCount>,
    onSelectCategory: (TriviaCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val rows = TriviaCategory.entries.chunked(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        rows.forEach { rowCats ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                rowCats.forEach { cat ->
                    val count = counts[cat] ?: CategoryCount(0, 0)
                    val isSelected = activeCategory == cat
                    val inkColor = if (cat.usesDarkInk) Color(0xFF1A1302) else Color.White
                    val exhausted = count.total > 0 && count.unseen == 0

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .alpha(if (exhausted) 0.52f else 1f)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCategory(cat)
                            },
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.2.dp else 1.2.dp,
                            color = if (isSelected) TabletopColors.GoldBright else TabletopColors.Gold.copy(alpha = 0.52f),
                        ),
                        shadowElevation = if (isSelected) 8.dp else 3.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(cat.primaryColor, cat.darkColor),
                                    ),
                                )
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(inkColor.copy(alpha = 0.92f))
                                            .border(1.5.dp, inkColor.copy(alpha = 0.25f), CircleShape),
                                    )
                                    Text(
                                        text = if (count.total == 0) "0" else "${count.unseen}",
                                        color = inkColor.copy(alpha = 0.85f),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Text(
                                    text = cat.displayName,
                                    color = inkColor,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
