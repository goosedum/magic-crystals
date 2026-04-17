package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.crystalgame.magical.data.local.database.AchievementEntity
import com.crystalgame.magical.data.local.database.AchievementDao
import com.crystalgame.magical.data.repository.*
import com.crystalgame.magical.domain.model.Player
import com.crystalgame.magical.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileStats(
    val levelsCompleted: Int = 0,
    val totalStars: Int = 0,
    val totalScore: Int = 0
)

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val levelRepository: LevelRepository,
    private val achievementDao: AchievementDao
) : ViewModel() {
    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player.asStateFlow()

    private val _stats = MutableStateFlow(ProfileStats())
    val stats: StateFlow<ProfileStats> = _stats.asStateFlow()

    private val _achievements = MutableStateFlow<List<AchievementEntity>>(emptyList())
    val achievements: StateFlow<List<AchievementEntity>> = _achievements.asStateFlow()

    init { loadProfile() }

    private fun loadProfile() {
        viewModelScope.launch {
            val p = playerRepository.getCurrentPlayer() ?: return@launch
            _player.value = p
            _stats.value = ProfileStats(
                levelsCompleted = levelRepository.getCompletedLevelCount(p.playerId),
                totalStars = levelRepository.getTotalStars(p.playerId),
                totalScore = p.totalScore
            )
            _achievements.value = achievementDao.getAllAchievements()
        }
    }
}

@Composable
fun AccountScreen(
    onBack: () -> Unit,
    onSettings: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val player by viewModel.player.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val achievements by viewModel.achievements.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))))
    ) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = Color.White)
                }
                Text(stringResource(R.string.profile_title), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(48.dp))
            }

            // Profile card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.padding(16.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier.size(80.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(PurplePrimary, PinkAccent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 40.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(player?.username ?: stringResource(R.string.leaderboard_player), fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = Color.White)
                    Text(stringResource(R.string.level, player?.level ?: 1), fontSize = 14.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Experience bar
                    val expProgress = player?.experienceProgress() ?: 0f
                    Text(stringResource(R.string.profile_experience, player?.experience ?: 0, player?.experienceForNextLevel() ?: 1000),
                        fontSize = 12.sp, color = TextSecondary)
                    LinearProgressIndicator(
                        progress = { expProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).padding(top = 4.dp),
                        color = PurplePrimary,
                        trackColor = CardBackgroundLight,
                        drawStopIndicator = {}
                    )
                }
            }

            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("🏆", stringResource(R.string.profile_levels), "${stats.levelsCompleted}", Modifier.weight(1f))
                StatCard("⭐", stringResource(R.string.profile_stars), "${stats.totalStars}", Modifier.weight(1f))
                StatCard("📊", stringResource(R.string.profile_score), "${stats.totalScore}", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Achievements
            Text(stringResource(R.string.profile_achievements), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = PinkAccent, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))

            achievements.forEach { ach ->
                AchievementRow(ach)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Settings button
            Button(
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardBackgroundLight),
                shape = RoundedCornerShape(12.dp)
            ) { Text(stringResource(R.string.profile_settings), color = TextSecondary) }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatCard(icon: String, label: String, value: String, modifier: Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 24.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun AchievementRow(achievement: AchievementEntity) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.isUnlocked) CardBackground else CardBackgroundLight.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(achievement.icon, fontSize = 24.sp,
                modifier = Modifier.padding(end = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(achievement.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    color = if (achievement.isUnlocked) Color.White else TextSecondary)
                Text(achievement.description, fontSize = 11.sp, color = TextSecondary)
                if (!achievement.isUnlocked && achievement.maxProgress > 1) {
                    LinearProgressIndicator(
                        progress = { achievement.progress.toFloat() / achievement.maxProgress },
                        modifier = Modifier.fillMaxWidth().height(4.dp).padding(top = 4.dp),
                        color = PurplePrimary, trackColor = CardBackgroundLight,
                        drawStopIndicator = {}
                    )
                }
            }
            if (achievement.isUnlocked) {
                Text("✅", fontSize = 18.sp)
            }
        }
    }
}
