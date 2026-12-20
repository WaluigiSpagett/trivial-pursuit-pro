package app.trivialpursuit.quizpro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.model.TriviaQuestion
import app.trivialpursuit.quizpro.ui.theme.TabletopColors
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Vintage 1985 Genus Edition double-ruled inner frame with classic corner ornaments.
 */
@Composable
fun VintageCardFrame(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val inset = 8.dp.toPx()
        val innerInset = 12.dp.toPx()
        val goldLine = TabletopColors.CardBorderTan.copy(alpha = 0.72f)
        val accentTint = accentColor.copy(alpha = 0.28f)

        // Outer fine rule
        drawRoundRect(
            color = goldLine,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.4.dp.toPx()),
        )
        // Inner delicate accent rule
        drawRoundRect(
            color = accentTint,
            topLeft = Offset(innerInset, innerInset),
            size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
            cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
            style = Stroke(width = 0.9.dp.toPx()),
        )
    }
}

@Composable
fun FlipQuestionCard(
    category: TriviaCategory?,
    question: TriviaQuestion?,
    drawCounter: Int,
    isFlipped: Boolean,
    totalQuestionCount: Int,
    onFlip: () -> Unit,
    onNextSameCategory: () -> Unit,
    onRollRandom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val currentQuestion by rememberUpdatedState(question)
    val currentOnFlip by rememberUpdatedState(onFlip)
    val currentOnNext by rememberUpdatedState(onNextSameCategory)
    val currentOnRandom by rememberUpdatedState(onRollRandom)

    val swipeOffsetX = remember { Animatable(0f) }
    val swipeThresholdPx = 110f * density

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "cardFlipRotation",
    )

    val showingBack = rotation > 90f
    val dragProgress = (abs(swipeOffsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (currentQuestion != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnFlip()
                        } else {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnRandom()
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val currentX = swipeOffsetX.value
                        if (abs(currentX) >= swipeThresholdPx) {
                            val exitTarget = if (currentX > 0f) 900f else -900f
                            scope.launch {
                                swipeOffsetX.animateTo(
                                    targetValue = exitTarget,
                                    animationSpec = tween(durationMillis = 150),
                                )
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (currentQuestion != null) {
                                    currentOnNext()
                                } else {
                                    currentOnRandom()
                                }
                                // Slide new card in gently from opposite side
                                swipeOffsetX.snapTo(if (currentX > 0f) -180f else 180f)
                                swipeOffsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        } else {
                            scope.launch {
                                swipeOffsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            swipeOffsetX.animateTo(0f, spring())
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            swipeOffsetX.snapTo(swipeOffsetX.value + dragAmount)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Subtle "NEXT CARD" indicator revealed behind the card during horizontal swipe
        if (dragProgress > 0.12f) {
            Box(
                modifier = Modifier
                    .align(if (swipeOffsetX.value < 0f) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TabletopColors.Gold.copy(alpha = 0.22f + 0.55f * dragProgress))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = if (dragProgress >= 0.95f) "RELEASE FOR NEXT" else "NEXT CARD →",
                    color = TabletopColors.GoldBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = swipeOffsetX.value
                    rotationZ = (swipeOffsetX.value / 42f).coerceIn(-9f, 9f)
                    alpha = (1f - dragProgress * 0.22f).coerceIn(0.72f, 1f)
                    rotationY = rotation
                    cameraDistance = 14f * density
                },
        ) {
            if (!showingBack) {
                CardFrontFace(
                    category = category,
                    question = question,
                    drawCounter = drawCounter,
                    totalQuestionCount = totalQuestionCount,
                    onFlip = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onFlip()
                    },
                    onRollRandom = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRollRandom()
                    },
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                ) {
                    CardBackFace(
                        category = category ?: TriviaCategory.SCIENCE,
                        question = question,
                        onFlipBack = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFlip()
                        },
                        onNextSameCategory = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNextSameCategory()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CardFrontFace(
    category: TriviaCategory?,
    question: TriviaQuestion?,
    drawCounter: Int,
    totalQuestionCount: Int,
    onFlip: () -> Unit,
    onRollRandom: () -> Unit,
) {
    val accent = category?.primaryColor ?: TabletopColors.Gold
    val bandInk = if (category == null || category.usesDarkInk) Color(0xFF1A1403) else Color.White

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.5.dp, TabletopColors.Gold),
        shadowElevation = 14.dp,
        color = TabletopColors.Ivory,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TabletopColors.Ivory, TabletopColors.IvoryDeep),
                    ),
                ),
        ) {
            VintageCardFrame(accentColor = accent)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            ) {
                // Classic 1985 coloured header oval/ribbon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(bandInk.copy(alpha = 0.88f)),
                        )
                        Text(
                            text = (category?.displayName ?: "CHOOSE A COLOUR").uppercase(),
                            color = bandInk,
                            fontFamily = FontFamily.Serif,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        )
                    }

                    if (question != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            CardBadgePill(
                                text = if (question.isModern) "UPDATED" else "CLASSIC",
                                bg = Color.Black.copy(alpha = if (bandInk == Color.White) 0.22f else 0.13f),
                                fg = bandInk,
                            )
                            if (question.isFiendish) {
                                CardBadgePill(
                                    text = "FIENDISH",
                                    bg = Color(0xFF0E1B33),
                                    fg = TabletopColors.GoldBright,
                                )
                            }
                        }
                    }
                }

                // Main Center Area — fills remaining space without page scrolling
                if (question == null) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "◆  1985 GENUS · 2026 EDITION  ◆",
                            color = TabletopColors.GoldDeep,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Pick Any Colour Above",
                            color = TabletopColors.InkPrimary,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$totalQuestionCount freshly randomised questions ready for the board.",
                            color = TabletopColors.InkMuted,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onRollRandom,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TabletopColors.NavyHeritage,
                                contentColor = TabletopColors.GoldBright,
                            ),
                            border = BorderStroke(1.2.dp, TabletopColors.Gold),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Roll Random Colour",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        GestureLegendRow()
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "CARD #$drawCounter",
                                color = TabletopColors.InkMuted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                            )
                            Text(
                                text = question.source,
                                color = TabletopColors.InkMuted,
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic,
                                fontFamily = FontFamily.Serif,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = question.question,
                                color = TabletopColors.InkPrimary,
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.5.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                    }

                    OrnamentalDivider(accent = TabletopColors.CardBorderTan)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onFlip,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TabletopColors.NavyHeritage,
                                contentColor = TabletopColors.GoldBright,
                            ),
                            border = BorderStroke(1.2.dp, TabletopColors.Gold),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Flip to Reveal Answer",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                            )
                        }

                        GestureLegendRow()
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBackFace(
    category: TriviaCategory,
    question: TriviaQuestion?,
    onFlipBack: () -> Unit,
    onNextSameCategory: () -> Unit,
) {
    val bandInk = if (category.usesDarkInk) Color(0xFF1A1403) else Color.White

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.5.dp, TabletopColors.Gold),
        shadowElevation = 14.dp,
        color = TabletopColors.Ivory,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TabletopColors.Ivory, TabletopColors.IvoryDeep),
                    ),
                ),
        ) {
            VintageCardFrame(accentColor = category.primaryColor)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(category.primaryColor)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${category.displayName.uppercase()} · ANSWER",
                        color = bandInk,
                        fontFamily = FontFamily.Serif,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    CardBadgePill(
                        text = "OFFICIAL",
                        bg = Color.Black.copy(alpha = if (bandInk == Color.White) 0.22f else 0.13f),
                        fg = bandInk,
                    )
                }

                if (question != null) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "ANSWER",
                            color = TabletopColors.GoldDeep,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        // Big punchy 1-4 word Trivial Pursuit answer
                        Text(
                            text = question.answer,
                            color = category.darkColor,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 29.sp,
                            lineHeight = 35.sp,
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        OrnamentalDivider(accent = TabletopColors.CardBorderTan)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Rich explanation box (internally scrollable ONLY if very long on small screens)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TabletopColors.NavyHeritage.copy(alpha = 0.055f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .fillMaxHeight()
                                        .background(category.primaryColor),
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        text = "NOTES",
                                        color = TabletopColors.InkMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.1.sp,
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = question.detail,
                                        color = Color(0xFF243042),
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                    )
                                }
                            }

                            Text(
                                text = "Q: ${question.question}",
                                color = TabletopColors.InkMuted,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.5.sp,
                                lineHeight = 17.5.sp,
                            )
                        }
                    }
                }

                HorizontalDivider(color = TabletopColors.CardBorderTan.copy(alpha = 0.45f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    OutlinedButton(
                        onClick = onFlipBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, TabletopColors.NavyHeritage.copy(alpha = 0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TabletopColors.InkPrimary,
                        ),
                    ) {
                        Text(
                            text = "Flip Back",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                        )
                    }

                    Button(
                        onClick = onNextSameCategory,
                        modifier = Modifier
                            .weight(1.45f)
                            .height(45.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = category.primaryColor,
                            contentColor = bandInk,
                        ),
                    ) {
                        Text(
                            text = "Next ${category.displayName}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrnamentalDivider(accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = accent.copy(alpha = 0.65f),
        )
        Text(
            text = "◆",
            color = TabletopColors.GoldDeep,
            fontSize = 9.sp,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = accent.copy(alpha = 0.65f),
        )
    }
}

@Composable
private fun GestureLegendRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = TabletopColors.InkMuted,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "Tap to flip",
                color = TabletopColors.InkMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(text = "·", color = TabletopColors.InkMuted, fontSize = 11.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Swipe,
                contentDescription = null,
                tint = TabletopColors.InkMuted,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "Swipe for next card",
                color = TabletopColors.InkMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun CardBadgePill(
    text: String,
    bg: Color,
    fg: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
        )
    }
}
