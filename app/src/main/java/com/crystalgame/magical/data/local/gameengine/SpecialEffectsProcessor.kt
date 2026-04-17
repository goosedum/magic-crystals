package com.crystalgame.magical.data.local.gameengine

import com.crystalgame.magical.domain.model.*

/**
 * Manages special effects (boosters) activations.
 */
class SpecialEffectsProcessor(private val board: GameBoard) {

    /**
     * Determine what booster type should be created from a match.
     */
    fun determineBoosterType(match: Match): SpecialType? {
        return when {
            match.length >= 6 -> SpecialType.MEGA_BOMB
            match.length == 5 && match.shape == Match.MatchShape.FIVE_PLUS -> SpecialType.RAINBOW
            match.shape == Match.MatchShape.T_SHAPE -> SpecialType.MEGA_BOMB
            match.shape == Match.MatchShape.L_SHAPE -> SpecialType.MEGA_BOMB
            match.length == 4 && match.shape == Match.MatchShape.LINE_HORIZONTAL -> SpecialType.LINE_HORIZONTAL
            match.length == 4 && match.shape == Match.MatchShape.LINE_VERTICAL -> SpecialType.LINE_VERTICAL
            match.shape == Match.MatchShape.SQUARE_2X2 -> SpecialType.BOMB
            else -> null
        }
    }

    /**
     * Process the activation of a special crystal.
     * Returns list of positions destroyed.
     */
    fun processSpecialEffect(pos: Position, specialType: SpecialType): List<Position> {
        val destroyed = mutableListOf<Position>()

        when (specialType) {
            SpecialType.LINE_HORIZONTAL -> {
                for (col in 0 until board.width) {
                    val p = Position(pos.row, col)
                    val crystal = board.getCrystal(p)
                    if (crystal != null && !crystal.isStone) {
                        destroyed.add(p)
                        // Check if this triggers another special
                        if (crystal.specialType != null && p != pos) {
                            destroyed.addAll(processSpecialEffect(p, crystal.specialType!!))
                        }
                    }
                }
            }

            SpecialType.LINE_VERTICAL -> {
                for (row in 0 until board.height) {
                    val p = Position(row, pos.col)
                    val crystal = board.getCrystal(p)
                    if (crystal != null && !crystal.isStone) {
                        destroyed.add(p)
                        if (crystal.specialType != null && p != pos) {
                            destroyed.addAll(processSpecialEffect(p, crystal.specialType!!))
                        }
                    }
                }
            }

            SpecialType.BOMB -> {
                for (r in (pos.row - 1)..(pos.row + 1)) {
                    for (c in (pos.col - 1)..(pos.col + 1)) {
                        val p = Position(r, c)
                        if (board.isValidPosition(p)) {
                            val crystal = board.getCrystal(p)
                            if (crystal != null && !crystal.isStone) {
                                destroyed.add(p)
                                if (crystal.specialType != null && p != pos) {
                                    destroyed.addAll(processSpecialEffect(p, crystal.specialType!!))
                                }
                            }
                        }
                    }
                }
            }

            SpecialType.RAINBOW -> {
                // Pick the type of a nearby crystal (the one swapped with)
                val targetType = findBestTargetType(pos)
                for (row in 0 until board.height) {
                    for (col in 0 until board.width) {
                        val p = Position(row, col)
                        val crystal = board.getCrystal(p)
                        if (crystal != null && crystal.type == targetType && !crystal.isStone) {
                            destroyed.add(p)
                        }
                    }
                }
            }

            SpecialType.MEGA_BOMB -> {
                for (r in (pos.row - 2)..(pos.row + 2)) {
                    for (c in (pos.col - 2)..(pos.col + 2)) {
                        val p = Position(r, c)
                        if (board.isValidPosition(p)) {
                            val crystal = board.getCrystal(p)
                            if (crystal != null && !crystal.isStone) {
                                destroyed.add(p)
                                if (crystal.specialType != null && p != pos) {
                                    destroyed.addAll(processSpecialEffect(p, crystal.specialType!!))
                                }
                            }
                        }
                    }
                }
            }
        }

        return destroyed.distinct()
    }

