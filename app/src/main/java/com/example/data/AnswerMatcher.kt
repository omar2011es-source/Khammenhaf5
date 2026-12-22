package com.example.data

import kotlin.math.abs
import kotlin.math.min

object AnswerMatcher {

    private val tashkeelRegex = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val punctRegex = Regex("[\\p{Punct}،؛؟!«»\"'`ـ]")
    private val multiSpaceRegex = Regex("\\s+")

    fun normalize(raw: String): String {
        var s = raw.trim().lowercase()
        s = tashkeelRegex.replace(s, "")
        s = s
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
        // Convert Arabic-Indic digits to ASCII digits
        s = buildString(s.length) {
            for (ch in s) {
                when (ch) {
                    in '٠'..'٩' -> append('0' + (ch - '٠'))
                    in '۰'..'۹' -> append('0' + (ch - '۰'))
                    else -> append(ch)
                }
            }
        }
        s = punctRegex.replace(s, " ")
        s = multiSpaceRegex.replace(s, " ").trim()
        return s
    }

    private fun stripDefiniteArticle(s: String): String {
        return s.split(" ").joinToString(" ") { token ->
            if (token.startsWith("ال") && token.length > 3) token.removePrefix("ال") else token
        }.trim()
    }

    fun isCorrectGuess(userInput: String, question: Question): Boolean {
        val guess = normalize(userInput)
        if (guess.isBlank()) return false
        val guessNoAl = stripDefiniteArticle(guess)

        val accepted = buildList {
            add(question.answer)
            addAll(question.aliases)
        }

        val isNumericAnswer = question.category == GameCategory.NUMBERS &&
            normalize(question.answer).all { it.isDigit() }

        for (candidateRaw in accepted) {
            val candidate = normalize(candidateRaw)
            if (candidate.isBlank()) continue
            val candidateNoAl = stripDefiniteArticle(candidate)

            // Exact match (with or without Arabic "ال")
            if (guess == candidate || guessNoAl == candidateNoAl) return true

            // Avoid fuzzy edits on pure digits so "5" never matches "6"
            if (isNumericAnswer && guess.all { it.isDigit() }) continue

            // Compact no-space comparison (e.g., "مو صلاح" / "ابوتريكه")
            val gCompact = guessNoAl.replace(" ", "")
            val cCompact = candidateNoAl.replace(" ", "")
            if (gCompact == cCompact) return true

            // Strict bounded Levenshtein tolerance for minor typos
            val maxLen = maxOf(gCompact.length, cCompact.length)
            if (maxLen >= 4 && abs(gCompact.length - cCompact.length) <= 2) {
                val allowed = when {
                    maxLen <= 5 -> 1
                    maxLen <= 10 -> 1
                    else -> 2
                }
                if (levenshtein(gCompact, cCompact) <= allowed) return true
            }
        }
        return false
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            val ca = a[i - 1]
            for (j in 1..b.length) {
                val cost = if (ca == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}
