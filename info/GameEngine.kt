/**
 * MAGICAL CRYSTALS - Game Engine Core
 * Match-3 Puzzle Game для Android
 */

import kotlin.math.abs
import kotlin.random.Random

// ==================== ENUMS ====================

enum class CrystalType {
    PURPLE, BLUE, GREEN, YELLOW, RED, WHITE
}

enum class SpecialType {
    LINE_HORIZONTAL,
    LINE_VERTICAL,
    BOMB,
    RAINBOW,
    MEGA_BOMB
}

enum class ObstacleType {
    ICE,        // Льід (3 шари)
    CHAIN,      // Ланцюг (2 шари)
    STONE,      // Камінь (невразливий)
    JELLY       // Желатина (2 шари)
}

sealed class GameState {
    object Playing : GameState()
    object WaitingForInput : GameState()
    object AnimatingMatches : GameState()
    object CheckingMatches : GameState()
    object GameOver : GameState()
    object GameWon : GameState()
}

// ==================== DATA CLASSES ====================

data class Crystal(
    val type: CrystalType,
    var specialType: SpecialType? = null,
    var obstacle: Pair<ObstacleType, Int>? = null,  // (тип, шари)
    var isStone: Boolean = false
) {
    fun copy() = Crystal(type, specialType, obstacle, isStone)
}

data class Position(val row: Int, val col: Int) {
    operator fun plus(other: Position) = Position(row + other.row, col + other.col)
    fun isValid(board: GameBoard) = row in 0 until board.height && col in 0 until board.width
}

data class Match(
    val cells: List<Position>,
    val type: CrystalType,
    val length: Int,
    val shape: MatchShape // LINE_HORIZONTAL, LINE_VERTICAL, SQUARE, etc.
) {
    enum class MatchShape {
        LINE_HORIZONTAL, LINE_VERTICAL, SQUARE_2X2, T_SHAPE, L_SHAPE, FIVE_PLUS
    }
}

// ==================== GAME BOARD ====================

class GameBoard(val width: Int, val height: Int) {
    var grid: Array<Array<Crystal?>> = Array(height) { Array(width) { null } }
    
    fun initialize() {
        for (row in 0 until height) {
            for (col in 0 until width) {
                grid[row][col] = Crystal(CrystalType.values().random())
            }
        }
        
        // Усуніть існуючі матчи на стартові
        while (MatchFinder(this).findAllMatches().isNotEmpty()) {
            shuffle()
        }
    }
    
    fun getCrystal(pos: Position): Crystal? {
        return if (pos.isValid(this)) grid[pos.row][pos.col] else null
    }
    
    fun setCrystal(pos: Position, crystal: Crystal?) {
        if (pos.isValid(this)) grid[pos.row][pos.col] = crystal
    }
    
    fun canSwap(pos1: Position, pos2: Position): Boolean {
        if (!pos1.isValid(this) || !pos2.isValid(this)) return false
        if (abs(pos1.row - pos2.row) + abs(pos1.col - pos2.col) != 1) return false
        
        val c1 = getCrystal(pos1)
        val c2 = getCrystal(pos2)
        
        return c1 != null && c2 != null && !c1.isStone && !c2.isStone
    }
    
    fun swap(pos1: Position, pos2: Position) {
        if (canSwap(pos1, pos2)) {
            val temp = grid[pos1.row][pos1.col]
            grid[pos1.row][pos1.col] = grid[pos2.row][pos2.col]
            grid[pos2.row][pos2.col] = temp
        }
    }
    
    fun shuffle() {
        for (i in 0 until width * height) {
            val r1 = Random.nextInt(height)
            val c1 = Random.nextInt(width)
            val r2 = Random.nextInt(height)
            val c2 = Random.nextInt(width)
            
            val temp = grid[r1][c1]
            grid[r1][c1] = grid[r2][c2]
            grid[r2][c2] = temp
        }
    }
}

// ==================== MATCH FINDER ====================

class MatchFinder(private val board: GameBoard) {
    
