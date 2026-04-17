package com.crystalgame.magical.data.repository

import android.content.Context
import com.crystalgame.magical.data.local.database.*
import com.crystalgame.magical.domain.model.*
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LevelRepository @Inject constructor(
    private val levelDao: LevelDao,
    private val context: Context
) {
    private var allLevels: List<Level> = emptyList()

    init {
        loadLevelsFromAssets()
    }

    private fun loadLevelsFromAssets() {
        try {
            val json = context.assets.open("levels.json").bufferedReader().use { it.readText() }
            val wrapper = Gson().fromJson(json, LevelsWrapper::class.java)
            allLevels = wrapper.levels
        } catch (e: Exception) {
            // Fallback: generate basic levels
            allLevels = generateFallbackLevels()
        }
    }

    fun getAllLevels(): List<Level> = allLevels

    fun getLevelById(levelId: Int): Level? = allLevels.find { it.id == levelId }

    fun getLevelsForChapter(chapter: Int): List<Level> = allLevels.filter { it.chapter == chapter }

    fun getChapterCount(): Int = allLevels.maxOfOrNull { it.chapter } ?: 7

    suspend fun recordLevelCompletion(
        playerId: String, levelId: Int, stars: Int, score: Int
    ) {
        val existing = levelDao.getLevelProgress(playerId, levelId)
        if (existing == null) {
            levelDao.insertOrUpdateLevelProgress(
                LevelProgressEntity(
                    playerId = playerId,
                    levelId = levelId,
                    stars = stars,
                    highScore = score,
                    completedAt = System.currentTimeMillis(),
                    attempts = 1,
                    isCompleted = true
                )
            )
        } else {
            // Only update if better score/stars
            if (score > existing.highScore || stars > existing.stars) {
                levelDao.updateLevelCompletion(
                    playerId, levelId,
                    maxOf(stars, existing.stars),
                    maxOf(score, existing.highScore),
                    System.currentTimeMillis()
                )
            }
        }
    }

    suspend fun incrementAttempts(playerId: String, levelId: Int) {
        val existing = levelDao.getLevelProgress(playerId, levelId)
        if (existing == null) {
            levelDao.insertOrUpdateLevelProgress(
                LevelProgressEntity(playerId = playerId, levelId = levelId, attempts = 1)
            )
        } else {
            levelDao.incrementAttempts(playerId, levelId)
        }
    }

    suspend fun getLevelProgress(playerId: String, levelId: Int): LevelProgressEntity? {
        return levelDao.getLevelProgress(playerId, levelId)
    }

    suspend fun getAllProgress(playerId: String): List<LevelProgressEntity> {
        return levelDao.getAllLevelProgress(playerId)
    }

    suspend fun isLevelUnlocked(playerId: String, levelId: Int): Boolean {
        if (levelId == 1) return true
        val previousLevel = levelDao.getLevelProgress(playerId, levelId - 1)
        return previousLevel?.isCompleted == true
    }

    suspend fun getCompletedLevelCount(playerId: String): Int {
        return levelDao.getCompletedLevelCount(playerId)
    }

    suspend fun getTotalStars(playerId: String): Int {
        return levelDao.getTotalStars(playerId)
    }

    fun observeAllProgress(playerId: String): Flow<List<LevelProgressEntity>> {
        return levelDao.observeAllProgress(playerId)
    }

    private fun generateFallbackLevels(): List<Level> {
        val levels = mutableListOf<Level>()
        var id = 1

        // Chapter 1: Emerald Forest (12 levels)
        for (i in 1..12) {
            levels.add(createLevel(id++, 1, i))
        }
        // Chapter 2-7: 8-10 levels each
        for (chapter in 2..7) {
            val count = if (chapter <= 4) 10 else 8
            for (i in 1..count) {
                levels.add(createLevel(id++, chapter, i))
            }
        }

        return levels
    }

    private fun createLevel(id: Int, chapter: Int, index: Int): Level {
        val difficulty = when {
            id <= 10 -> "EASY"
            id <= 30 -> "MEDIUM"
            id <= 50 -> "HARD"
            else -> "EXPERT"
        }
        val moves = when (difficulty) {
            "EASY" -> 30 - index
            "MEDIUM" -> 25 - (index / 2)
            "HARD" -> 20 - (index / 3)
            else -> 15
        }.coerceAtLeast(10)

        val goalType = when (index % 5) {
            0 -> "SCORE"
            1 -> "COLLECT"
            2 -> "CLEAR_OBSTACLES"
            3 -> "SCORE"
            else -> "COLLECT"
        }

        return Level(
            id = id, chapter = chapter,
            name = "Рівень $id",
            goalType = goalType,
            goalTarget = if (goalType == "COLLECT") CrystalType.values().random().name else null,
            goalValue = when (goalType) {
                "COLLECT" -> 15 + id * 2
                "SCORE" -> 2000 + id * 500
                "CLEAR_OBSTACLES" -> 3 + id / 5
                else -> 5000 + id * 300
            },
            maxMoves = moves,
            difficulty = difficulty,
            starRequirements = StarRequirements(
                oneStar = 1000 + id * 200,
                twoStars = 2000 + id * 300,
                threeStars = 3000 + id * 400
            ),
            reward = Reward(
                coins = 100 + id * 20,
                experience = 50 + id * 10
            )
        )
    }
}
