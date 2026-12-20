package app.trivialpursuit.quizpro.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.trivialpursuit.quizpro.model.CategoryCount
import app.trivialpursuit.quizpro.model.DifficultyFilter
import app.trivialpursuit.quizpro.model.EraFilter
import app.trivialpursuit.quizpro.model.PlayMode
import app.trivialpursuit.quizpro.model.TriviaCategory
import app.trivialpursuit.quizpro.model.TriviaQuestion
import app.trivialpursuit.quizpro.ui.components.CategoryPickerGrid
import app.trivialpursuit.quizpro.ui.components.DeckOptionsSheet
import app.trivialpursuit.quizpro.ui.components.FlipQuestionCard
import app.trivialpursuit.quizpro.ui.components.FullSixCardView
import app.trivialpursuit.quizpro.ui.components.PieEmblem
import app.trivialpursuit.quizpro.ui.components.VintageBoardBackground
import app.trivialpursuit.quizpro.ui.components.WedgeTrackerSheet
import app.trivialpursuit.quizpro.ui.theme.TabletopColors
import app.trivialpursuit.quizpro.ui.theme.TrivialPursuitTheme
import app.trivialpursuit.quizpro.viewmodel.TriviaUiState
import app.trivialpursuit.quizpro.viewmodel.TriviaViewModel

@Composable
fun TriviaAppScreen(viewModel: TriviaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TriviaAppContent(
        state = state,
        onSelectCategory = viewModel::selectCategory,
        onToggleFlip = viewModel::toggleFlip,
        onNextSameCategory = viewModel::nextInCurrentCategory,
        onRollRandom = viewModel::rollRandomCategory,
        onSetMode = viewModel::setMode,
        onToggleFullCardFlip = viewModel::toggleFullCardFlip,
        onDrawFullSixCard = viewModel::drawFullSixCard,
        onSetEraFilter = viewModel::setEraFilter,
        onSetDifficultyFilter = viewModel::setDifficultyFilter,
        onResetDeck = viewModel::resetDeck,
        onAddPlayer = viewModel::addPlayer,
        onRemovePlayer = viewModel::removePlayer,
        onToggleWedge = viewModel::toggleWedge,
        onBannerShown = viewModel::clearBanner,
    )
}