    fun findAllMatches(): List<Match> {
        val matches = mutableListOf<Match>()
        val visited = Array(board.height) { BooleanArray(board.width) }
        
        // Горизонтальні матчі
        for (row in 0 until board.height) {
            var col = 0
            while (col < board.width) {
                val matchLength = countConsecutive(row, col, 0, 1)
                if (matchLength >= 3) {
                    val cells = (col until col + matchLength).map { Position(row, it) }
                    cells.forEach { visited[it.row][it.col] = true }
                    
                    val shape = when {
                        matchLength == 3 -> Match.MatchShape.LINE_HORIZONTAL
                        matchLength == 4 -> Match.MatchShape.LINE_HORIZONTAL
                        else -> Match.MatchShape.FIVE_PLUS
                    }
                    
                    matches.add(Match(
                        cells = cells,
                        type = board.getCrystal(Position(row, col))!!.type,
                        length = matchLength,
                        shape = shape
                    ))
                    col += matchLength
                } else {
                    col++
                }
            }
        }
        
        // Вертикальні матчі
        for (col in 0 until board.width) {
            var row = 0
            while (row < board.height) {
                val matchLength = countConsecutive(row, col, 1, 0)
                if (matchLength >= 3 && !visited[row][col]) {
                    val cells = (row until row + matchLength).map { Position(it, col) }
                    cells.forEach { visited[it.row][it.col] = true }
                    
                    val shape = when {
                        matchLength == 3 -> Match.MatchShape.LINE_VERTICAL
                        matchLength == 4 -> Match.MatchShape.LINE_VERTICAL
                        else -> Match.MatchShape.FIVE_PLUS
                    }
                    
                    matches.add(Match(
                        cells = cells,
                        type = board.getCrystal(Position(row, col))!!.type,
                        length = matchLength,
                        shape = shape
                    ))
                    row += matchLength
                } else {
                    row++
                }
            }
        }
        
        return matches
    }
    
    private fun countConsecutive(row: Int, col: Int, dRow: Int, dCol: Int): Int {
        val crystal = board.getCrystal(Position(row, col)) ?: return 0
        var count = 1
        var r = row + dRow
        var c = col + dCol
        
        while (Position(r, c).isValid(board)) {
            val next = board.getCrystal(Position(r, c))
            if (next?.type == crystal.type && next.specialType == null && next.obstacle == null) {
                count++
                r += dRow
                c += dCol
            } else {
                break
            }
        }
        
        return count
    }
}

// ==================== PHYSICS ENGINE ====================

class PhysicsEngine(private val board: GameBoard) {
    
    fun applyGravity(): Boolean {
        var hasMoved = false
        
        for (col in 0 until board.width) {
            var writePos = board.height - 1
            
            // Переміщуємо існуючі елементи вниз
            for (row in board.height - 1 downTo 0) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null) {
                    if (row != writePos) {
                        board.setCrystal(Position(writePos, col), crystal)
                        board.setCrystal(Position(row, col), null)
                        hasMoved = true
                    }
                    writePos--
                }
            }
            
            // Генеруємо нові елементи зверху
            for (row in 0 until writePos + 1) {
                board.setCrystal(Position(row, col), Crystal(CrystalType.values().random()))
            }
        }
        
        return hasMoved
    }
}

// ==================== SPECIAL EFFECTS SYSTEM ====================

class SpecialEffectsProcessor(private val board: GameBoard) {
    
    fun determineBoosterType(match: Match): SpecialType? {
        return when {
            match.length == 4 && match.shape == Match.MatchShape.LINE_HORIZONTAL -> SpecialType.LINE_HORIZONTAL
            match.length == 4 && match.shape == Match.MatchShape.LINE_VERTICAL -> SpecialType.LINE_VERTICAL
            match.length == 4 && isSquare(match) -> SpecialType.BOMB
            match.length >= 5 && match.shape == Match.MatchShape.FIVE_PLUS -> SpecialType.RAINBOW
            match.length >= 6 -> SpecialType.MEGA_BOMB
            else -> null
        }
    }
    
    private fun isSquare(match: Match): Boolean {
        if (match.cells.size != 4) return false
        val rows = match.cells.map { it.row }.distinct()
        val cols = match.cells.map { it.col }.distinct()
        return rows.size == 2 && cols.size == 2
    }
    
    fun processSpecialEffect(pos: Position, boosterType: SpecialType) {
        when (boosterType) {
            SpecialType.LINE_HORIZONTAL -> {
                for (col in 0 until board.width) {
                    board.setCrystal(Position(pos.row, col), null)
                }
            }
            SpecialType.LINE_VERTICAL -> {
                for (row in 0 until board.height) {
                    board.setCrystal(Position(row, pos.col), null)
                }
            }
            SpecialType.BOMB -> {
                for (r in (pos.row - 1)..(pos.row + 1)) {
                    for (c in (pos.col - 1)..(pos.col + 1)) {
                        if (Position(r, c).isValid(board)) {
                            board.setCrystal(Position(r, c), null)
                        }
                    }
                }
            }
            SpecialType.RAINBOW -> {
                val crystalType = board.getCrystal(pos)?.type ?: return
                for (row in 0 until board.height) {
                    for (col in 0 until board.width) {
                        if (board.getCrystal(Position(row, col))?.type == crystalType) {
                            board.setCrystal(Position(row, col), null)
                        }
                    }
                }
            }
            SpecialType.MEGA_BOMB -> {
                for (r in (pos.row - 2)..(pos.row + 2)) {
                    for (c in (pos.col - 2)..(pos.col + 2)) {
                        if (Position(r, c).isValid(board)) {
                            board.setCrystal(Position(r, c), null)
                        }
                    }
                }
            }
        }
    }
}

