package com.crystalgame.magical.data.repository

import com.crystalgame.magical.data.local.database.*
import com.crystalgame.magical.domain.model.Player
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerRepository @Inject constructor(
    private val playerDao: PlayerDao,
    private val achievementDao: AchievementDao,
    private val boosterDao: BoosterDao
) {
    suspend fun getCurrentPlayer(): Player? {
        return playerDao.getCurrentPlayer()?.toDomain()
    }

    fun observeCurrentPlayer(): Flow<Player?> {
        return playerDao.observeCurrentPlayer().map { it?.toDomain() }
    }

    suspend fun createNewPlayer(username: String): Player {
        val playerId = UUID.randomUUID().toString()
        val entity = PlayerEntity(
            playerId = playerId,
            username = username,
            coins = 1000,
            gems = 0,
            hearts = 5,
            maxHearts = 5
        )
        playerDao.insertOrUpdatePlayer(entity)

        // Initialize achievements
        val achievements = com.crystalgame.magical.domain.model.Achievement.allAchievements()
        achievementDao.insertAllAchievements(achievements.map { it.toEntity() })

        // Initialize starting boosters
        boosterDao.addBooster(BoosterEntity(playerId = playerId, type = "HAMMER", quantity = 3))
        boosterDao.addBooster(BoosterEntity(playerId = playerId, type = "SHUFFLE", quantity = 2))
        boosterDao.addBooster(BoosterEntity(playerId = playerId, type = "BOMB", quantity = 1))
        boosterDao.addBooster(BoosterEntity(playerId = playerId, type = "EXTRA_MOVES", quantity = 2))

        return entity.toDomain()
    }

    suspend fun addCoins(amount: Int) {
        val player = playerDao.getCurrentPlayer() ?: return
        playerDao.addCoins(player.playerId, amount)
    }

    suspend fun removeCoins(amount: Int): Boolean {
        val player = playerDao.getCurrentPlayer() ?: return false
        return playerDao.removeCoins(player.playerId, amount) > 0
    }

    suspend fun addGems(amount: Int) {
        val player = playerDao.getCurrentPlayer() ?: return
        playerDao.addGems(player.playerId, amount)
    }

    suspend fun removeGems(amount: Int): Boolean {
        val player = playerDao.getCurrentPlayer() ?: return false
        return playerDao.removeGems(player.playerId, amount) > 0
    }

    suspend fun addExperience(amount: Int) {
        val player = playerDao.getCurrentPlayer() ?: return
        playerDao.addExperience(player.playerId, amount)

        // Check for level up
        val updated = playerDao.getPlayerById(player.playerId) ?: return
        val expPerLevel = updated.level * 1000
        if (updated.experience >= expPerLevel) {
            playerDao.levelUp(player.playerId, expPerLevel)
        }
    }

    suspend fun addTotalScore(amount: Int) {
        val player = playerDao.getCurrentPlayer() ?: return
        playerDao.addTotalScore(player.playerId, amount)
    }

    suspend fun updateHearts(hearts: Int) {
        val player = playerDao.getCurrentPlayer() ?: return
        playerDao.updateHearts(player.playerId, hearts)
    }

    suspend fun useHeart(): Boolean {
        val player = playerDao.getCurrentPlayer() ?: return false
        if (player.hearts <= 0) return false
        playerDao.updateHearts(player.playerId, player.hearts - 1)
        return true
    }

    suspend fun restoreHearts() {
        val player = playerDao.getCurrentPlayer() ?: return
        val toRestore = player.toDomain().heartsToRestore()
        if (toRestore > 0) {
            playerDao.updateHearts(player.playerId, (player.hearts + toRestore).coerceAtMost(player.maxHearts))
        }
    }

    // Mapping functions
    private fun PlayerEntity.toDomain() = Player(
        playerId = playerId,
        username = username,
        email = email,
        level = level,
        experience = experience,
        totalScore = totalScore,
        coins = coins,
        gems = gems,
        hearts = hearts,
        maxHearts = maxHearts,
        lastHeartRestoreTime = lastHeartRestoreTime,
        avatar = avatar,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun com.crystalgame.magical.domain.model.Achievement.toEntity() = AchievementEntity(
        achievementId = id,
        title = title,
        description = description,
        icon = icon,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt,
        progress = progress,
        maxProgress = maxProgress
    )
}
