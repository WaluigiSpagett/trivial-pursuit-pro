package app.trivialpursuit.quizpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.trivialpursuit.quizpro.model.PlayerWedgeState
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.ui.theme.TabletopColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WedgeTrackerSheet(
    players: List<PlayerWedgeState>,
    onDismiss: () -> Unit,
    onAddPlayer: (String) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onToggleWedge: (String, TriviaCategory) -> Unit,
) {
    var newName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TabletopColors.NavyPanel,
        contentColor = TabletopColors.TextLight,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = "Table Wedge Tracker",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TabletopColors.GoldBright,
                )
                Text(
                    text = "Tap any coloured wedge to award or remove a pie piece.",
                    fontSize = 12.5.sp,
                    color = TabletopColors.TextDim,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { if (it.length <= 24) newName = it },
                    placeholder = { Text("Add player or team...", color = TabletopColors.TextDim) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TabletopColors.Gold,
                        unfocusedBorderColor = TabletopColors.BorderSubtle,
                        focusedTextColor = TabletopColors.TextLight,
                        unfocusedTextColor = TabletopColors.TextLight,
                    ),
                )

                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddPlayer(newName)
                            newName = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TabletopColors.Gold,
                        contentColor = Color(0xFF101929),
                    ),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add player")
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(players, key = { it.id }) { player ->
                    val earned = player.earnedCategoryIds.toSet()
                    val isWinner = earned.size == TriviaCategory.entries.size

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = TabletopColors.NavyDeep.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.2.dp,
                            if (isWinner) TabletopColors.Gold else TabletopColors.BorderSubtle,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = player.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = TabletopColors.Ivory,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${earned.size}/6${if (isWinner) " ★" else ""}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = TabletopColors.GoldBright,
                                    )
                                    IconButton(
                                        onClick = { onRemovePlayer(player.id) },
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove ${player.name}",
                                            tint = TabletopColors.TextDim,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                TriviaCategory.entries.forEach { cat ->
                                    val has = cat.id in earned
                                    val ink = if (cat.usesDarkInk) Color(0xFF1A1302) else Color.White
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .alpha(if (has) 1f else 0.30f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(cat.primaryColor)
                                            .border(
                                                width = if (has) 2.dp else 1.dp,
                                                color = if (has) Color.White else Color.White.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(8.dp),
                                            )
                                            .clickable { onToggleWedge(player.id, cat) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = cat.shortCode,
                                            color = ink,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
