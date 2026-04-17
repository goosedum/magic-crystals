package com.crystalgame.magical.domain.model

/**
 * Types of crystals on the game board.
 * Each type has a unique color and visual identity.
 */
enum class CrystalType {
    PURPLE,  // Аметист (#A055FF)
    BLUE,    // Сапфір (#00A8FF)
    GREEN,   // Смарагд (#2ED573)
    YELLOW,  // Топаз (#FFD700)
    RED,     // Рубін (#FF3838)
    WHITE    // Білий (#FFFFFF)
}

/**
 * Special booster types created from advanced matches.
 */
enum class SpecialType {
    LINE_HORIZONTAL,  // 4 in a row horizontally → destroys entire row
    LINE_VERTICAL,    // 4 in a row vertically → destroys entire column
    BOMB,             // 2×2 square match → destroys 3×3 area
    RAINBOW,          // 5 in a straight line → destroys all of one color
    MEGA_BOMB         // 5+ T/L shape → destroys 5×5 area
}

/**
 * Obstacle types that block or restrict gameplay.
 */
enum class ObstacleType {
    ICE,    // Льід — blocks falling, 1-3 layers, broken by adjacent matches
    CHAIN,  // Ланцюг — prevents movement, 1-2 layers, broken by adjacent matches
    STONE,  // Камінь — permanent blocker, only destroyed by bombs
    JELLY   // Желатина — transparent layer, 1-2 layers, broken by matches
}

/**
 * Represents a single crystal on the game board.
 */
data class Crystal(
    val type: CrystalType,
    val specialType: SpecialType? = null,
    val obstacle: ObstacleInfo? = null,
    val isStone: Boolean = false
)

/**
 * Information about an obstacle on a cell.
 */
data class ObstacleInfo(
    val type: ObstacleType,
    val layers: Int // remaining layers (e.g., 1-3 for ice)
) {
    fun damaged(): ObstacleInfo? {
        val newLayers = layers - 1
        return if (newLayers > 0) copy(layers = newLayers) else null
    }
}

/**
 * A position on the game board (row, col).
 */
data class Position(val row: Int, val col: Int) {
    operator fun plus(other: Position) = Position(row + other.row, col + other.col)

    fun isAdjacent(other: Position): Boolean {
        return kotlin.math.abs(row - other.row) + kotlin.math.abs(col - other.col) == 1
    }

    companion object {
        val UP = Position(-1, 0)
        val DOWN = Position(1, 0)
        val LEFT = Position(0, -1)
        val RIGHT = Position(0, 1)
    }
}

/**
 * Represents a match of 3+ crystals.
 */
data class Match(
    val cells: List<Position>,
    val type: CrystalType,
    val length: Int,
    val shape: MatchShape
) {
    enum class MatchShape {
        LINE_HORIZONTAL,
        LINE_VERTICAL,
        SQUARE_2X2,
        T_SHAPE,
        L_SHAPE,
        FIVE_PLUS
    }
}
