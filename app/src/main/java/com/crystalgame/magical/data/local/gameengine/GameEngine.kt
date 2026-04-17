package com.crystalgame.magical.data.local.gameengine

import com.crystalgame.magical.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Game states for the state machine.
 */
enum class EngineState {
    IDLE,
    WAITING_FOR_INPUT,
    ANIMATING_SWAP,
    PROCESSING_MATCHES,
    ANIMATING_MATCHES,
    APPLYING_GRAVITY,
    CHECKING_CASCADES,
    GAME_WON,
    GAME_LOST,
    PAUSED
}

/**
 * Event data emitted by the engine for the UI to react to.
 */
sealed class GameEvent {
    data class MatchesFound(val matches: List<Match>, val cascadeLevel: Int) : GameEvent()
    data class CrystalsDestroyed(val positions: List<Position>, val score: Int) : GameEvent()
    data class SpecialCreated(val position: Position, val type: SpecialType) : GameEvent()
    data class SpecialActivated(val position: Position, val type: SpecialType, val destroyed: List<Position>) : GameEvent()
    data class ObstacleDamaged(val position: Position, val remainingLayers: Int) : GameEvent()
    data class GravityApplied(val movements: List<Pair<Position, Position>>) : GameEvent()
    data class ScoreUpdated(val score: Int, val delta: Int) : GameEvent()
    data class MovesUpdated(val movesLeft: Int) : GameEvent()
    data class ProgressUpdated(val current: Int, val target: Int) : GameEvent()
    object BoardShuffled : GameEvent()
    data class GameWon(val stars: Int, val score: Int) : GameEvent()
    object GameLost : GameEvent()
    object NoValidMoves : GameEvent()
}

/**
 * Core game engine managing the Match-3 logic.
 */
class GameEngine {

    lateinit var board: GameBoard
        private set
    private lateinit var matchFinder: MatchFinder
    private lateinit var physics: PhysicsEngine
    private lateinit var effects: SpecialEffectsProcessor

    private val _state = MutableStateFlow(EngineState.IDLE)
    val state: StateFlow<EngineState> = _state.asStateFlow()

    private val _events = MutableStateFlow<GameEvent?>(null)
    val events: StateFlow<GameEvent?> = _events.asStateFlow()

    var score: Int = 0
        private set
    var movesLeft: Int = 25
        private set
    var cascadeMultiplier: Float = 1.0f
        private set

    private var currentLevel: Level? = null
    private var goalProgress: Int = 0
    private var goalTarget: Int = 0
    private var selectedPosition: Position? = null

    // Goal tracking
    private val collectedCrystals = mutableMapOf<CrystalType, Int>()
    private var obstaclesCleared: Int = 0

    /**
     * Initialize the game with a level configuration.
     */
    fun initialize(level: Level) {
        currentLevel = level
        board = GameBoard(level.boardWidth, level.boardHeight)

        val obstacleData = level.obstacles.map {
            ObstacleData(it.type, it.row, it.col, it.layers)
        }
        board.initialize(obstacleData)

        matchFinder = MatchFinder(board)
        physics = PhysicsEngine(board)
        effects = SpecialEffectsProcessor(board)

        score = 0
        movesLeft = level.maxMoves
        cascadeMultiplier = 1.0f
        goalProgress = 0
        goalTarget = level.goalValue
        selectedPosition = null
        collectedCrystals.clear()
        obstaclesCleared = 0

        _state.value = EngineState.WAITING_FOR_INPUT
        emitEvent(GameEvent.ScoreUpdated(0, 0))
        emitEvent(GameEvent.MovesUpdated(movesLeft))
        emitEvent(GameEvent.ProgressUpdated(0, goalTarget))
    }

