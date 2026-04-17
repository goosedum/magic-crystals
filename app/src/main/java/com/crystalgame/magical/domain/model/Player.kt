package com.crystalgame.magical.domain.model

/**
 * Player profile data.
 */
data class Player(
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
) {
    /**
     * Calculate experience needed for next level.
     */
    fun experienceForNextLevel(): Int = level * 1000

    /**
     * Calculate experience progress as percentage (0.0 - 1.0).
     */
    fun experienceProgress(): Float {
        val needed = experienceForNextLevel()
        return if (needed > 0) (experience.toFloat() / needed).coerceIn(0f, 1f) else 0f
    }

    /**
     * Check if hearts need restoring based on time elapsed.
     */
    fun heartsToRestore(): Int {
        if (hearts >= maxHearts) return 0
        val elapsed = System.currentTimeMillis() - lastHeartRestoreTime
        val restoreIntervalMs = 15 * 60 * 1000L // 15 minutes per heart
        val restored = (elapsed / restoreIntervalMs).toInt()
        return restored.coerceAtMost(maxHearts - hearts)
    }
}
