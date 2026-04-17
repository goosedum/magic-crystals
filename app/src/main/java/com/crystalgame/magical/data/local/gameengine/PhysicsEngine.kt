package com.crystalgame.magical.data.local.gameengine

import com.crystalgame.magical.domain.model.*

/**
 * Handles gravity (falling crystals) and generating new crystals at the top.
 */
class PhysicsEngine(private val board: GameBoard) {

    /**
     * Apply gravity: drop existing crystals down, fill empty spaces from top.
     * Returns list of (from, to) positions for animation.
     */
    fun applyGravity(): List<Pair<Position, Position>> {
        val movements = mutableListOf<Pair<Position, Position>>()

        for (col in 0 until board.width) {
            var writePos = board.height - 1

            // Move existing crystals down, skipping stones
            for (row in board.height - 1 downTo 0) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null) {
                    if (crystal.isStone) {
                        // Stones don't move, but reset writePos above them
                        if (row != writePos) {
                            // Skip, stones are immovable
                        }
                        // Actually, stones stay in place. We need to handle gaps around them.
                        continue
                    }

                    if (row != writePos) {
                        // Check if writePos is occupied by a stone
                        while (writePos > row) {
                            val atWrite = board.getCrystal(Position(writePos, col))
                            if (atWrite != null && atWrite.isStone) {
                                writePos--
                            } else {
                                break
                            }
                        }

                        if (row != writePos && writePos >= 0) {
                            movements.add(Position(row, col) to Position(writePos, col))
                            board.setCrystal(Position(writePos, col), crystal)
                            board.setCrystal(Position(row, col), null)
                        }
                    }
                    writePos--
                }
            }

            // Fill empty spaces from top with new random crystals
            for (row in writePos downTo 0) {
                val existing = board.getCrystal(Position(row, col))
                if (existing == null) {
                    val newCrystal = Crystal(CrystalType.values().random())
                    board.setCrystal(Position(row, col), newCrystal)
                    movements.add(Position(-1, col) to Position(row, col)) // -1 means "from above"
                } else if (existing.isStone) {
                    // Skip stone positions
                    continue
                }
            }
        }

        return movements
    }

    /**
     * Simplified gravity that just fills gaps without tracking movements.
     */
    fun applyGravitySimple(): Boolean {
        var hasMoved = false

        for (col in 0 until board.width) {
            var writePos = board.height - 1

            for (row in board.height - 1 downTo 0) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null && !crystal.isStone) {
                    if (row != writePos) {
                        board.setCrystal(Position(writePos, col), crystal)
                        board.setCrystal(Position(row, col), null)
                        hasMoved = true
                    }
                    writePos--
                }
            }

            // Generate new crystals for empty spaces
            for (row in writePos downTo 0) {
                if (board.getCrystal(Position(row, col)) == null) {
                    board.setCrystal(
                        Position(row, col),
                        Crystal(CrystalType.values().random())
                    )
                    hasMoved = true
                }
            }
        }

        return hasMoved
    }
}