    /**
     * Handle crystal selection/tap.
     * Returns true if a swap was initiated.
     */
    fun onCrystalTapped(row: Int, col: Int): Boolean {
        if (_state.value != EngineState.WAITING_FOR_INPUT) return false

        val pos = Position(row, col)
        val crystal = board.getCrystal(pos) ?: return false

        if (selectedPosition == null) {
            // First selection
            if (!crystal.isStone) {
                selectedPosition = pos
            }
            return false
        }

        val selected = selectedPosition!!

        if (selected == pos) {
            // Deselect
            selectedPosition = null
            return false
        }

        if (!pos.isAdjacent(selected)) {
            // New selection (not adjacent)
            selectedPosition = pos
            return false
        }

        // Try to swap
        return trySwap(selected, pos)
    }

    /**
     * Try to swap two adjacent crystals.
     */
    fun trySwap(pos1: Position, pos2: Position): Boolean {
        if (_state.value != EngineState.WAITING_FOR_INPUT) return false
        if (!board.canSwap(pos1, pos2)) return false

        selectedPosition = null
        _state.value = EngineState.ANIMATING_SWAP

        // Check for special+special combo
        val c1 = board.getCrystal(pos1)
        val c2 = board.getCrystal(pos2)
        if (c1?.specialType != null && c2?.specialType != null) {
            return processSpecialCombo(pos1, c1.specialType!!, pos2, c2.specialType!!)
        }

        // Check for special activation via swap
        if (c1?.specialType != null || c2?.specialType != null) {
            board.swap(pos1, pos2)
            val specialPos = if (c1?.specialType != null) pos2 else pos1
            val specialCrystal = board.getCrystal(specialPos)
            if (specialCrystal?.specialType != null) {
                return activateSpecial(specialPos, specialCrystal.specialType!!)
            }
        }

        // Normal swap
        board.swap(pos1, pos2)
        val matches = matchFinder.findAllMatches()

        if (matches.isEmpty()) {
            // Invalid move — swap back
            board.swap(pos1, pos2)
            _state.value = EngineState.WAITING_FOR_INPUT
            return false
        }

        // Valid move — process matches
        movesLeft--
        emitEvent(GameEvent.MovesUpdated(movesLeft))
        cascadeMultiplier = 1.0f
        processMatches(matches, 0)

        return true
    }

    /**
     * Process found matches, create specials, remove crystals, apply gravity.
     */
    private fun processMatches(matches: List<Match>, cascadeLevel: Int) {
        _state.value = EngineState.PROCESSING_MATCHES
        emitEvent(GameEvent.MatchesFound(matches, cascadeLevel))

        var matchScore = 0
        val allDestroyed = mutableListOf<Position>()

        for (match in matches) {
            val boosterType = effects.determineBoosterType(match)

            if (boosterType != null) {
                // Create a special crystal at the center of the match
                val centerPos = match.cells[match.cells.size / 2]
                val crystal = board.getCrystal(centerPos)
                if (crystal != null) {
                    board.setCrystal(
                        centerPos,
                        crystal.copy(specialType = boosterType)
                    )
                    emitEvent(GameEvent.SpecialCreated(centerPos, boosterType))
                }

                // Remove other cells in the match (not the center where special was created)
                match.cells.filter { it != centerPos }.forEach { pos ->
                    board.setCrystal(pos, null)
                    allDestroyed.add(pos)
                }
            } else {
                // Remove all cells in the match
                match.cells.forEach { pos ->
                    board.setCrystal(pos, null)
                    allDestroyed.add(pos)
                }
            }

            // Score calculation with cascade multiplier
            val baseScore = when {
                match.length >= 5 -> 250 * match.length
                match.length == 4 -> 150 * match.length
                else -> 100 * match.length
            }
            matchScore += (baseScore * cascadeMultiplier).toInt()

            // Track goal progress
            trackGoalProgress(match)
        }

        // Damage adjacent obstacles
        val damagedObstacles = effects.damageAdjacentObstacles(allDestroyed)
        for (pos in damagedObstacles) {
            val remaining = board.getCrystal(pos)?.obstacle?.layers ?: 0
            emitEvent(GameEvent.ObstacleDamaged(pos, remaining))
            if (remaining == 0) obstaclesCleared++
        }

        // Update score
        score += matchScore
        emitEvent(GameEvent.ScoreUpdated(score, matchScore))
        emitEvent(GameEvent.CrystalsDestroyed(allDestroyed, matchScore))

        // Apply gravity
        _state.value = EngineState.APPLYING_GRAVITY
        val movements = physics.applyGravity()
        emitEvent(GameEvent.GravityApplied(movements))

        // Check for cascade matches
        cascadeMultiplier *= 1.2f
        val cascadeMatches = matchFinder.findAllMatches()
        if (cascadeMatches.isNotEmpty()) {
            processMatches(cascadeMatches, cascadeLevel + 1)
            return
        }

        // Check for valid moves
        if (!matchFinder.hasValidMoves()) {
            board.shuffle()
            emitEvent(GameEvent.BoardShuffled)
            // Check again after shuffle
            if (!matchFinder.hasValidMoves()) {
                emitEvent(GameEvent.NoValidMoves)
            }
        }

        // Check win/lose conditions
        checkGameState()
    }

