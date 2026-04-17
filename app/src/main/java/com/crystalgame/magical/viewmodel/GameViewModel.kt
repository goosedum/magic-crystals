package com.crystalgame.magical.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crystalgame.magical.data.local.gameengine.*
import com.crystalgame.magical.data.repository.*
import com.crystalgame.magical.domain.model.*
import com.crystalgame.magical.utils.SoundManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GameUiState(
    val board: Array<Array<Crystal?>> = emptyArray(),
    val score: Int = 0,
    val movesLeft: Int = 25,
    val goalProgress: Int = 0,
    val goalTarget: Int = 0,
    val goalDescription: String = "",
    val levelName: String = "",
    val levelNumber: Int = 0,
    val engineState: EngineState = EngineState.IDLE,
    val selectedPosition: Position? = null,
    val stars: Int = 0,
    val showWinDialog: Boolean = false,
    val showLoseDialog: Boolean = false,
    val showPauseDialog: Boolean = false,
    val boosters: Map<BoosterType, Int> = emptyMap(),
    val activeBooster: BoosterType? = null,
    val coins: Int = 0,
    val gems: Int = 0,
    val hearts: Int = 5,
    val cascadeLevel: Int = 0,
    val boardWidth: Int = 8,
    val boardHeight: Int = 8
)