// ==================== GAME ENGINE ====================

interface GameListener {
    fun onScoreChanged(score: Int)
    fun onMovesLeft(moves: Int)
    fun onMatchFound(cellsCount: Int)
    fun onGameWon()
    fun onGameOver()
}

class GameEngine(val width: Int = 8, val height: Int = 8) {
    
    private val board = GameBoard(width, height)
    private val matchFinder = MatchFinder(board)
    private val physics = PhysicsEngine(board)
    private val effects = SpecialEffectsProcessor(board)
    
    private val listeners = mutableListOf<GameListener>()
    
    var state: GameState = GameState.Playing
    var score: Int = 0
        private set
    var movesLeft: Int = 25
        private set
    
    fun initialize() {
        board.initialize()
        notifyMovesLeft()
    }
    
    fun addListener(listener: GameListener) {
        listeners.add(listener)
    }
    
    fun removeListener(listener: GameListener) {
        listeners.remove(listener)
    }
    
    fun trySwap(pos1: Position, pos2: Position): Boolean {
        if (state != GameState.Playing) return false
        if (!board.canSwap(pos1, pos2)) return false
        
        // Робимо обмін
        board.swap(pos1, pos2)
        
        // Шукаємо матчі
        val matches = matchFinder.findAllMatches()
        
        if (matches.isEmpty()) {
            // Немає матчів - повертаємо обмін
            board.swap(pos1, pos2)
            return false
        }
        
        // Обробляємо матчі
        processMatches(matches)
        movesLeft--
        notifyMovesLeft()
        
        return true
    }
    
    private fun processMatches(matches: List<Match>) {
        var totalScore = 0
        var totalMatches = 0
        
        // Видаляємо матчовані елементи
        matches.forEach { match ->
            val boosterType = effects.determineBoosterType(match)
            if (boosterType != null) {
                board.setCrystal(match.cells[0], Crystal(match.cells[0].let { 
                    board.getCrystal(it)!!.type 
                }, specialType = boosterType))
            } else {
                match.cells.forEach { board.setCrystal(it, null) }
            }
            
            totalScore += 100 * match.length
            totalMatches += match.length
        }
        
        score += totalScore
        notifyScoreChanged()
        listeners.forEach { it.onMatchFound(totalMatches) }
        
        // Застосовуємо гравітацію та рекурсивно обробляємо касакди
        physics.applyGravity()
        
        val cascadeMatches = matchFinder.findAllMatches()
        if (cascadeMatches.isNotEmpty()) {
            processMatches(cascadeMatches)
        }
        
        // Перевіряємо умови перемоги
        if (movesLeft <= 0) {
            state = GameState.GameOver
            listeners.forEach { it.onGameOver() }
        }
    }
    
    private fun notifyScoreChanged() {
        listeners.forEach { it.onScoreChanged(score) }
    }
    
    private fun notifyMovesLeft() {
        listeners.forEach { it.onMovesLeft(movesLeft) }
    }
}

// ==================== MAIN EXAMPLE ====================

fun main() {
    val engine = GameEngine(8, 8)
    engine.initialize()
    
    // Приклад: спроба обміну
    println("Starting game with ${engine.width}x${engine.height} board")
    println("Initial score: ${engine.score}")
    println("Moves left: ${engine.movesLeft}")
    
    // Додаємо listener для тестування
    engine.addListener(object : GameListener {
        override fun onScoreChanged(score: Int) {
            println("Score updated: $score")
        }
        
        override fun onMovesLeft(moves: Int) {
            println("Moves left: $moves")
        }
        
        override fun onMatchFound(cellsCount: Int) {
            println("Match found! Cells matched: $cellsCount")
        }
        
        override fun onGameWon() {
            println("Game won!")
        }
        
        override fun onGameOver() {
            println("Game over!")
        }
    })
}
