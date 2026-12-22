package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.AnswerMatcher
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.AppSettings
import com.example.data.CategoryStats
import com.example.data.Difficulty
import com.example.data.GameCategory
import com.example.data.GameMode
import com.example.data.GamePreferences
import com.example.data.GameStats
import com.example.data.LocalPlayer
import com.example.data.OnlineMultiplayerRepository
import com.example.data.Question
import com.example.data.QuestionRepository
import com.example.data.RoundOutcome
import com.example.data.UnconfiguredOnlineMultiplayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val screen: AppScreen = AppScreen.SPLASH,
    val isLoadingQuestions: Boolean = true,
    val totalQuestionsLoaded: Int = 1200,
    val categoryCounts: Map<GameCategory, Int> = emptyMap(),
    val settings: AppSettings = AppSettings(),
    val stats: GameStats = GameStats(),
    val showTutorial: Boolean = false,
    val selectedHomeDifficulty: Difficulty = Difficulty.ALL,

    // Setup state
    val setupCategory: GameCategory? = GameCategory.DIVERSE,
    val setupDifficulty: Difficulty = Difficulty.ALL,
    val setupRounds: Int = 10,
    val setupPlayerCount: Int = 2,
    val setupPlayerNames: List<String> = listOf("عمر", "أحمد", "محمد", "سارة"),

    // Active match state
    val gameMode: GameMode = GameMode.SINGLE,
    val matchCategory: GameCategory? = null,
    val matchDifficulty: Difficulty = Difficulty.ALL,
    val matchQuestions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val players: List<LocalPlayer> = emptyList(),
    val turnPlayerSequence: List<Int> = emptyList(),
    val isTiebreaker: Boolean = false,
    val tiebreakerCount: Int = 0,

    // Current round state
    val hintsShown: Int = 1,
    val answerInput: String = "",
    val wrongAttemptsInRound: Int = 0,
    val wrongFeedbackTick: Int = 0,
    val roundLocked: Boolean = false,
    val showRevealConfirm: Boolean = false,
    val singlePlayerScore: Int = 0,
    val singlePlayerCorrect: Int = 0,
    val lastOutcome: RoundOutcome? = null,
    val isNewHighScore: Boolean = false,

    // Extensible backend flag for Online Multiplayer
    val isOnlineBackendConfigured: Boolean = false
) {
    val currentQuestion: Question?
        get() = matchQuestions.getOrNull(currentQuestionIndex)

    val currentPlayer: LocalPlayer?
        get() {
            if (gameMode != GameMode.LOCAL_MULTI) return null
            val idx = turnPlayerSequence.getOrNull(currentQuestionIndex) ?: return null
            return players.firstOrNull { it.index == idx }
        }

    val availablePoints: Int
        get() = currentQuestion?.pointsForHint(hintsShown, matchDifficulty) ?: 0

    val rankedPlayers: List<LocalPlayer>
        get() = players.sortedByDescending { it.score }

    val totalRoundsInMatch: Int
        get() = matchQuestions.size

    val isLastQuestion: Boolean
        get() = currentQuestionIndex >= matchQuestions.lastIndex
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val questionRepo = QuestionRepository(application.applicationContext)
    private val prefs = GamePreferences(application.applicationContext)
    val onlineRepo: OnlineMultiplayerRepository = UnconfiguredOnlineMultiplayerRepository()

    private val initialSettings = prefs.loadSettings()
    private val soundEngine = SoundEngine(
        initialSoundEnabled = initialSettings.soundEnabled,
        initialAmbientEnabled = initialSettings.ambientEnabled
    )

    private val _uiState = MutableStateFlow(
        GameUiState(
            settings = initialSettings,
            stats = prefs.loadStats(),
            isOnlineBackendConfigured = onlineRepo.isBackendConfigured
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var usedMatchQuestionIds: MutableSet<String> = mutableSetOf()

    init {
        viewModelScope.launch {
            val loaded = questionRepo.loadAll()
            val counts = loaded.mapValues { it.value.size }
            _uiState.update {
                it.copy(
                    isLoadingQuestions = false,
                    categoryCounts = counts,
                    totalQuestionsLoaded = counts.values.sum()
                )
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundEngine.playTap()
        _uiState.update { state ->
            val showTut = if (screen == AppScreen.HOME && !state.settings.tutorialSeen) true else state.showTutorial
            state.copy(screen = screen, showTutorial = showTut)
        }
    }

    fun dismissTutorial() {
        soundEngine.playTap()
        val updatedSettings = _uiState.value.settings.copy(tutorialSeen = true)
        prefs.saveSettings(updatedSettings)
        _uiState.update { it.copy(settings = updatedSettings, showTutorial = false) }
    }

    fun openTutorial() {
        soundEngine.playTap()
        _uiState.update { it.copy(showTutorial = true) }
    }

    fun setHomeDifficulty(difficulty: Difficulty) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedHomeDifficulty = difficulty, setupDifficulty = difficulty) }
    }

    fun openSingleSetup(category: GameCategory? = null) {
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                setupCategory = category ?: it.setupCategory ?: GameCategory.DIVERSE,
                setupDifficulty = it.selectedHomeDifficulty,
                setupRounds = if (it.setupRounds in listOf(5, 10, 15, 20)) it.setupRounds else 10,
                screen = AppScreen.SINGLE_SETUP
            )
        }
    }

    fun openLocalSetup(category: GameCategory? = null) {
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                setupCategory = category, // null = all categories mixed
                setupDifficulty = it.selectedHomeDifficulty,
                setupRounds = if (it.setupRounds in listOf(3, 5, 7, 10)) it.setupRounds else 3,
                screen = AppScreen.LOCAL_SETUP
            )
        }
    }

    fun setSetupCategory(category: GameCategory?) {
        soundEngine.playTap()
        _uiState.update { it.copy(setupCategory = category) }
    }

    fun setSetupDifficulty(difficulty: Difficulty) {
        soundEngine.playTap()
        _uiState.update { it.copy(setupDifficulty = difficulty) }
    }

    fun setSetupRounds(rounds: Int) {
        soundEngine.playTap()
        _uiState.update { it.copy(setupRounds = rounds) }
    }

    fun setSetupPlayerCount(count: Int) {
        soundEngine.playTap()
        val safeCount = count.coerceAtLeast(2)
        _uiState.update { state ->
            val names = state.setupPlayerNames.toMutableList()
            while (names.size < safeCount) {
                names.add("")
            }
            state.copy(
                setupPlayerCount = safeCount,
                setupPlayerNames = names
            )
        }
    }

    fun addPlayer() {
        soundEngine.playTap()
        _uiState.update { state ->
            val newCount = state.setupPlayerCount + 1
            val names = state.setupPlayerNames.toMutableList()
            while (names.size < newCount) {
                names.add("")
            }
            state.copy(
                setupPlayerCount = newCount,
                setupPlayerNames = names
            )
        }
    }

    fun removePlayer(index: Int) {
        soundEngine.playTap()
        _uiState.update { state ->
            if (state.setupPlayerCount <= 2) return@update state
            val names = state.setupPlayerNames.toMutableList()
            if (index in names.indices) {
                names.removeAt(index)
            }
            val newCount = (state.setupPlayerCount - 1).coerceAtLeast(2)
            while (names.size < newCount) {
                names.add("")
            }
            state.copy(
                setupPlayerCount = newCount,
                setupPlayerNames = names
            )
        }
    }

    fun updatePlayerName(index: Int, name: String) {
        _uiState.update { state ->
            val copy = state.setupPlayerNames.toMutableList()
            while (copy.size <= index) copy.add("")
            copy[index] = name.take(18)
            state.copy(setupPlayerNames = copy)
        }
    }

    fun startSinglePlayerGame() {
        val state = _uiState.value
        soundEngine.playTap()
        viewModelScope.launch {
            val recent = prefs.loadRecentQuestionIds().toSet()
            val picked = questionRepo.pickMatchQuestions(
                category = state.setupCategory,
                difficulty = state.setupDifficulty,
                count = state.setupRounds,
                recentlyUsedIds = recent
            )
            usedMatchQuestionIds = picked.map { it.id }.toMutableSet()
            prefs.addRecentQuestionIds(picked.map { it.id })

            _uiState.update {
                it.copy(
                    gameMode = GameMode.SINGLE,
                    matchCategory = state.setupCategory,
                    matchDifficulty = state.setupDifficulty,
                    matchQuestions = picked,
                    currentQuestionIndex = 0,
                    players = emptyList(),
                    turnPlayerSequence = emptyList(),
                    isTiebreaker = false,
                    tiebreakerCount = 0,
                    hintsShown = 1,
                    answerInput = "",
                    wrongAttemptsInRound = 0,
                    roundLocked = false,
                    showRevealConfirm = false,
                    singlePlayerScore = 0,
                    singlePlayerCorrect = 0,
                    lastOutcome = null,
                    isNewHighScore = false,
                    screen = AppScreen.PLAYING
                )
            }
        }
    }

    fun startLocalMultiplayerGame() {
        val state = _uiState.value
        soundEngine.playTap()
        val count = state.setupPlayerCount.coerceAtLeast(2)
        val lang = state.settings.language
        val builtPlayers = (0 until count).map { i ->
            val rawName = state.setupPlayerNames.getOrNull(i).orEmpty().trim()
            val fallback = if (lang == AppLanguage.AR) "لاعب ${i + 1}" else "Player ${i + 1}"
            LocalPlayer(index = i, name = rawName.ifBlank { fallback })
        }
        val roundsPerPlayer = state.setupRounds.coerceIn(1, 15)
        val totalTurns = roundsPerPlayer * count
        val turnSeq = (0 until totalTurns).map { it % count }

        viewModelScope.launch {
            val recent = prefs.loadRecentQuestionIds().toSet()
            val picked = questionRepo.pickMatchQuestions(
                category = state.setupCategory,
                difficulty = state.setupDifficulty,
                count = totalTurns,
                recentlyUsedIds = recent
            )
            usedMatchQuestionIds = picked.map { it.id }.toMutableSet()
            prefs.addRecentQuestionIds(picked.map { it.id })

            _uiState.update {
                it.copy(
                    gameMode = GameMode.LOCAL_MULTI,
                    matchCategory = state.setupCategory,
                    matchDifficulty = state.setupDifficulty,
                    matchQuestions = picked,
                    currentQuestionIndex = 0,
                    players = builtPlayers,
                    turnPlayerSequence = turnSeq,
                    isTiebreaker = false,
                    tiebreakerCount = 0,
                    hintsShown = 1,
                    answerInput = "",
                    wrongAttemptsInRound = 0,
                    roundLocked = false,
                    showRevealConfirm = false,
                    singlePlayerScore = 0,
                    singlePlayerCorrect = 0,
                    lastOutcome = null,
                    isNewHighScore = false,
                    screen = AppScreen.HANDOFF
                )
            }
        }
    }

    fun startPlayerTurn() {
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAYING,
                hintsShown = 1,
                answerInput = "",
                wrongAttemptsInRound = 0,
                roundLocked = false,
                showRevealConfirm = false
            )
        }
    }

    fun updateAnswerInput(value: String) {
        _uiState.update { it.copy(answerInput = value) }
    }

    fun revealNextHint() {
        val state = _uiState.value
        if (state.roundLocked || state.hintsShown >= 5) return
        soundEngine.playHintReveal()
        _uiState.update { it.copy(hintsShown = (it.hintsShown + 1).coerceAtMost(5)) }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.roundLocked) return
        val guess = state.answerInput.trim()
        if (guess.isBlank()) return

        if (AnswerMatcher.isCorrectGuess(guess, question)) {
            val earned = question.pointsForHint(state.hintsShown, state.matchDifficulty)
            soundEngine.playCorrect()
            soundEngine.playPoints()
            completeRound(question = question, guessedCorrectly = true, revealed = false, earnedPoints = earned)
        } else {
            soundEngine.playWrong()
            // Do not deduct points immediately; let player try again or open next hint
            val updatedStats = state.stats.copy(wrongAnswers = state.stats.wrongAnswers + 1)
            prefs.saveStats(updatedStats)
            _uiState.update {
                it.copy(
                    wrongAttemptsInRound = it.wrongAttemptsInRound + 1,
                    wrongFeedbackTick = it.wrongFeedbackTick + 1,
                    stats = updatedStats
                )
            }
        }
    }

    fun requestRevealAnswer() {
        soundEngine.playTap()
        if (_uiState.value.roundLocked) return
        _uiState.update { it.copy(showRevealConfirm = true) }
    }

    fun dismissRevealConfirm() {
        soundEngine.playTap()
        _uiState.update { it.copy(showRevealConfirm = false) }
    }

    fun confirmRevealAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.roundLocked) return
        soundEngine.playRoundEnd()
        completeRound(question = question, guessedCorrectly = false, revealed = true, earnedPoints = 0)
    }

    private fun completeRound(
        question: Question,
        guessedCorrectly: Boolean,
        revealed: Boolean,
        earnedPoints: Int
    ) {
        val state = _uiState.value
        val activePlayer = state.currentPlayer

        val updatedPlayers = if (state.gameMode == GameMode.LOCAL_MULTI && activePlayer != null) {
            state.players.map { p ->
                if (p.index == activePlayer.index) {
                    p.copy(
                        score = p.score + earnedPoints,
                        correctCount = p.correctCount + if (guessedCorrectly) 1 else 0
                    )
                } else p
            }
        } else state.players

        val newSingleScore = if (state.gameMode == GameMode.SINGLE) state.singlePlayerScore + earnedPoints else state.singlePlayerScore
        val newSingleCorrect = if (state.gameMode == GameMode.SINGLE && guessedCorrectly) state.singlePlayerCorrect + 1 else state.singlePlayerCorrect

        // Persist local stats for every round
        val catId = question.category.id
        val prevCat = state.stats.perCategory[catId] ?: CategoryStats(categoryId = catId)
        val nextCat = prevCat.copy(
            played = prevCat.played + 1,
            correct = prevCat.correct + if (guessedCorrectly) 1 else 0,
            points = prevCat.points + earnedPoints
        )
        val updatedPerCat = state.stats.perCategory.toMutableMap().apply { put(catId, nextCat) }
        val updatedStats = state.stats.copy(
            totalScore = state.stats.totalScore + earnedPoints,
            questionsPlayed = state.stats.questionsPlayed + 1,
            correctAnswers = state.stats.correctAnswers + if (guessedCorrectly) 1 else 0,
            perCategory = updatedPerCat
        )
        prefs.saveStats(updatedStats)

        val outcome = RoundOutcome(
            question = question,
            playerName = activePlayer?.name,
            guessedCorrectly = guessedCorrectly,
            revealed = revealed,
            earnedPoints = earnedPoints,
            hintsUsed = state.hintsShown,
            wrongAttempts = state.wrongAttemptsInRound
        )

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                singlePlayerScore = newSingleScore,
                singlePlayerCorrect = newSingleCorrect,
                stats = updatedStats,
                roundLocked = true,
                showRevealConfirm = false,
                lastOutcome = outcome,
                screen = AppScreen.ROUND_RESULT
            )
        }
    }

    fun proceedAfterRoundResult() {
        val state = _uiState.value
        soundEngine.playTap()
        if (!state.isLastQuestion) {
            val nextIdx = state.currentQuestionIndex + 1
            val nextScreen = if (state.gameMode == GameMode.LOCAL_MULTI) AppScreen.HANDOFF else AppScreen.PLAYING
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIdx,
                    hintsShown = 1,
                    answerInput = "",
                    wrongAttemptsInRound = 0,
                    roundLocked = false,
                    showRevealConfirm = false,
                    screen = nextScreen
                )
            }
            return
        }

        // Match finished — check for tiebreaker in Local Multiplayer
        if (state.gameMode == GameMode.LOCAL_MULTI && state.players.isNotEmpty()) {
            val topScore = state.players.maxOf { it.score }
            val tiedTop = state.players.filter { it.score == topScore }
            if (tiedTop.size > 1 && state.tiebreakerCount < 3) {
                startTiebreaker(tiedTop)
                return
            }
        }

        // Finalize stats & high score
        val finalScore = if (state.gameMode == GameMode.SINGLE) {
            state.singlePlayerScore
        } else {
            state.players.maxOfOrNull { it.score } ?: 0
        }
        val isNewBest = finalScore > state.stats.highScore && finalScore > 0
        val updatedStats = state.stats.copy(
            highScore = maxOf(state.stats.highScore, finalScore),
            gamesPlayed = state.stats.gamesPlayed + 1
        )
        prefs.saveStats(updatedStats)
        soundEngine.playWin()

        _uiState.update {
            it.copy(
                stats = updatedStats,
                isNewHighScore = isNewBest,
                screen = AppScreen.SUMMARY
            )
        }
    }

    private fun startTiebreaker(tiedPlayers: List<LocalPlayer>) {
        val state = _uiState.value
        viewModelScope.launch {
            val picked = questionRepo.pickMatchQuestions(
                category = state.matchCategory,
                difficulty = state.matchDifficulty,
                count = tiedPlayers.size,
                recentlyUsedIds = usedMatchQuestionIds + prefs.loadRecentQuestionIds()
            )
            usedMatchQuestionIds.addAll(picked.map { it.id })
            prefs.addRecentQuestionIds(picked.map { it.id })

            _uiState.update {
                it.copy(
                    matchQuestions = picked,
                    currentQuestionIndex = 0,
                    turnPlayerSequence = tiedPlayers.map { p -> p.index },
                    isTiebreaker = true,
                    tiebreakerCount = it.tiebreakerCount + 1,
                    hintsShown = 1,
                    answerInput = "",
                    wrongAttemptsInRound = 0,
                    roundLocked = false,
                    showRevealConfirm = false,
                    screen = AppScreen.HANDOFF
                )
            }
        }
    }

    fun replayLastMatch() {
        val state = _uiState.value
        if (state.gameMode == GameMode.SINGLE) {
            startSinglePlayerGame()
        } else {
            startLocalMultiplayerGame()
        }
    }

    fun toggleSound(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(soundEnabled = enabled)
        prefs.saveSettings(updated)
        soundEngine.updateSettings(updated.soundEnabled, updated.ambientEnabled)
        if (enabled) soundEngine.playTap()
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleAmbient(enabled: Boolean) {
        val updated = _uiState.value.settings.copy(ambientEnabled = enabled)
        prefs.saveSettings(updated)
        soundEngine.updateSettings(updated.soundEnabled, updated.ambientEnabled)
        soundEngine.playTap()
        _uiState.update { it.copy(settings = updated) }
    }

    fun setLanguage(language: AppLanguage) {
        soundEngine.playTap()
        val updated = _uiState.value.settings.copy(language = language)
        prefs.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun resetAllStats() {
        soundEngine.playTap()
        prefs.resetStats()
        _uiState.update { it.copy(stats = GameStats()) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
