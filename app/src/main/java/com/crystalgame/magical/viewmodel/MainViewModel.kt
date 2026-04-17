package com.crystalgame.magical.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.data.repository.PlayerRepository
import com.crystalgame.magical.domain.model.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val gamePreferences: GamePreferences
) : ViewModel() {

    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadOrCreatePlayer()
    }

    private fun loadOrCreatePlayer() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                var player = playerRepository.getCurrentPlayer()
                if (player == null) {
                    player = playerRepository.createNewPlayer("Гравець")
                    gamePreferences.playerId = player.playerId
                    gamePreferences.isFirstLaunch = false
                }
                // Restore hearts based on time
                playerRepository.restoreHearts()
                _player.value = playerRepository.getCurrentPlayer()
            } catch (e: Exception) {
                // Fallback
                _player.value = Player(
                    playerId = "local",
                    username = "Гравець"
                )
            }
            _isLoading.value = false
        }
    }

    fun refreshPlayer() {
        viewModelScope.launch {
            playerRepository.restoreHearts()
            _player.value = playerRepository.getCurrentPlayer()
        }
    }
}
