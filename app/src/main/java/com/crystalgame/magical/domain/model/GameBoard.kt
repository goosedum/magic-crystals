package com.crystalgame.magical.domain.model

import kotlin.math.abs
import kotlin.random.Random

/**
 * Represents the 2D game board grid of crystals.
 */
class GameBoard(val width: Int, val height: Int) {
    var grid: Array<Array<Crystal?>> = Array(height) { arrayOfNulls(width) }

    /**
     * Initialize the board with random crystals, ensuring no pre-existing matches.
     */
    fun initialize(obstacles: List<ObstacleData> = emptyList()) {
        // Place obstacles first
        for (obs in obstacles) {
            if (obs.type == "STONE") {
                grid[obs.row][obs.col] = Crystal(
                    type = CrystalType.values().random(),
                    isStone = true
                )
            }
        }

        // Fill remaining cells with random crystals
        for (row in 0 until height) {
            for (col in 0 until width) {
                if (grid[row][col] == null) {
                    grid[row][col] = generateNonMatchingCrystal(row, col)
                }
            }
        }

        // Apply obstacle layers
        for (obs in obstacles) {
            if (obs.type != "STONE") {
                val current = grid[obs.row][obs.col] ?: continue
                val obstacleType = when (obs.type) {
                    "ICE" -> ObstacleType.ICE
                    "CHAIN" -> ObstacleType.CHAIN
                    "JELLY" -> ObstacleType.JELLY
                    else -> continue
                }
                grid[obs.row][obs.col] = current.copy(
                    obstacle = ObstacleInfo(obstacleType, obs.layers)
                )
            }
        }
    }

    /**
     * Generate a crystal that doesn't create a 3-match at the given position.
     */
    private fun generateNonMatchingCrystal(row: Int, col: Int): Crystal {
        val types = CrystalType.values().toMutableList()

        // Check horizontal: if two to the left are the same type, exclude that type
        if (col >= 2) {
            val left1 = grid[row][col - 1]?.type
            val left2 = grid[row][col - 2]?.type
            if (left1 != null && left1 == left2) {
                types.remove(left1)
            }
        }

        // Check vertical: if two above are the same type, exclude that type
        if (row >= 2) {
            val up1 = grid[row - 1][col]?.type
            val up2 = grid[row - 2][col]?.type
            if (up1 != null && up1 == up2) {
                types.remove(up1)
            }
        }

        return Crystal(types.random())
    }

    fun getCrystal(pos: Position): Crystal? {
        return if (isValidPosition(pos)) grid[pos.row][pos.col] else null
    }

    fun setCrystal(pos: Position, crystal: Crystal?) {
        if (isValidPosition(pos)) grid[pos.row][pos.col] = crystal
    }

    fun isValidPosition(pos: Position): Boolean {
        return pos.row in 0 until height && pos.col in 0 until width
    }

    fun canSwap(pos1: Position, pos2: Position): Boolean {
        if (!isValidPosition(pos1) || !isValidPosition(pos2)) return false
        if (!pos1.isAdjacent(pos2)) return false

        val c1 = getCrystal(pos1)
        val c2 = getCrystal(pos2)

        if (c1 == null || c2 == null) return false
        if (c1.isStone || c2.isStone) return false
        if (c1.obstacle?.type == ObstacleType.CHAIN || c2.obstacle?.type == ObstacleType.CHAIN) return false

        return true
    }

    fun swap(pos1: Position, pos2: Position) {
        if (isValidPosition(pos1) && isValidPosition(pos2)) {
            val temp = grid[pos1.row][pos1.col]
            grid[pos1.row][pos1.col] = grid[pos2.row][pos2.col]
            grid[pos2.row][pos2.col] = temp
        }
    }

    /**
     * Shuffle all non-obstacle, non-stone crystals randomly.
     */
    fun shuffle() {
        val positions = mutableListOf<Position>()
        val crystals = mutableListOf<Crystal>()

        for (row in 0 until height) {
            for (col in 0 until width) {
                val crystal = grid[row][col]
                if (crystal != null && !crystal.isStone && crystal.obstacle == null) {
                    positions.add(Position(row, col))
                    crystals.add(crystal)
                }
            }
        }

        crystals.shuffle()
        positions.forEachIndexed { index, pos ->
            grid[pos.row][pos.col] = crystals[index]
        }
    }

    /**
     * Create a deep copy of the board state.
     */
    fun deepCopy(): GameBoard {
        val copy = GameBoard(width, height)
        for (row in 0 until height) {
            for (col in 0 until width) {
                copy.grid[row][col] = grid[row][col]?.copy()
            }
        }
        return copy
    }
}

/**
 * Obstacle data from level JSON.
 */
data class ObstacleData(
    val type: String,
    val row: Int,
    val col: Int,
    val layers: Int = 1
)
