package com.crystalgame.magical.data.local.database

import androidx.room.*

// ==================== ENTITIES ====================

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey
    val playerId: String,
    val username: String,
    val email: String = "",
    val level: Int = 1,
    val experience: Int = 0,
    val totalScore: Int = 0,
    val coins: Int = 1000,
    val gems: Int = 0,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val lastHeartRestoreTime: Long = System.currentTimeMillis(),
    val avatar: String = "avatar_default",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "level_progress",
    primaryKeys = ["playerId", "levelId"]
)
data class LevelProgressEntity(
    val playerId: String,
    val levelId: Int,
    val stars: Int = 0,
    val highScore: Int = 0,
    val completedAt: Long? = null,
    val attempts: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val achievementId: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Int = 0,
    val maxProgress: Int = 1
)

@Entity(tableName = "boosters")
data class BoosterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playerId: String,
    val type: String,
    val quantity: Int,
    val boughtAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey
    val playerId: String,
    val username: String = "",
    val rank: Int = 0,
    val score: Int = 0,
    val level: Int = 0,
    val lastUpdateTime: Long = System.currentTimeMillis()
)
