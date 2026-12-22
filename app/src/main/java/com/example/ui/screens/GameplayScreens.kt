package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Difficulty
import com.example.data.GameMode
import com.example.ui.AppStrings
import com.example.ui.GameUiState
import com.example.ui.components.GameBackground
import com.example.ui.components.GameTopBar
import com.example.ui.components.PointsFiveMeter
import com.example.ui.components.PrimaryActionButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.LimeSuccess
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TealMint
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun HandoffScreen(
    state: GameUiState,
    onReady: () -> Unit,
    onExitHome: () -> Unit
) {
    BackHandler(onBack = onExitHome)
    val lang = state.settings.language
    val playerName = state.currentPlayer?.name.orEmpty()

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            GameTopBar(
                title = if (state.isTiebreaker) AppStrings.tiebreakerLabel(lang)
                else AppStrings.roundLabel(lang, state.currentQuestionIndex + 1, state.totalRoundsInMatch),
                onBack = onExitHome
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.isTiebreaker) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralRose.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR) "تعادل على المركز الأول! ⚡" else "Tie for 1st place! ⚡",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralRose,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(text = "🤝", fontSize = 68.sp)
                Text(
                    text = AppStrings.passDeviceTo(lang, playerName),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AmberGold.copy(alpha = 0.16f),
                    modifier = Modifier.border(2.dp, AmberGold, RoundedCornerShape(24.dp))
                ) {
                    Text(
                        text = playerName,
                        style = MaterialTheme.typography.displayMedium,
                        color = AmberGold,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
                    )
                }

                // Live standings preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.players.forEach { p ->
                        val isNext = p.index == state.currentPlayer?.index
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isNext) SurfaceCardHigh else SurfaceCard,
                            modifier = Modifier
                                .widthIn(min = 96.dp, max = 148.dp)
                                .border(
                                    width = if (isNext) 1.5.dp else 1.dp,
                                    color = if (isNext) AmberGold else SurfaceOutline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${p.score}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNext) AmberGold else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            PrimaryActionButton(
                text = AppStrings.readyTap(lang),
                onClick = onReady,
                containerColor = AmberGold,
                contentColor = TextOnAccent,
                testTag = "handoff_ready_btn"
            )
        }
    }
}