@HiltViewModel
class GameViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val levelRepository: LevelRepository,
    private val shopRepository: ShopRepository,
    private val soundManager: SoundManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val gameEngine = GameEngine()
    private var currentLevel: Level? = null
    private var playerId: String = ""

    fun initializeGame(levelId: Int) {
        viewModelScope.launch {
            val level = levelRepository.getLevelById(levelId) ?: return@launch
            currentLevel = level
            val player = playerRepository.getCurrentPlayer() ?: return@launch
            playerId = player.playerId

            // Use a heart
            playerRepository.useHeart()

            // Track attempt
            levelRepository.incrementAttempts(playerId, levelId)

            // Initialize engine
            gameEngine.initialize(level)

            // Load boosters
            val boosters = shopRepository.getAllBoosters(playerId)

            val goalDesc = when (level.getGoalType()) {
                GoalType.COLLECT -> "Зібери ${level.goalValue} ${level.goalTarget?.lowercase() ?: ""}"
                GoalType.SCORE -> "Набери ${level.goalValue} очок"
                GoalType.CLEAR_OBSTACLES -> "Знищ ${level.goalValue} перешкод"
                GoalType.TIME_MODE -> "Набери ${level.goalValue} очок за ${level.timeLimit}с"
                GoalType.INGREDIENT_DROP -> "Опусти ${level.goalValue} інгредієнтів"
            }

            _uiState.value = GameUiState(
                board = gameEngine.board.grid.map { it.clone() }.toTypedArray(),
                score = 0,
                movesLeft = level.maxMoves,
                goalTarget = level.goalValue,
                goalDescription = goalDesc,
                levelName = level.name,
                levelNumber = level.id,
                engineState = EngineState.WAITING_FOR_INPUT,
                boosters = boosters,
                coins = player.coins,
                gems = player.gems,
                hearts = player.hearts - 1,
                boardWidth = level.boardWidth,
                boardHeight = level.boardHeight
            )

            // Observe engine events
            observeGameEvents()

            soundManager.playMusic("music_game")
        }
    }

    private fun observeGameEvents() {
        viewModelScope.launch {
            gameEngine.events.filterNotNull().collect { event ->
                when (event) {
                    is GameEvent.ScoreUpdated -> {
                        _uiState.update { it.copy(score = event.score) }
                    }
                    is GameEvent.MovesUpdated -> {
                        _uiState.update { it.copy(movesLeft = event.movesLeft) }
                    }
                    is GameEvent.ProgressUpdated -> {
                        _uiState.update {
                            it.copy(goalProgress = event.current, goalTarget = event.target)
                        }
                    }
                    is GameEvent.MatchesFound -> {
                        _uiState.update { it.copy(cascadeLevel = event.cascadeLevel) }
                        soundManager.play(if (event.cascadeLevel > 0) "sound_cascade" else "sound_match")
                    }
                    is GameEvent.GameWon -> {
                        handleGameWon(event.stars, event.score)
                    }
                    is GameEvent.GameLost -> {
                        handleGameLost()
                    }
                    is GameEvent.BoardShuffled -> {
                        soundManager.play("sound_shuffle")
                    }
                    else -> {}
                }

                // Update board state
                _uiState.update {
                    it.copy(
                        board = gameEngine.board.grid.map { row -> row.clone() }.toTypedArray(),
                        engineState = gameEngine.state.value,
                        selectedPosition = gameEngine.getSelectedPosition()
                    )
                }
            }
        }
    }

    fun onCrystalTapped(row: Int, col: Int) {
        val activeBooster = _uiState.value.activeBooster
        if (activeBooster == BoosterType.HAMMER) {
            useHammerAt(row, col)
            return
        }

        val wasSwapped = gameEngine.onCrystalTapped(row, col)
        if (wasSwapped) {
            soundManager.play("sound_swap")
        }

        _uiState.update {
            it.copy(
                board = gameEngine.board.grid.map { row -> row.clone() }.toTypedArray(),
                selectedPosition = gameEngine.getSelectedPosition(),
                engineState = gameEngine.state.value
            )
        }
    }

    fun onSwipe(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int) {
        val pos1 = Position(fromRow, fromCol)
        val pos2 = Position(toRow, toCol)
        val wasSwapped = gameEngine.trySwap(pos1, pos2)
        if (wasSwapped) {
            soundManager.play("sound_swap")
        } else {
            soundManager.play("sound_invalid_move")
        }
    }

    // Booster actions
    fun activateBooster(type: BoosterType) {
        viewModelScope.launch {
            val count = shopRepository.getBoosterCount(playerId, type)
            if (count <= 0) return@launch

            when (type) {
                BoosterType.HAMMER -> {
                    _uiState.update { it.copy(activeBooster = BoosterType.HAMMER) }
                }
                BoosterType.SHUFFLE -> {
                    if (shopRepository.useBooster(playerId, type)) {
                        gameEngine.useShuffle()
                        soundManager.play("sound_booster")
                        updateBoardState()
                    }
                }
                BoosterType.BOMB -> {
                    if (shopRepository.useBooster(playerId, type)) {
                        gameEngine.useBombBooster()
                        soundManager.play("sound_booster")
                        updateBoardState()
                    }
                }
                BoosterType.EXTRA_MOVES -> {
                    if (shopRepository.useBooster(playerId, type)) {
                        gameEngine.addExtraMoves(3)
                        soundManager.play("sound_booster")
                    }
                }
            }
            refreshBoosters()
        }
    }

    private fun useHammerAt(row: Int, col: Int) {
        viewModelScope.launch {
            if (shopRepository.useBooster(playerId, BoosterType.HAMMER)) {
                gameEngine.useHammer(Position(row, col))
                soundManager.play("sound_booster")
                _uiState.update { it.copy(activeBooster = null) }
                updateBoardState()
                refreshBoosters()
            }
        }
    }

    fun cancelBooster() {
        _uiState.update { it.copy(activeBooster = null) }
    }

    fun pauseGame() {
        gameEngine.pause()
        soundManager.pauseMusic()
        _uiState.update { it.copy(showPauseDialog = true) }
    }

    fun resumeGame() {
        gameEngine.resume()
        soundManager.resumeMusic()
        _uiState.update { it.copy(showPauseDialog = false) }
    }

    private fun handleGameWon(stars: Int, score: Int) {
        viewModelScope.launch {
            val level = currentLevel ?: return@launch

            // Record completion
            levelRepository.recordLevelCompletion(playerId, level.id, stars, score)

            // Add rewards
            playerRepository.addCoins(level.reward.coins)
            playerRepository.addExperience(level.reward.experience)
            playerRepository.addTotalScore(score)

            soundManager.play("sound_level_complete")

            _uiState.update {
                it.copy(
                    showWinDialog = true,
                    stars = stars
                )
            }
        }
    }

    private fun handleGameLost() {
        soundManager.play("sound_game_over")
        _uiState.update { it.copy(showLoseDialog = true) }
    }

    fun dismissWinDialog() {
        _uiState.update { it.copy(showWinDialog = false) }
    }

    fun dismissLoseDialog() {
        _uiState.update { it.copy(showLoseDialog = false) }
    }

    fun retryLevel() {
        currentLevel?.let { initializeGame(it.id) }
    }

    private fun updateBoardState() {
        _uiState.update {
            it.copy(
                board = gameEngine.board.grid.map { row -> row.clone() }.toTypedArray(),
                engineState = gameEngine.state.value
            )
        }
    }

    private fun refreshBoosters() {
        viewModelScope.launch {
            val boosters = shopRepository.getAllBoosters(playerId)
            _uiState.update { it.copy(boosters = boosters) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.stopMusic()
    }
}
