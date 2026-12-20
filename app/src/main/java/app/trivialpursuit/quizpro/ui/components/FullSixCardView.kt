package app.trivialpursuit.quizpro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.trivialpursuit.quizpro.model.FullCardEntry
import app.trivialpursuit.quizpro.ui.theme.TabletopColors
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun FullSixCardView(
    cardNumber: Int,
    entries: List<FullCardEntry>,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    onDrawNextCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val currentOnFlip by rememberUpdatedState(onToggleFlip)
    val currentOnNext by rememberUpdatedState(onDrawNextCard)

    val swipeOffsetX = remember { Animatable(0f) }
    val swipeThresholdPx = 110f * density

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "fullCardFlip",
    )
    val showingBack = rotation > 90f

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Card fills available single-page viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnFlip()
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
                                    swipeOffsetX.animateTo(exitTarget, tween(150))
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentOnNext()
                                    swipeOffsetX.snapTo(if (currentX > 0f) -180f else 180f)
                                    swipeOffsetX.animateTo(
                                        0f,
                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                                    )
                                }
                            } else {
                                scope.launch { swipeOffsetX.animateTo(0f, spring()) }
                            }
                        },
                        onDragCancel = { scope.launch { swipeOffsetX.animateTo(0f, spring()) } },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch { swipeOffsetX.snapTo(swipeOffsetX.value + dragAmount) }
                        },
                    )
                }
                .graphicsLayer {
                    translationX = swipeOffsetX.value
                    rotationZ = (swipeOffsetX.value / 46f).coerceIn(-8f, 8f)
                    rotationY = rotation
                    cameraDistance = 16f * density
                },
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (showingBack) rotationY = 180f
                    },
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
                    VintageCardFrame(accentColor = TabletopColors.Gold)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "GENUS CARD #$cardNumber",
                                color = TabletopColors.GoldDeep,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                            )
                            Text(
                                text = if (showingBack) "ANSWERS" else "QUESTIONS",
                                color = TabletopColors.InkPrimary,
                                fontFamily = FontFamily.Serif,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            entries.forEach { entry ->
                                val cat = entry.category
                                val q = entry.question
                                val badgeInk = if (cat.usesDarkInk) Color(0xFF1A1302) else Color.White

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.62f))
                                        .padding(horizontal = 9.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(cat.primaryColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = cat.shortCode,
                                            color = badgeInk,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        if (!showingBack) {
                                            Text(
                                                text = q?.question ?: "No question matches filters.",
                                                color = TabletopColors.InkPrimary,
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 13.sp,
                                                lineHeight = 17.5.sp,
                                            )
                                        } else {
                                            Text(
                                                text = q?.answer ?: "—",
                                                color = cat.darkColor,
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.5.sp,
                                                lineHeight = 19.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (q != null) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = q.detail,
                                                    color = TabletopColors.InkMuted,
                                                    fontSize = 11.5.sp,
                                                    lineHeight = 15.5.sp,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom thumb action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleFlip()
                },
                modifier = Modifier
                    .weight(1.25f)
                    .height(44.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TabletopColors.Gold,
                    contentColor = Color(0xFF101929),
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Autorenew,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFlipped) "Flip to Questions" else "Flip for Answers",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                )
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDrawNextCard()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TabletopColors.NavyPanelElevated,
                    contentColor = TabletopColors.TextLight,
                ),
                border = BorderStroke(1.dp, TabletopColors.BorderGold),
            ) {
                Text(
                    text = "Next Card",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
