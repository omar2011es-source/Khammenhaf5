package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GamePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.AR.code) ?: AppLanguage.AR.code
        val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.AR
        return AppSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            ambientEnabled = prefs.getBoolean(KEY_AMBIENT, false),
            language = language,
            tutorialSeen = prefs.getBoolean(KEY_TUTORIAL_SEEN, false)
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_AMBIENT, settings.ambientEnabled)
            .putString(KEY_LANGUAGE, settings.language.code)
            .putBoolean(KEY_TUTORIAL_SEEN, settings.tutorialSeen)
            .apply()
    }

    fun loadStats(): GameStats {
        val catJsonStr = prefs.getString(KEY_CATEGORY_STATS, "{}") ?: "{}"
        val perCategory = LinkedHashMap<String, CategoryStats>()
        runCatching {
            val root = JSONObject(catJsonStr)
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val obj = root.getJSONObject(k)
                perCategory[k] = CategoryStats(
                    categoryId = k,
                    played = obj.optInt("played", 0),
                    correct = obj.optInt("correct", 0),
                    points = obj.optInt("points", 0)
                )
            }
        }
        return GameStats(
            highScore = prefs.getInt(KEY_HIGH_SCORE, 0),
            totalScore = prefs.getInt(KEY_TOTAL_SCORE, 0),
            gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0),
            questionsPlayed = prefs.getInt(KEY_QUESTIONS_PLAYED, 0),
            correctAnswers = prefs.getInt(KEY_CORRECT, 0),
            wrongAnswers = prefs.getInt(KEY_WRONG, 0),
            perCategory = perCategory
        )
    }

    fun saveStats(stats: GameStats) {
        val root = JSONObject()
        for ((k, v) in stats.perCategory) {
            root.put(
                k,
                JSONObject()
                    .put("played", v.played)
                    .put("correct", v.correct)
                    .put("points", v.points)
            )
        }
        prefs.edit()
            .putInt(KEY_HIGH_SCORE, stats.highScore)
            .putInt(KEY_TOTAL_SCORE, stats.totalScore)
            .putInt(KEY_GAMES_PLAYED, stats.gamesPlayed)
            .putInt(KEY_QUESTIONS_PLAYED, stats.questionsPlayed)
            .putInt(KEY_CORRECT, stats.correctAnswers)
            .putInt(KEY_WRONG, stats.wrongAnswers)
            .putString(KEY_CATEGORY_STATS, root.toString())
            .apply()
    }

    fun resetStats() {
        prefs.edit()
            .remove(KEY_HIGH_SCORE)
            .remove(KEY_TOTAL_SCORE)
            .remove(KEY_GAMES_PLAYED)
            .remove(KEY_QUESTIONS_PLAYED)
            .remove(KEY_CORRECT)
            .remove(KEY_WRONG)
            .remove(KEY_CATEGORY_STATS)
            .apply()
    }

    fun loadRecentQuestionIds(): List<String> {
        val raw = prefs.getString(KEY_RECENT_IDS, "[]") ?: "[]"
        val out = ArrayList<String>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) out.add(arr.getString(i))
        }
        return out
    }

    fun addRecentQuestionIds(ids: List<String>) {
        val merged = (loadRecentQuestionIds() + ids).distinct().takeLast(MAX_RECENT_IDS)
        val arr = JSONArray()
        merged.forEach { arr.put(it) }
        prefs.edit().putString(KEY_RECENT_IDS, arr.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "khamenha_fi_5_prefs"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_AMBIENT = "ambient_enabled"
        const val KEY_LANGUAGE = "language"
        const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        const val KEY_HIGH_SCORE = "high_score"
        const val KEY_TOTAL_SCORE = "total_score"
        const val KEY_GAMES_PLAYED = "games_played"
        const val KEY_QUESTIONS_PLAYED = "questions_played"
        const val KEY_CORRECT = "correct_answers"
        const val KEY_WRONG = "wrong_answers"
        const val KEY_CATEGORY_STATS = "category_stats"
        const val KEY_RECENT_IDS = "recent_question_ids"
        const val MAX_RECENT_IDS = 300
    }
}
