package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class QuestionRepository(private val context: Context) {

    @Volatile
    private var cache: Map<GameCategory, List<Question>>? = null

    suspend fun loadAll(): Map<GameCategory, List<Question>> = withContext(Dispatchers.IO) {
        cache?.let { return@withContext it }
        val map = LinkedHashMap<GameCategory, List<Question>>()
        for (cat in GameCategory.entries) {
            val raw = context.assets.open("questions/${cat.fileName}").bufferedReader().use { it.readText() }
            val array = JSONArray(raw)
            val list = ArrayList<Question>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val aliasesArr = obj.optJSONArray("aliases")
                val aliases = buildList {
                    if (aliasesArr != null) {
                        for (j in 0 until aliasesArr.length()) {
                            add(aliasesArr.getString(j))
                        }
                    }
                }
                val hintsArr = obj.getJSONArray("hints")
                val hints = buildList {
                    for (j in 0 until hintsArr.length()) {
                        add(hintsArr.getString(j))
                    }
                }
                val diff = Difficulty.fromId(obj.optString("difficulty", "medium"))
                if (hints.size == 5) {
                    list.add(
                        Question(
                            id = obj.getString("id"),
                            category = cat,
                            answer = obj.getString("answer"),
                            aliases = aliases,
                            difficulty = diff,
                            hints = hints
                        )
                    )
                }
            }
            map[cat] = list
        }
        cache = map
        map
    }

    fun getCategoryCount(category: GameCategory): Int {
        return cache?.get(category)?.size ?: 100
    }

    fun getTotalCount(): Int {
        return cache?.values?.sumOf { it.size } ?: 1200
    }

    suspend fun pickMatchQuestions(
        category: GameCategory?,
        difficulty: Difficulty,
        count: Int,
        recentlyUsedIds: Set<String>
    ): List<Question> = withContext(Dispatchers.Default) {
        val allMap = loadAll()
        val basePool = if (category != null) {
            allMap[category].orEmpty()
        } else {
            allMap.values.flatten()
        }

        // Filter and prioritize by difficulty tier (harder questions prioritized in ALL/HARD/EXPERT)
        val tierBuckets: List<List<Question>> = when (difficulty) {
            Difficulty.ALL -> listOf(
                basePool.filter { it.difficulty == Difficulty.EXPERT || it.difficulty == Difficulty.HARD },
                basePool.filter { it.difficulty == Difficulty.MEDIUM },
                basePool.filter { it.difficulty == Difficulty.EASY }
            )
            Difficulty.EASY -> listOf(
                basePool.filter { it.difficulty == Difficulty.EASY || it.difficulty == Difficulty.MEDIUM },
                basePool.filter { it.difficulty == Difficulty.HARD || it.difficulty == Difficulty.EXPERT }
            )
            Difficulty.MEDIUM -> listOf(
                basePool.filter { it.difficulty == Difficulty.MEDIUM },
                basePool.filter { it.difficulty == Difficulty.HARD },
                basePool.filter { it.difficulty == Difficulty.EXPERT },
                basePool.filter { it.difficulty == Difficulty.EASY }
            )
            Difficulty.HARD -> listOf(
                basePool.filter { it.difficulty == Difficulty.HARD },
                basePool.filter { it.difficulty == Difficulty.EXPERT },
                basePool.filter { it.difficulty == Difficulty.MEDIUM },
                basePool.filter { it.difficulty == Difficulty.EASY }
            )
            Difficulty.EXPERT -> listOf(
                basePool.filter { it.difficulty == Difficulty.EXPERT },
                basePool.filter { it.difficulty == Difficulty.HARD },
                basePool.filter { it.difficulty == Difficulty.MEDIUM },
                basePool.filter { it.difficulty == Difficulty.EASY }
            )
        }

        val orderedPool = ArrayList<Question>(basePool.size)
        for (bucket in tierBuckets) {
            val fresh = bucket.filter { it.id !in recentlyUsedIds }.shuffled()
            val stale = bucket.filter { it.id in recentlyUsedIds }.shuffled()
            orderedPool.addAll(fresh)
            orderedPool.addAll(stale)
        }

        val selected = ArrayList<Question>(count)
        val seenIds = HashSet<String>()
        for (q in orderedPool) {
            if (seenIds.add(q.id)) {
                selected.add(q)
            }
            if (selected.size >= count) break
        }
        // If unlimited multiplayer requests more turns than unique questions in the selected pool,
        // keep filling with reshuffled cycles from orderedPool so every player gets all their turns.
        if (selected.size < count && orderedPool.isNotEmpty()) {
            val uniquePool = orderedPool.distinctBy { it.id }
            while (selected.size < count) {
                for (q in uniquePool.shuffled()) {
                    selected.add(q)
                    if (selected.size >= count) break
                }
            }
        }
        selected
    }
}
