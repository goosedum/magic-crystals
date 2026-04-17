package com.crystalgame.magical.domain.model

/**
 * Types of boosters players can use during gameplay.
 */
enum class BoosterType {
    HAMMER,       // Destroy 1 element — 50 coins
    SHUFFLE,      // Shuffle entire board — 75 coins
    BOMB,         // Generate 3 random bombs — 100 coins
    EXTRA_MOVES   // Add 3 extra moves — 60 coins
}

/**
 * Booster inventory entry.
 */
data class Booster(
    val type: BoosterType,
    val quantity: Int = 0
) {
    companion object {
        fun getCost(type: BoosterType): Int = when (type) {
            BoosterType.HAMMER -> 50
            BoosterType.SHUFFLE -> 75
            BoosterType.BOMB -> 100
            BoosterType.EXTRA_MOVES -> 60
        }

        fun getGemCost(type: BoosterType): Int = when (type) {
            BoosterType.HAMMER -> 10
            BoosterType.SHUFFLE -> 15
            BoosterType.BOMB -> 30
            BoosterType.EXTRA_MOVES -> 15
        }

        fun getIcon(type: BoosterType): String = when (type) {
            BoosterType.HAMMER -> "🔨"
            BoosterType.SHUFFLE -> "🔀"
            BoosterType.BOMB -> "💣"
            BoosterType.EXTRA_MOVES -> "⬆️"
        }

        fun getNameUk(type: BoosterType): String = when (type) {
            BoosterType.HAMMER -> "Молоток"
            BoosterType.SHUFFLE -> "Мішання"
            BoosterType.BOMB -> "Бомба"
            BoosterType.EXTRA_MOVES -> "Додаткові ходи"
        }
    }
}