    /**
     * Activate a special crystal.
     */
    private fun activateSpecial(pos: Position, type: SpecialType): Boolean {
        val destroyed = effects.processSpecialEffect(pos, type)
        emitEvent(GameEvent.SpecialActivated(pos, type, destroyed))

        destroyed.forEach { board.setCrystal(it, null) }

        val baseScore = destroyed.size * 200
        score += baseScore
        emitEvent(GameEvent.ScoreUpdated(score, baseScore))

        // Damage obstacles
        effects.damageAdjacentObstacles(destroyed)

        movesLeft--
        emitEvent(GameEvent.MovesUpdated(movesLeft))

        // Apply gravity and check cascades
        physics.applyGravity()
        val cascades = matchFinder.findAllMatches()
        if (cascades.isNotEmpty()) {
            cascadeMultiplier = 1.2f
            processMatches(cascades, 0)
        } else {
            checkGameState()
        }

        return true
    }

    /**
     * Process special + special combo.
     */
    private fun processSpecialCombo(
        pos1: Position, type1: SpecialType,
        pos2: Position, type2: SpecialType
    ): Boolean {
        val destroyed = effects.processSpecialCombo(pos1, type1, pos2, type2)
        destroyed.forEach { board.setCrystal(it, null) }

        val baseScore = destroyed.size * 300
        score += baseScore
        emitEvent(GameEvent.ScoreUpdated(score, baseScore))

        movesLeft--
        emitEvent(GameEvent.MovesUpdated(movesLeft))

        physics.applyGravity()
        val cascades = matchFinder.findAllMatches()
        if (cascades.isNotEmpty()) {
            cascadeMultiplier = 1.2f
            processMatches(cascades, 0)
        } else {
            checkGameState()
        }

        return true
    }

    /**
     * Track goal progress based on match type and level goal.
     */
    private fun trackGoalProgress(match: Match) {
        val level = currentLevel ?: return

        when (level.getGoalType()) {
            GoalType.COLLECT -> {
                val targetType = try {
                    CrystalType.valueOf(level.goalTarget ?: "")
                } catch (e: Exception) {
                    null
                }
                if (targetType != null && match.type == targetType) {
                    goalProgress += match.length
                } else if (targetType == null) {
                    // Collect any type
                    goalProgress += match.length
                }
            }
            GoalType.SCORE -> {
                goalProgress = score
            }
            GoalType.CLEAR_OBSTACLES -> {
                goalProgress = obstaclesCleared
            }
            GoalType.TIME_MODE -> {
                goalProgress = score
            }
            GoalType.INGREDIENT_DROP -> {
                // Tracked separately
            }
        }

        emitEvent(GameEvent.ProgressUpdated(goalProgress, goalTarget))
    }