@Composable
fun TriviaAppContent(
    state: TriviaUiState,
    onSelectCategory: (TriviaCategory) -> Unit,
    onToggleFlip: () -> Unit,
    onNextSameCategory: () -> Unit,
    onRollRandom: () -> Unit,
    onSetMode: (PlayMode) -> Unit,
    onToggleFullCardFlip: () -> Unit,
    onDrawFullSixCard: () -> Unit,
    onSetEraFilter: (EraFilter) -> Unit,
    onSetDifficultyFilter: (DifficultyFilter) -> Unit,
    onResetDeck: () -> Unit,
    onAddPlayer: (String) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onToggleWedge: (String, TriviaCategory) -> Unit,
    onBannerShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showWedgeSheet by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }

    val hasActiveFilter = state.eraFilter != EraFilter.ALL || state.difficultyFilter != DifficultyFilter.STANDARD

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onBannerShown()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1985 Heritage Navy & antique gold wheel background
        VintageBoardBackground()

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = TabletopColors.Gold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Shuffling deck...",
                            color = TabletopColors.GoldBright,
                            fontSize = 13.5.sp,
                        )
                    }
                }
            } else if (state.loadError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Unable to load questions: ${state.loadError}",
                        color = Color(0xFFFF9A9A),
                    )
                }
            } else {
                // Single-page zero-scroll layout: slim utility rail + 6 colour grid + full-height gesture card
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Slim title-less top utility rail (pie emblem + Single/6-Card toggle + Wild / Filters / Wedges)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PieEmblem(size = 30.dp)

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = TabletopColors.NavyDeep.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, TabletopColors.BorderGold),
                            ) {
                                Row(modifier = Modifier.padding(3.dp)) {
                                    PlayMode.entries.forEach { mode ->
                                        val selected = state.mode == mode
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (selected) TabletopColors.Gold else Color.Transparent)
                                                .clickable { onSetMode(mode) }
                                                .padding(horizontal = 12.dp, vertical = 5.dp),
                                        ) {
                                            Text(
                                                text = mode.label,
                                                color = if (selected) Color(0xFF101929) else TabletopColors.TextDim,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (state.mode == PlayMode.SINGLE_COLOUR) {
                                IconButton(
                                    onClick = onRollRandom,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Casino,
                                        contentDescription = "Roll random colour",
                                        tint = TabletopColors.GoldBright,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            }

                            Box {
                                IconButton(
                                    onClick = { showOptionsSheet = true },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Deck filters and reset",
                                        tint = if (hasActiveFilter) TabletopColors.GoldBright else TabletopColors.TextDim,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                                if (hasActiveFilter) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 6.dp, end = 6.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(TabletopColors.GoldBright),
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showWedgeSheet = true },
                                modifier = Modifier.size(38.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PieChart,
                                    contentDescription = "Player wedge tracker",
                                    tint = TabletopColors.GoldBright,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }

                    // Main Content fills 100% of remaining viewport without page scrolling
                    if (state.mode == PlayMode.SINGLE_COLOUR) {
                        CategoryPickerGrid(
                            activeCategory = state.activeCategory,
                            counts = state.categoryCounts,
                            onSelectCategory = onSelectCategory,
                        )

                        FlipQuestionCard(
                            category = state.activeCategory,
                            question = state.currentQuestion,
                            drawCounter = state.drawCounter,
                            isFlipped = state.isFlipped,
                            totalQuestionCount = state.totalCounts.total,
                            onFlip = onToggleFlip,
                            onNextSameCategory = onNextSameCategory,
                            onRollRandom = onRollRandom,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    } else {
                        FullSixCardView(
                            cardNumber = state.fullCardNumber,
                            entries = state.fullCardEntries,
                            isFlipped = state.isFullCardFlipped,
                            onToggleFlip = onToggleFullCardFlip,
                            onDrawNextCard = onDrawFullSixCard,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    if (showOptionsSheet) {
        DeckOptionsSheet(
            eraFilter = state.eraFilter,
            difficultyFilter = state.difficultyFilter,
            totalCounts = state.totalCounts,
            onSelectEra = onSetEraFilter,
            onSelectDifficulty = onSetDifficultyFilter,
            onResetDeck = onResetDeck,
            onDismiss = { showOptionsSheet = false },
        )
    }

    if (showWedgeSheet) {
        WedgeTrackerSheet(
            players = state.players,
            onDismiss = { showWedgeSheet = false },
            onAddPlayer = onAddPlayer,
            onRemovePlayer = onRemovePlayer,
            onToggleWedge = onToggleWedge,
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TriviaApp1985QuestionPreview() {
    val sampleCounts = TriviaCategory.entries.associateWith {
        CategoryCount(
            unseen = if (it == TriviaCategory.SCIENCE) 540 else 440,
            total = if (it == TriviaCategory.SCIENCE) 540 else 440,
        )
    }
    TrivialPursuitTheme {
        TriviaAppContent(
            state = TriviaUiState(
                isLoading = false,
                activeCategory = TriviaCategory.ARTS,
                currentQuestion = TriviaQuestion(
                    id = "art-001",
                    category = "arts",
                    question = "In George Orwell's Animal Farm, which pig represents Joseph Stalin and drives Snowball off the farm?",
                    answer = "Napoleon",
                    detail = "Orwell used Napoleon's takeover and his pack of ferocious guard dogs to satirise Stalin's consolidation of power and expulsion of Leon Trotsky.",
                    source = "UK Quiz Leagues",
                    difficulty = "tough",
                    era = "classic",
                    subtopic = "literature",
                ),
                isFlipped = false,
                drawCounter = 4,
                categoryCounts = sampleCounts,
                totalCounts = CategoryCount(2740, 2740),
            ),
            onSelectCategory = {},
            onToggleFlip = {},
            onNextSameCategory = {},
            onRollRandom = {},
            onSetMode = {},
            onToggleFullCardFlip = {},
            onDrawFullSixCard = {},
            onSetEraFilter = {},
            onSetDifficultyFilter = {},
            onResetDeck = {},
            onAddPlayer = {},
            onRemovePlayer = {},
            onToggleWedge = { _, _ -> },
            onBannerShown = {},
        )
    }
}
