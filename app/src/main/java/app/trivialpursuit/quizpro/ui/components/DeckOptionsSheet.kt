package app.trivialpursuit.quizpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.trivialpursuit.quizpro.model.CategoryCount
import app.trivialpursuit.quizpro.model.DifficultyFilter
import app.trivialpursuit.quizpro.model.EraFilter
import app.trivialpursuit.quizpro.ui.theme.TabletopColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckOptionsSheet(
    eraFilter: EraFilter,
    difficultyFilter: DifficultyFilter,
    totalCounts: CategoryCount,
    onSelectEra: (EraFilter) -> Unit,
    onSelectDifficulty: (DifficultyFilter) -> Unit,
    onResetDeck: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TabletopColors.NavyPanel,
        contentColor = TabletopColors.TextLight,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = "Deck & Filters",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TabletopColors.GoldBright,
                )
                Text(
                    text = "${totalCounts.unseen} unseen of ${totalCounts.total} matching questions · Always shuffled",
                    fontSize = 12.5.sp,
                    color = TabletopColors.TextDim,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ERA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = TabletopColors.TextDim,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EraFilter.entries.forEach { era ->
                        FilterChip(
                            selected = eraFilter == era,
                            onClick = { onSelectEra(era) },
                            label = {
                                Text(
                                    text = if (era == EraFilter.MODERN) "1985–2026" else era.label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TabletopColors.Gold.copy(alpha = 0.24f),
                                selectedLabelColor = TabletopColors.GoldBright,
                                labelColor = TabletopColors.TextDim,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = eraFilter == era,
                                borderColor = TabletopColors.BorderSubtle,
                                selectedBorderColor = TabletopColors.Gold,
                            ),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DIFFICULTY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = TabletopColors.TextDim,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyFilter.entries.forEach { diff ->
                        FilterChip(
                            selected = difficultyFilter == diff,
                            onClick = { onSelectDifficulty(diff) },
                            label = {
                                Text(
                                    text = diff.label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TabletopColors.Gold.copy(alpha = 0.24f),
                                selectedLabelColor = TabletopColors.GoldBright,
                                labelColor = TabletopColors.TextDim,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = difficultyFilter == diff,
                                borderColor = TabletopColors.BorderSubtle,
                                selectedBorderColor = TabletopColors.Gold,
                            ),
                        )
                    }
                }
            }

            HorizontalDivider(color = TabletopColors.BorderSubtle)

            Button(
                onClick = {
                    onResetDeck()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TabletopColors.Gold,
                    contentColor = Color(0xFF101929),
                ),
                border = BorderStroke(1.dp, TabletopColors.GoldBright),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reset & Reshuffle Entire Deck",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
