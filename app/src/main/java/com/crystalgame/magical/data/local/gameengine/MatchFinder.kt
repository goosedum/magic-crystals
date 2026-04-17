package com.crystalgame.magical.data.local.gameengine

import com.crystalgame.magical.domain.model.*

/**
 * Finds all match-3+ combinations on the board.
 */
class MatchFinder(private val board: GameBoard) {

    /**
     * Find all horizontal and vertical matches of 3+ on the board.
     */
    fun findAllMatches(): List<Match> {
        val matches = mutableListOf<Match>()
        val horizontalMatches = findHorizontalMatches()
        val verticalMatches = findVerticalMatches()

        // Merge overlapping matches into complex shapes
        val merged = mergeMatches(horizontalMatches, verticalMatches)
        matches.addAll(merged)

        return matches
    }

    private fun findHorizontalMatches(): List<Match> {
        val matches = mutableListOf<Match>()

        for (row in 0 until board.height) {
            var col = 0
            while (col < board.width) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null && !crystal.isStone && crystal.specialType == null) {
                    val matchLength = countConsecutive(row, col, 0, 1)
                    if (matchLength >= 3) {
                        val cells = (col until col + matchLength).map { Position(row, it) }
                        val shape = when {
                            matchLength >= 5 -> Match.MatchShape.FIVE_PLUS
                            matchLength == 4 -> Match.MatchShape.LINE_HORIZONTAL
                            else -> Match.MatchShape.LINE_HORIZONTAL
                        }
                        matches.add(Match(cells, crystal.type, matchLength, shape))
                        col += matchLength
                    } else {
                        col++
                    }
                } else {
                    col++
                }
            }
        }

        return matches
    }

    private fun findVerticalMatches(): List<Match> {
        val matches = mutableListOf<Match>()

        for (col in 0 until board.width) {
            var row = 0
            while (row < board.height) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null && !crystal.isStone && crystal.specialType == null) {
                    val matchLength = countConsecutive(row, col, 1, 0)
                    if (matchLength >= 3) {
                        val cells = (row until row + matchLength).map { Position(it, col) }
                        val shape = when {
                            matchLength >= 5 -> Match.MatchShape.FIVE_PLUS
                            matchLength == 4 -> Match.MatchShape.LINE_VERTICAL
                            else -> Match.MatchShape.LINE_VERTICAL
                        }
                        matches.add(Match(cells, crystal.type, matchLength, shape))
                        row += matchLength
                    } else {
                        row++
                    }
                } else {
                    row++
                }
            }
        }

        return matches
    }

    /**
     * Merge horizontal and vertical matches that share cells into complex shapes (T, L, etc.)
     */
    private fun mergeMatches(
        horizontal: List<Match>,
        vertical: List<Match>
    ): List<Match> {
        val result = mutableListOf<Match>()
        val usedH = BooleanArray(horizontal.size)
        val usedV = BooleanArray(vertical.size)

        // Check for intersections between horizontal and vertical matches
        for (hi in horizontal.indices) {
            for (vi in vertical.indices) {
                val h = horizontal[hi]
                val v = vertical[vi]

                if (h.type == v.type) {
                    val intersection = h.cells.intersect(v.cells.toSet())
                    if (intersection.isNotEmpty()) {
                        // Merge into a combined match
                        val allCells = (h.cells + v.cells).distinct()
                        val totalLength = allCells.size
                        val shape = when {
                            totalLength >= 5 -> {
                                // Determine if it's T or L shape
                                if (h.length >= 3 && v.length >= 3) {
                                    if (isIntersectionAtEnd(h, v)) Match.MatchShape.L_SHAPE
                                    else Match.MatchShape.T_SHAPE
                                } else Match.MatchShape.FIVE_PLUS
                            }
                            else -> Match.MatchShape.T_SHAPE
                        }
                        result.add(Match(allCells, h.type, totalLength, shape))
                        usedH[hi] = true
                        usedV[vi] = true
                    }
                }
            }
        }

        // Check for 2x2 square matches
        val squareMatches = findSquareMatches()
        result.addAll(squareMatches)

        // Add unmerged horizontal matches
        horizontal.forEachIndexed { index, match ->
            if (!usedH[index]) result.add(match)
        }

        // Add unmerged vertical matches
        vertical.forEachIndexed { index, match ->
            if (!usedV[index]) result.add(match)
        }

        return result
    }

    /**
     * Check if intersection is at the end of a match (L-shape) vs middle (T-shape).
     */
    private fun isIntersectionAtEnd(h: Match, v: Match): Boolean {
        val intersection = h.cells.intersect(v.cells.toSet())
        if (intersection.isEmpty()) return false
        val point = intersection.first()

        val isEndOfH = point == h.cells.first() || point == h.cells.last()
        val isEndOfV = point == v.cells.first() || point == v.cells.last()

        return isEndOfH && isEndOfV
    }

    /**
     * Find 2x2 square matches of the same color.
     */
    private fun findSquareMatches(): List<Match> {
        val matches = mutableListOf<Match>()

        for (row in 0 until board.height - 1) {
            for (col in 0 until board.width - 1) {
                val tl = board.getCrystal(Position(row, col))
                val tr = board.getCrystal(Position(row, col + 1))
                val bl = board.getCrystal(Position(row + 1, col))
                val br = board.getCrystal(Position(row + 1, col + 1))

                if (tl != null && tr != null && bl != null && br != null &&
                    !tl.isStone && !tr.isStone && !bl.isStone && !br.isStone &&
                    tl.type == tr.type && tl.type == bl.type && tl.type == br.type &&
                    tl.specialType == null && tr.specialType == null &&
                    bl.specialType == null && br.specialType == null
                ) {
                    val cells = listOf(
                        Position(row, col), Position(row, col + 1),
                        Position(row + 1, col), Position(row + 1, col + 1)
                    )
                    matches.add(Match(cells, tl.type, 4, Match.MatchShape.SQUARE_2X2))
                }
            }
        }

        return matches
    }

    /**
     * Count consecutive crystals of the same type in a direction.
     */
    private fun countConsecutive(startRow: Int, startCol: Int, dRow: Int, dCol: Int): Int {
        val crystal = board.getCrystal(Position(startRow, startCol)) ?: return 0
        if (crystal.isStone) return 0

        var count = 1
        var r = startRow + dRow
        var c = startCol + dCol

        while (Position(r, c).let { board.isValidPosition(it) }) {
            val next = board.getCrystal(Position(r, c))
            if (next != null && next.type == crystal.type && !next.isStone && next.specialType == null) {
                count++
                r += dRow
                c += dCol
            } else {
                break
            }
        }

        return count
    }

    /**
     * Check if any valid moves exist on the board.
     */
    fun hasValidMoves(): Boolean {
        for (row in 0 until board.height) {
            for (col in 0 until board.width) {
                val pos = Position(row, col)
                // Try swap right
                val rightPos = Position(row, col + 1)
                if (board.canSwap(pos, rightPos)) {
                    board.swap(pos, rightPos)
                    val hasMatch = findAllMatches().isNotEmpty()
                    board.swap(pos, rightPos) // undo
                    if (hasMatch) return true
                }
                // Try swap down
                val downPos = Position(row + 1, col)
                if (board.canSwap(pos, downPos)) {
                    board.swap(pos, downPos)
                    val hasMatch = findAllMatches().isNotEmpty()
                    board.swap(pos, downPos) // undo
                    if (hasMatch) return true
                }
            }
        }
        return false
    }
}
