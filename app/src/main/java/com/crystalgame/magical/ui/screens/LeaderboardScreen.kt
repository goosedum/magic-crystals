package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.crystalgame.magical.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crystalgame.magical.data.local.database.LeaderboardEntity
import com.crystalgame.magical.data.repository.*
import com.crystalgame.magical.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val leaderboardRepository: LeaderboardRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {
    private val _entries = MutableStateFlow<List<LeaderboardEntity>>(emptyList())
    val entries: StateFlow<List<LeaderboardEntity>> = _entries.asStateFlow()

    private val _currentPlayerId = MutableStateFlow("")
    val currentPlayerId: StateFlow<String> = _currentPlayerId.asStateFlow()

    init { loadLeaderboard() }

    fun loadLeaderboard() {
        viewModelScope.launch {
            _entries.value = leaderboardRepository.getTopPlayers()
            _currentPlayerId.value = playerRepository.getCurrentPlayer()?.playerId ?: ""
        }
    }
}

@Composable
fun LeaderboardScreen(
    onBack: () -> Unit,
    viewModel: LeaderboardViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsState()
    val currentPlayerId by viewModel.currentPlayerId.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = Color.White)
                }
                Text(stringResource(R.string.leaderboard_title), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = GoldColor, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(48.dp))
            }

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.leaderboard_empty_title), fontSize = 16.sp, color = TextSecondary)
                        Text(stringResource(R.string.leaderboard_empty_desc), fontSize = 14.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(entries) { index, entry ->
                        val rank = index + 1
                        val isCurrentPlayer = entry.playerId == currentPlayerId
                        LeaderboardRow(rank, entry, isCurrentPlayer)
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntity,
    isCurrentPlayer: Boolean
) {
    val medal = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> null
    }

    val bgColor = when {
        isCurrentPlayer -> PurplePrimary.copy(alpha = 0.2f)
        rank <= 3 -> GoldColor.copy(alpha = 0.08f)
        else -> CardBackground
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = if (isCurrentPlayer) BorderStroke(1.dp, PurplePrimary) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank
            Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                if (medal != null) {
                    Text(medal, fontSize = 22.sp)
                } else {
                    Text("$rank", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Player info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.username.ifEmpty { stringResource(R.string.leaderboard_player) },
                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        color = if (isCurrentPlayer) PurplePrimary else Color.White
                    )
                    if (isCurrentPlayer) {
                        Text(stringResource(R.string.leaderboard_you), fontSize = 12.sp, color = PinkAccent,
                            modifier = Modifier.padding(start = 4.dp))
                    }
                }
                Text(stringResource(R.string.level, entry.level), fontSize = 11.sp, color = TextSecondary)
            }

            // Score
            Text("${entry.score}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldColor)
        }
    }
}
