package com.crystalgame.magical.data.local.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players LIMIT 1")
    suspend fun getCurrentPlayer(): PlayerEntity?

    @Query("SELECT * FROM players WHERE playerId = :playerId")
    suspend fun getPlayerById(playerId: String): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlayer(player: PlayerEntity)

    @Query("UPDATE players SET coins = coins + :amount WHERE playerId = :playerId")
    suspend fun addCoins(playerId: String, amount: Int)

    @Query("UPDATE players SET coins = coins - :amount WHERE playerId = :playerId AND coins >= :amount")
    suspend fun removeCoins(playerId: String, amount: Int): Int

    @Query("UPDATE players SET gems = gems + :amount WHERE playerId = :playerId")
    suspend fun addGems(playerId: String, amount: Int)

    @Query("UPDATE players SET gems = gems - :amount WHERE playerId = :playerId AND gems >= :amount")
    suspend fun removeGems(playerId: String, amount: Int): Int

    @Query("UPDATE players SET experience = experience + :amount WHERE playerId = :playerId")
    suspend fun addExperience(playerId: String, amount: Int)

    @Query("UPDATE players SET totalScore = totalScore + :amount WHERE playerId = :playerId")
    suspend fun addTotalScore(playerId: String, amount: Int)

    @Query("UPDATE players SET level = level + 1, experience = experience - :expNeeded WHERE playerId = :playerId")
    suspend fun levelUp(playerId: String, expNeeded: Int)

    @Query("UPDATE players SET hearts = :hearts, lastHeartRestoreTime = :time WHERE playerId = :playerId")
    suspend fun updateHearts(playerId: String, hearts: Int, time: Long = System.currentTimeMillis())

    @Query("UPDATE players SET avatar = :avatar WHERE playerId = :playerId")
    suspend fun updateAvatar(playerId: String, avatar: String)

    @Query("SELECT * FROM players LIMIT 1")
    fun observeCurrentPlayer(): Flow<PlayerEntity?>
}

@Dao
interface LevelDao {
    @Query("SELECT * FROM level_progress WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun getLevelProgress(playerId: String, levelId: Int): LevelProgressEntity?

    @Query("SELECT * FROM level_progress WHERE playerId = :playerId ORDER BY levelId")
    suspend fun getAllLevelProgress(playerId: String): List<LevelProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLevelProgress(progress: LevelProgressEntity)

    @Query("UPDATE level_progress SET stars = :stars, highScore = :score, isCompleted = 1, completedAt = :timestamp WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun updateLevelCompletion(
        playerId: String, levelId: Int, stars: Int, score: Int, timestamp: Long
    )

    @Query("UPDATE level_progress SET attempts = attempts + 1 WHERE playerId = :playerId AND levelId = :levelId")
    suspend fun incrementAttempts(playerId: String, levelId: Int)

    @Query("SELECT COUNT(*) FROM level_progress WHERE playerId = :playerId AND isCompleted = 1")
    suspend fun getCompletedLevelCount(playerId: String): Int

    @Query("SELECT COALESCE(SUM(stars), 0) FROM level_progress WHERE playerId = :playerId")
    suspend fun getTotalStars(playerId: String): Int

    @Query("SELECT MAX(levelId) FROM level_progress WHERE playerId = :playerId AND isCompleted = 1")
    suspend fun getHighestCompletedLevel(playerId: String): Int?

    @Query("SELECT * FROM level_progress WHERE playerId = :playerId ORDER BY levelId")
    fun observeAllProgress(playerId: String): Flow<List<LevelProgressEntity>>
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievements(): List<AchievementEntity>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAchievement(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAchievements(achievements: List<AchievementEntity>)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE achievementId = :id")
    suspend fun unlockAchievement(id: String, timestamp: Long)

    @Query("UPDATE achievements SET progress = :progress WHERE achievementId = :id")
    suspend fun updateProgress(id: String, progress: Int)

    @Query("SELECT * FROM achievements")
    fun observeAllAchievements(): Flow<List<AchievementEntity>>
}

@Dao
interface BoosterDao {
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM boosters WHERE playerId = :playerId AND type = :type")
    suspend fun getBoosterCount(playerId: String, type: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBooster(booster: BoosterEntity)

    @Query("UPDATE boosters SET quantity = quantity - 1 WHERE playerId = :playerId AND type = :type AND quantity > 0")
    suspend fun useBooster(playerId: String, type: String): Int

    @Query("SELECT * FROM boosters WHERE playerId = :playerId")
    suspend fun getAllBoosters(playerId: String): List<BoosterEntity>

    @Query("SELECT * FROM boosters WHERE playerId = :playerId")
    fun observeBoosters(playerId: String): Flow<List<BoosterEntity>>
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY score DESC LIMIT 100")
    suspend fun getTopPlayers(): List<LeaderboardEntity>

    @Query("SELECT * FROM leaderboard WHERE playerId = :playerId")
    suspend fun getPlayerRank(playerId: String): LeaderboardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entry: LeaderboardEntity)

    @Query("SELECT * FROM leaderboard ORDER BY score DESC LIMIT 100")
    fun observeLeaderboard(): Flow<List<LeaderboardEntity>>
}
