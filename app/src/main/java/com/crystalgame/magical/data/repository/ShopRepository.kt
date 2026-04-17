package com.crystalgame.magical.data.repository

import com.crystalgame.magical.data.local.database.*
import com.crystalgame.magical.domain.model.BoosterType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShopRepository @Inject constructor(
    private val playerDao: PlayerDao,
    private val boosterDao: BoosterDao
) {
    suspend fun getBoosterCount(playerId: String, type: BoosterType): Int {
        return boosterDao.getBoosterCount(playerId, type.name)
    }

    suspend fun getAllBoosters(playerId: String): Map<BoosterType, Int> {
        val boosters = boosterDao.getAllBoosters(playerId)
        val result = mutableMapOf<BoosterType, Int>()
        for (type in BoosterType.values()) {
            result[type] = boosters.filter { it.type == type.name }.sumOf { it.quantity }
        }
        return result
    }

    suspend fun buyBoosterWithCoins(playerId: String, type: BoosterType): Boolean {
        val cost = com.crystalgame.magical.domain.model.Booster.getCost(type)
        val removed = playerDao.removeCoins(playerId, cost)
        if (removed > 0) {
            val existing = boosterDao.getAllBoosters(playerId).find { it.type == type.name }
            if (existing != null) {
                boosterDao.addBooster(existing.copy(quantity = existing.quantity + 1))
            } else {
                boosterDao.addBooster(BoosterEntity(playerId = playerId, type = type.name, quantity = 1))
            }
            return true
        }
        return false
    }

    suspend fun buyBoosterWithGems(playerId: String, type: BoosterType): Boolean {
        val cost = com.crystalgame.magical.domain.model.Booster.getGemCost(type)
        val removed = playerDao.removeGems(playerId, cost)
        if (removed > 0) {
            val existing = boosterDao.getAllBoosters(playerId).find { it.type == type.name }
            if (existing != null) {
                boosterDao.addBooster(existing.copy(quantity = existing.quantity + 1))
            } else {
                boosterDao.addBooster(BoosterEntity(playerId = playerId, type = type.name, quantity = 1))
            }
            return true
        }
        return false
    }

    suspend fun useBooster(playerId: String, type: BoosterType): Boolean {
        return boosterDao.useBooster(playerId, type.name) > 0
    }

    fun observeBoosters(playerId: String): Flow<List<BoosterEntity>> {
        return boosterDao.observeBoosters(playerId)
    }

    suspend fun buyHearts(playerId: String, count: Int = 5, gemCost: Int = 50): Boolean {
        val removed = playerDao.removeGems(playerId, gemCost)
        if (removed > 0) {
            val player = playerDao.getPlayerById(playerId) ?: return false
            playerDao.updateHearts(playerId, (player.hearts + count).coerceAtMost(player.maxHearts))
            return true
        }
        return false
    }
}
