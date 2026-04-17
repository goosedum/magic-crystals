package com.crystalgame.magical.data.repository

import com.crystalgame.magical.data.local.database.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeaderboardRepository @Inject constructor(
    private val leaderboardDao: LeaderboardDao
) {
    suspend fun getTopPlayers(): List<LeaderboardEntity> {
        return leaderboardDao.getTopPlayers()
    }

    suspend fun getPlayerRank(playerId: String): LeaderboardEntity? {
        return leaderboardDao.getPlayerRank(playerId)
    }

    suspend fun updatePlayerScore(playerId: String, username: String, score: Int, level: Int) {
        val existing = leaderboardDao.getPlayerRank(playerId)
        val entry = LeaderboardEntity(
            playerId = playerId,
            username = username,
            score = if (existing != null) maxOf(existing.score, score) else score,
            level = level,
            lastUpdateTime = System.currentTimeMillis()
        )
        leaderboardDao.insertOrUpdate(entry)
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntity>> {
        return leaderboardDao.observeLeaderboard()
    }
}
