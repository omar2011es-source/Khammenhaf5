package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.LimeSuccess
import com.example.ui.theme.OrangeWarm
import com.example.ui.theme.PinkPop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.TealMint
import com.example.ui.theme.VioletGlow

enum class GameCategory(
    val id: String,
    val fileName: String,
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val accent: Color
) {
    NUMBERS("numbers", "numbers.json", "🔢", "أرقام", "Numbers", SkyBlue),
    ANIME("anime", "anime.json", "🍥", "أنمي", "Anime", PinkPop),
    ANIMALS("animals", "animals.json", "🐾", "حيوانات", "Animals", EmeraldPop),
    FOODS("foods", "foods.json", "🍕", "أكلات", "Foods", OrangeWarm),
    CLOTHING("clothing", "clothing.json", "👕", "ملابس", "Clothing", VioletGlow),
    FOOTBALL("football", "football.json", "⚽", "لاعبين كرة قدم", "Footballers", LimeSuccess),
    FRUITS("fruits", "fruits.json", "🍎", "فواكه", "Fruits", CoralRose),
    RIDDLES("riddles", "riddles.json", "🧩", "ألغاز", "Riddles", AmberGold),
    GAMES("games", "games.json", "🎮", "ألعاب", "Games", TealMint),
    PLACES("places", "places.json", "🌍", "دول ومدن", "Countries & Cities", SkyBlue),
    JOBS("jobs", "jobs.json", "👨‍💼", "وظائف", "Professions", AmberGold),
    DIVERSE("diverse", "diverse.json", "🎲", "متنوع", "Diverse", VioletGlow);

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.AR) titleAr else titleEn

    companion object {
        fun fromId(id: String): GameCategory =
            entries.firstOrNull { it.id == id } ?: DIVERSE
    }
}

enum class Difficulty(
    val id: String,
    val emoji: String,
    val labelAr: String,
    val labelEn: String,
    val pointMultiplier: Int
) {
    ALL("all", "✨", "الكل", "All", 1),
    EASY("easy", "🟢", "سهل", "Easy", 1),
    MEDIUM("medium", "🟡", "متوسط", "Medium", 1),
    HARD("hard", "🔴", "صعب", "Hard", 1),
    EXPERT("expert", "🔥", "خبير", "Expert", 2);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn

    companion object {
        fun fromId(id: String): Difficulty =
            entries.firstOrNull { it.id == id } ?: ALL
    }
}

enum class AppLanguage(val code: String, val label: String) {
    AR("ar", "العربية (المصرية)"),
    EN("en", "English UI")
}

data class Question(
    val id: String,
    val category: GameCategory,
    val answer: String,
    val aliases: List<String>,
    val difficulty: Difficulty,
    val hints: List<String>
) {
    fun basePointsForHint(hintsShown: Int): Int {
        val raw = (6 - hintsShown).coerceIn(1, 5)
        return raw
    }

    fun pointsForHint(hintsShown: Int, selectedDifficulty: Difficulty): Int {
        val multiplier = if (selectedDifficulty == Difficulty.EXPERT) 2 else 1
        return basePointsForHint(hintsShown) * multiplier
    }
}

enum class GameMode {
    SINGLE,
    LOCAL_MULTI
}

data class LocalPlayer(
    val index: Int,
    val name: String,
    val score: Int = 0,
    val correctCount: Int = 0
)

data class RoundOutcome(
    val question: Question,
    val playerName: String?,
    val guessedCorrectly: Boolean,
    val revealed: Boolean,
    val earnedPoints: Int,
    val hintsUsed: Int,
    val wrongAttempts: Int
)

data class CategoryStats(
    val categoryId: String,
    val played: Int = 0,
    val correct: Int = 0,
    val points: Int = 0
)

data class GameStats(
    val highScore: Int = 0,
    val totalScore: Int = 0,
    val gamesPlayed: Int = 0,
    val questionsPlayed: Int = 0,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val perCategory: Map<String, CategoryStats> = emptyMap()
) {
    val averagePointsPerQuestion: Double
        get() = if (questionsPlayed == 0) 0.0 else totalScore.toDouble() / questionsPlayed.toDouble()

    val bestCategory: GameCategory?
        get() = perCategory.values
            .filter { it.played > 0 }
            .maxByOrNull { it.points }
            ?.let { GameCategory.fromId(it.categoryId) }
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val ambientEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.AR,
    val tutorialSeen: Boolean = false
)

enum class AppScreen {
    SPLASH,
    HOME,
    SINGLE_SETUP,
    LOCAL_SETUP,
    ONLINE_LOBBY,
    PLAYING,
    HANDOFF,
    ROUND_RESULT,
    SUMMARY,
    STATS,
    SETTINGS
}
