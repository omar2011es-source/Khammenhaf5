package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.HandoffScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalMultiplayerSetupScreen
import com.example.ui.screens.OnlineLobbyScreen
import com.example.ui.screens.PlayingScreen
import com.example.ui.screens.RoundResultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SinglePlayerSetupScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.screens.TutorialDialog
import com.example.ui.theme.KhamenhaTheme
import com.example.ui.theme.MidnightBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhamenhaTheme {
                KhamenhaApp()
            }
        }
    }
}

@Composable
fun KhamenhaApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val layoutDirection = if (state.settings.language == AppLanguage.AR) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MidnightBg
        ) {
            Crossfade(
                targetState = state.screen,
                animationSpec = tween(220),
                label = "screen_crossfade"
            ) { screen ->
                when (screen) {
                    AppScreen.SPLASH -> SplashScreen(
                        language = state.settings.language,
                        totalQuestions = state.totalQuestionsLoaded,
                        onStart = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.HOME -> HomeScreen(
                        state = state,
                        onSinglePlayer = { viewModel.openSingleSetup() },
                        onLocalMulti = { viewModel.openLocalSetup() },
                        onOnlineMulti = { viewModel.navigateTo(AppScreen.ONLINE_LOBBY) },
                        onCategoryClick = { cat -> viewModel.openSingleSetup(cat) },
                        onDifficultyChange = viewModel::setHomeDifficulty,
                        onOpenStats = { viewModel.navigateTo(AppScreen.STATS) },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        onOpenTutorial = viewModel::openTutorial
                    )

                    AppScreen.SINGLE_SETUP -> SinglePlayerSetupScreen(
                        state = state,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                        onSelectCategory = viewModel::setSetupCategory,
                        onSelectDifficulty = viewModel::setSetupDifficulty,
                        onSelectRounds = viewModel::setSetupRounds,
                        onStart = viewModel::startSinglePlayerGame
                    )

                    AppScreen.LOCAL_SETUP -> LocalMultiplayerSetupScreen(
                        state = state,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                        onPlayerCountChange = viewModel::setSetupPlayerCount,
                        onAddPlayer = viewModel::addPlayer,
                        onRemovePlayer = viewModel::removePlayer,
                        onPlayerNameChange = viewModel::updatePlayerName,
                        onSelectCategory = viewModel::setSetupCategory,
                        onSelectDifficulty = viewModel::setSetupDifficulty,
                        onSelectRounds = viewModel::setSetupRounds,
                        onStart = viewModel::startLocalMultiplayerGame
                    )

                    AppScreen.ONLINE_LOBBY -> OnlineLobbyScreen(
                        language = state.settings.language,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                        onGoLocalMulti = { viewModel.openLocalSetup() },
                        onGoSinglePlayer = { viewModel.openSingleSetup() }
                    )

                    AppScreen.HANDOFF -> HandoffScreen(
                        state = state,
                        onReady = viewModel::startPlayerTurn,
                        onExitHome = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.PLAYING -> PlayingScreen(
                        state = state,
                        onAnswerChange = viewModel::updateAnswerInput,
                        onSubmitAnswer = viewModel::submitAnswer,
                        onNextHint = viewModel::revealNextHint,
                        onRequestReveal = viewModel::requestRevealAnswer,
                        onConfirmReveal = viewModel::confirmRevealAnswer,
                        onDismissReveal = viewModel::dismissRevealConfirm,
                        onExitHome = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.ROUND_RESULT -> RoundResultScreen(
                        state = state,
                        onContinue = viewModel::proceedAfterRoundResult,
                        onExitHome = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.SUMMARY -> SummaryScreen(
                        state = state,
                        onPlayAgain = viewModel::replayLastMatch,
                        onBackHome = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.STATS -> StatsScreen(
                        state = state,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        state = state,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                        onToggleSound = viewModel::toggleSound,
                        onToggleAmbient = viewModel::toggleAmbient,
                        onSelectLanguage = viewModel::setLanguage,
                        onResetStats = viewModel::resetAllStats
                    )
                }
            }

            if (state.showTutorial) {
                TutorialDialog(
                    language = state.settings.language,
                    onDismiss = viewModel::dismissTutorial
                )
            }
        }
    }
}