    /**
     * Process special+special combination effects.
     */
    fun processSpecialCombo(
        pos1: Position, type1: SpecialType,
        pos2: Position, type2: SpecialType
    ): List<Position> {
        val destroyed = mutableListOf<Position>()

        when {
            // Rainbow + Rainbow = destroy ALL
            type1 == SpecialType.RAINBOW && type2 == SpecialType.RAINBOW -> {
                for (row in 0 until board.height) {
                    for (col in 0 until board.width) {
                        val p = Position(row, col)
                        if (board.getCrystal(p) != null) destroyed.add(p)
                    }
                }
            }

            // Line + Line = cross destruction
            isLineType(type1) && isLineType(type2) -> {
                destroyed.addAll(processSpecialEffect(pos1, SpecialType.LINE_HORIZONTAL))
                destroyed.addAll(processSpecialEffect(pos1, SpecialType.LINE_VERTICAL))
            }

            // Bomb + Bomb = 5×5 from each
            type1 == SpecialType.BOMB && type2 == SpecialType.BOMB -> {
                destroyed.addAll(processSpecialEffect(pos1, SpecialType.MEGA_BOMB))
                destroyed.addAll(processSpecialEffect(pos2, SpecialType.MEGA_BOMB))
            }

            // Line + Bomb = 3-wide cross
            (isLineType(type1) && type2 == SpecialType.BOMB) ||
            (type1 == SpecialType.BOMB && isLineType(type2)) -> {
                val center = if (type1 == SpecialType.BOMB) pos1 else pos2
                for (offset in -1..1) {
                    for (col in 0 until board.width) {
                        val p = Position(center.row + offset, col)
                        if (board.isValidPosition(p)) destroyed.add(p)
                    }
                    for (row in 0 until board.height) {
                        val p = Position(row, center.col + offset)
                        if (board.isValidPosition(p)) destroyed.add(p)
                    }
                }
            }

            // Rainbow + any = convert all of that color then activate
            type1 == SpecialType.RAINBOW || type2 == SpecialType.RAINBOW -> {
                val otherPos = if (type1 == SpecialType.RAINBOW) pos2 else pos1
                val targetType = board.getCrystal(otherPos)?.type ?: CrystalType.values().random()
                for (row in 0 until board.height) {
                    for (col in 0 until board.width) {
                        val p = Position(row, col)
                        if (board.getCrystal(p)?.type == targetType) destroyed.add(p)
                    }
                }
            }

            else -> {
                destroyed.addAll(processSpecialEffect(pos1, type1))
                destroyed.addAll(processSpecialEffect(pos2, type2))
            }
        }

        return destroyed.distinct()
    }

    private fun isLineType(type: SpecialType): Boolean {
        return type == SpecialType.LINE_HORIZONTAL || type == SpecialType.LINE_VERTICAL
    }

    private fun findBestTargetType(pos: Position): CrystalType {
        // Look at adjacent cells for a target type
        val directions = listOf(Position.UP, Position.DOWN, Position.LEFT, Position.RIGHT)
        for (dir in directions) {
            val neighbor = pos + dir
            val crystal = board.getCrystal(neighbor)
            if (crystal != null && !crystal.isStone) return crystal.type
        }
        // Fallback: find the most common type on the board
        return CrystalType.values().maxByOrNull { type ->
            var count = 0
            for (row in 0 until board.height) {
                for (col in 0 until board.width) {
                    if (board.getCrystal(Position(row, col))?.type == type) count++
                }
            }
            count
        } ?: CrystalType.PURPLE
    }

    /**
     * Damage obstacles adjacent to destroyed positions.
     * Returns positions where obstacles were fully removed.
     */
    fun damageAdjacentObstacles(destroyedPositions: List<Position>): List<Position> {
        val damagedPositions = mutableListOf<Position>()
        val directions = listOf(Position.UP, Position.DOWN, Position.LEFT, Position.RIGHT)

        for (pos in destroyedPositions) {
            for (dir in directions) {
                val neighbor = pos + dir
                val crystal = board.getCrystal(neighbor) ?: continue
                val obstacle = crystal.obstacle ?: continue

                val damaged = obstacle.damaged()
                board.setCrystal(neighbor, crystal.copy(obstacle = damaged))

                if (damaged == null) {
                    damagedPositions.add(neighbor)
                }
            }
        }

        return damagedPositions
    }
}