@Composable
fun PlayingScreen(
    state: GameUiState,
    onAnswerChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextHint: () -> Unit,
    onRequestReveal: () -> Unit,
    onConfirmReveal: () -> Unit,
    onDismissReveal: () -> Unit,
    onExitHome: () -> Unit
) {
    BackHandler(onBack = onExitHome)
    val lang = state.settings.language
    val question = state.currentQuestion ?: return
    val multiplier = if (state.matchDifficulty == Difficulty.EXPERT) 2 else 1

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.wrongFeedbackTick) {
        if (state.wrongFeedbackTick > 0) {
            for (target in listOf(14f, -14f, 10f, -10f, 5f, -5f, 0f)) {
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            GameTopBar(
                title = "${question.category.emoji} ${question.category.title(lang)}",
                onBack = onExitHome,
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceCardHigh,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${if (state.gameMode == GameMode.SINGLE) state.singlePlayerScore else state.currentPlayer?.score ?: 0}",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Multiplayer turn banner
                val activePlayer = state.currentPlayer
                if (state.gameMode == GameMode.LOCAL_MULTI && activePlayer != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmberGold.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, AmberGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AppStrings.turnOf(lang, activePlayer.name),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = AmberGold
                            )
                            Text(
                                text = if (state.isTiebreaker) AppStrings.tiebreakerLabel(lang)
                                else AppStrings.roundLabel(lang, state.currentQuestionIndex + 1, state.totalRoundsInMatch),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.roundLabel(lang, state.currentQuestionIndex + 1, state.totalRoundsInMatch),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AmberGold.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = AppStrings.pointsAvailable(lang, state.availablePoints),
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // 5-hint points meter
                PointsFiveMeter(hintsShown = state.hintsShown, multiplier = multiplier)

                // Revealed hints stacked cleanly from Hint 1 to hintsShown
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until state.hintsShown) {
                        val isLatest = i == state.hintsShown - 1
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isLatest) SurfaceCardHigh else SurfaceCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (isLatest) 1.5.dp else 1.dp,
                                        color = if (isLatest) TealMint else SurfaceOutline,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isLatest) TealMint.copy(alpha = 0.2f) else SurfaceOutline.copy(alpha = 0.4f)
                                        ) {
                                            Text(
                                                text = AppStrings.hintNumber(lang, i + 1),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isLatest) TealMint else TextMuted,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (isLatest) {
                                            Text(
                                                text = "+${question.pointsForHint(i + 1, state.matchDifficulty)} ${AppStrings.pointsUnit(lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberGold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = question.hints[i],
                                        style = if (isLatest)
                                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        else
                                            MaterialTheme.typography.bodyMedium,
                                        color = if (isLatest) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Wrong attempt gentle notice
                if (state.wrongAttemptsInRound > 0 && !state.roundLocked) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CoralRose.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "😅 ${AppStrings.wrongTryAgain(lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralRose,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Bottom input & action bar
            Surface(
                color = SurfaceCard,
                tonalElevation = 4.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceOutline, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.answerInput,
                        onValueChange = onAnswerChange,
                        placeholder = { Text(AppStrings.answerPlaceholder(lang)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onSubmitAnswer() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TealMint,
                            unfocusedBorderColor = SurfaceOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedPlaceholderColor = TextMuted,
                            unfocusedPlaceholderColor = TextMuted,
                            cursorColor = TealMint,
                            focusedContainerColor = SurfaceCardHigh,
                            unfocusedContainerColor = SurfaceCardHigh
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                            .testTag("answer_input")
                    )

                    PrimaryActionButton(
                        text = AppStrings.checkAnswer(lang),
                        onClick = onSubmitAnswer,
                        enabled = state.answerInput.isNotBlank() && !state.roundLocked,
                        containerColor = TealMint,
                        contentColor = TextOnAccent,
                        testTag = "check_answer_btn"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onNextHint,
                            enabled = state.hintsShown < 5 && !state.roundLocked,
                            shape = RoundedCornerShape(14.dp),
                            color = if (state.hintsShown < 5) AmberGold.copy(alpha = 0.16f) else SurfaceCardHigh,
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 50.dp)
                                .border(
                                    1.dp,
                                    if (state.hintsShown < 5) AmberGold.copy(alpha = 0.6f) else SurfaceOutline,
                                    RoundedCornerShape(14.dp)
                                )
                                .testTag("next_hint_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = if (state.hintsShown < 5) AmberGold else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (state.hintsShown < 5) AppStrings.nextHint(lang)
                                    else if (lang == AppLanguage.AR) "كل التلميحات ظاهرة" else "All hints shown",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.hintsShown < 5) AmberGold else TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = onRequestReveal,
                            enabled = !state.roundLocked,
                            shape = RoundedCornerShape(14.dp),
                            color = CoralRose.copy(alpha = 0.12f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .border(1.dp, CoralRose.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .testTag("reveal_answer_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = CoralRose,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.revealAnswer(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CoralRose,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showRevealConfirm) {
        AlertDialog(
            onDismissRequest = onDismissReveal,
            containerColor = SurfaceCard,
            title = { Text(AppStrings.revealTitle(lang), color = TextPrimary) },
            text = { Text(AppStrings.revealBody(lang), color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmReveal,
                    modifier = Modifier.testTag("confirm_reveal_btn")
                ) {
                    Text(AppStrings.confirmReveal(lang), color = CoralRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissReveal) {
                    Text(AppStrings.cancel(lang), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun RoundResultScreen(
    state: GameUiState,
    onContinue: () -> Unit,
    onExitHome: () -> Unit
) {
    BackHandler(onBack = onExitHome)
    val lang = state.settings.language
    val outcome = state.lastOutcome ?: return
    val success = outcome.guessedCorrectly

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background((if (success) LimeSuccess else CoralRose).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (success) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = LimeSuccess,
                            modifier = Modifier.size(56.dp)
                        )
                    } else {
                        Text(text = "💡", fontSize = 44.sp)
                    }
                }

                Text(
                    text = if (success) AppStrings.wellDone(lang) else AppStrings.missedRound(lang),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (success) LimeSuccess else TextPrimary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (success) AmberGold.copy(alpha = 0.2f) else SurfaceCardHigh
                ) {
                    Text(
                        text = AppStrings.youEarned(lang, outcome.earnedPoints),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (success) AmberGold else TextMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceOutline, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = AppStrings.answerWas(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        Text(
                            text = outcome.question.answer,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        if (outcome.playerName != null) {
                            Text(
                                text = outcome.playerName,
                                style = MaterialTheme.typography.labelMedium,
                                color = TealMint
                            )
                        }
                    }
                }

                if (state.gameMode == GameMode.LOCAL_MULTI) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.rankedPlayers.forEachIndexed { idx, p ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceCard,
                                modifier = Modifier
                                    .widthIn(min = 96.dp, max = 148.dp)
                                    .border(
                                        width = if (idx == 0) 1.5.dp else 1.dp,
                                        color = if (idx == 0) AmberGold else SurfaceOutline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 0) AmberGold else TextMuted
                                    )
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${p.score}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmberGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            PrimaryActionButton(
                text = if (!state.isLastQuestion) AppStrings.nextQuestion(lang) else AppStrings.viewResults(lang),
                onClick = onContinue,
                containerColor = if (success) TealMint else AmberGold,
                contentColor = TextOnAccent,
                testTag = "round_continue_btn"
            )
        }
    }
}

@Composable
fun SummaryScreen(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)
    val lang = state.settings.language

    GameBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                Text(text = "🏆", fontSize = 68.sp)
                Text(
                    text = if (state.gameMode == GameMode.SINGLE) AppStrings.gameOver(lang)
                    else AppStrings.winnerTitle(lang),
                    style = MaterialTheme.typography.displayMedium,
                    color = AmberGold,
                    textAlign = TextAlign.Center
                )

                if (state.gameMode == GameMode.SINGLE) {
                    if (state.isNewHighScore) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TealMint.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.AR) "رقم قياسي جديد! ✨" else "New High Score! ✨",
                                style = MaterialTheme.typography.labelLarge,
                                color = TealMint,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryStatCard(
                            label = AppStrings.yourScore(lang),
                            value = "${state.singlePlayerScore}",
                            accent = AmberGold,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            label = AppStrings.bestScore(lang),
                            value = "${state.stats.highScore}",
                            accent = TealMint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SummaryStatCard(
                        label = if (lang == AppLanguage.AR) "إجابات صحيحة" else "Correct Answers",
                        value = "${state.singlePlayerCorrect} / ${state.totalRoundsInMatch}",
                        accent = LimeSuccess,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    val medals = listOf("🏆", "🥈", "🥉")
                    state.rankedPlayers.forEachIndexed { idx, p ->
                        val isWinner = idx == 0
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isWinner) AmberGold.copy(alpha = 0.16f) else SurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isWinner) 2.dp else 1.dp,
                                    color = if (isWinner) AmberGold else SurfaceOutline,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = medals.getOrElse(idx) { "#${idx + 1}" },
                                    fontSize = if (idx < 3) 28.sp else 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isWinner) AmberGold else TextPrimary
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.AR) "${p.correctCount} إجابة صحيحة" else "${p.correctCount} correct",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "${p.score} ${AppStrings.pointsUnit(lang)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isWinner) AmberGold else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryActionButton(
                    text = AppStrings.playAgain(lang),
                    onClick = onPlayAgain,
                    containerColor = AmberGold,
                    contentColor = TextOnAccent,
                    testTag = "summary_play_again_btn"
                )
                PrimaryActionButton(
                    text = AppStrings.backHome(lang),
                    onClick = onBackHome,
                    containerColor = SurfaceCardHigh,
                    contentColor = TextPrimary,
                    testTag = "summary_home_btn"
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