    /**
     * Check win/loss conditions.
     */
    private fun checkGameState() {
        val level = currentLevel ?: return

        // Check win condition
        val won = when (level.getGoalType()) {
            GoalType.COLLECT -> goalProgress >= goalTarget
            GoalType.SCORE -> score >= goalTarget
            GoalType.CLEAR_OBSTACLES -> obstaclesCleared >= goalTarget
            GoalType.TIME_MODE -> false // Handled by timer
            GoalType.INGREDIENT_DROP -> goalProgress >= goalTarget
        }

        if (won) {
            val stars = calculateStars()
            _state.value = EngineState.GAME_WON
            emitEvent(GameEvent.GameWon(stars, score))
            return
        }

        // Check loss condition
        if (movesLeft <= 0 && level.getGoalType() != GoalType.TIME_MODE) {
            _state.value = EngineState.GAME_LOST
            emitEvent(GameEvent.GameLost)
            return
        }

        _state.value = EngineState.WAITING_FOR_INPUT
    }

    /**
     * Calculate stars based on score vs requirements.
     */
    fun calculateStars(): Int {
        val level = currentLevel ?: return 0
        return when {
            score >= level.starRequirements.threeStars -> 3
            score >= level.starRequirements.twoStars -> 2
            score >= level.starRequirements.oneStar -> 1
            else -> 0
        }
    }

    // ===== BOOSTER METHODS =====

    /**
     * Use Hammer booster: destroy a single crystal.
     */
    fun useHammer(pos: Position): Boolean {
        val crystal = board.getCrystal(pos) ?: return false
        if (crystal.isStone) return false

        if (crystal.specialType != null) {
            activateSpecial(pos, crystal.specialType!!)
        } else {
            board.setCrystal(pos, null)
            score += 50
            effects.damageAdjacentObstacles(listOf(pos))
            physics.applyGravitySimple()
            val cascades = matchFinder.findAllMatches()
            if (cascades.isNotEmpty()) processMatches(cascades, 0)
            else _state.value = EngineState.WAITING_FOR_INPUT
        }
        return true
    }

    /**
     * Use Shuffle booster: randomly rearrange all crystals.
     */
    fun useShuffle() {
        board.shuffle()
        // Ensure no pre-existing matches after shuffle
        while (matchFinder.findAllMatches().isNotEmpty()) {
            board.shuffle()
        }
        emitEvent(GameEvent.BoardShuffled)
        _state.value = EngineState.WAITING_FOR_INPUT
    }

    /**
     * Use Bomb booster: place bomb specials randomly.
     */
    fun useBombBooster() {
        var placed = 0
        val positions = mutableListOf<Position>()
        for (row in 0 until board.height) {
            for (col in 0 until board.width) {
                val crystal = board.getCrystal(Position(row, col))
                if (crystal != null && !crystal.isStone && crystal.specialType == null) {
                    positions.add(Position(row, col))
                }
            }
        }
        positions.shuffle()
        for (pos in positions.take(3)) {
            val crystal = board.getCrystal(pos)!!
            board.setCrystal(pos, crystal.copy(specialType = SpecialType.BOMB))
            emitEvent(GameEvent.SpecialCreated(pos, SpecialType.BOMB))
            placed++
        }
    }

    /**
     * Add extra moves.
     */
    fun addExtraMoves(count: Int = 3) {
        movesLeft += count
        emitEvent(GameEvent.MovesUpdated(movesLeft))
    }

    /**
     * Pause the game.
     */
    fun pause() {
        if (_state.value == EngineState.WAITING_FOR_INPUT) {
            _state.value = EngineState.PAUSED
        }
    }

    /**
     * Resume the game.
     */
    fun resume() {
        if (_state.value == EngineState.PAUSED) {
            _state.value = EngineState.WAITING_FOR_INPUT
        }
    }

    /**
     * Force game over for time mode.
     */
    fun forceTimeUp() {
        val stars = calculateStars()
        if (goalProgress >= goalTarget) {
            _state.value = EngineState.GAME_WON
            emitEvent(GameEvent.GameWon(stars, score))
        } else {
            _state.value = EngineState.GAME_LOST
            emitEvent(GameEvent.GameLost)
        }
    }

    fun getSelectedPosition(): Position? = selectedPosition

    fun getBoardState(): Array<Array<Crystal?>> = board.grid

    private fun emitEvent(event: GameEvent) {
        _events.value = event
    }
}
