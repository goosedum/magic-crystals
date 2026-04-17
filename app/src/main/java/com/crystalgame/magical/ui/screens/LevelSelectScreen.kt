package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import com.crystalgame.magical.R
import com.crystalgame.magical.data.local.database.LevelProgressEntity
import com.crystalgame.magical.data.repository.LevelRepository
import com.crystalgame.magical.domain.model.Chapter
import com.crystalgame.magical.domain.model.Level
import com.crystalgame.magical.ui.theme.*
import com.crystalgame.magical.viewmodel.MainViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.crystalgame.magical.data.repository.PlayerRepository

@HiltViewModel
class LevelSelectViewModel @Inject constructor(
    private val levelRepository: LevelRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {

    private val _selectedChapter = MutableStateFlow(1)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _levels = MutableStateFlow<List<Level>>(emptyList())
    val levels: StateFlow<List<Level>> = _levels.asStateFlow()

    private val _progress = MutableStateFlow<Map<Int, LevelProgressEntity>>(emptyMap())
    val progress: StateFlow<Map<Int, LevelProgressEntity>> = _progress.asStateFlow()

    private val _highestCompleted = MutableStateFlow(0)
    val highestCompleted: StateFlow<Int> = _highestCompleted.asStateFlow()

    init {
        loadLevels(1)
    }

    fun selectChapter(chapter: Int) {
        _selectedChapter.value = chapter
        loadLevels(chapter)
    }

    private fun loadLevels(chapter: Int) {
        viewModelScope.launch {
            _levels.value = levelRepository.getLevelsForChapter(chapter)
            val player = playerRepository.getCurrentPlayer()
            if (player != null) {
                val allProgress = levelRepository.getAllProgress(player.playerId)
                _progress.value = allProgress.associateBy { it.levelId }
                _highestCompleted.value = levelRepository
                    .run { levelRepository.getAllProgress(player.playerId) }
                    .filter { it.isCompleted }
                    .maxOfOrNull { it.levelId } ?: 0
            }
        }
    }
}

@Composable
fun LevelSelectScreen(
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: LevelSelectViewModel = hiltViewModel()
) {
    val selectedChapter by viewModel.selectedChapter.collectAsState()
    val levels by viewModel.levels.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val highestCompleted by viewModel.highestCompleted.collectAsState()

    val chapters = Chapter.ALL_CHAPTERS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = Color.White)
                }
                Text(
                    text = stringResource(R.string.level_select_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            // Chapter selector
            ScrollableTabRow(
                selectedTabIndex = selectedChapter - 1,
                containerColor = Color.Transparent,
                contentColor = PurplePrimary,
                edgePadding = 16.dp,
                divider = {}
            ) {
                chapters.forEachIndexed { index, chapter ->
                    Tab(
                        selected = selectedChapter == chapter.id,
                        onClick = { viewModel.selectChapter(chapter.id) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .background(
                                    if (selectedChapter == chapter.id)
                                        Brush.horizontalGradient(listOf(PurplePrimary, PinkAccent))
                                    else
                                        Brush.horizontalGradient(
                                            listOf(
                                                CardBackgroundLight,
                                                CardBackgroundLight
                                            )
                                        ),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = chapter.nameUk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(levels) { level ->
                    val levelProgress = progress[level.id]
                    val isUnlocked = level.id <= highestCompleted + 1
                    val stars = levelProgress?.stars ?: 0

                    LevelCard(
                        levelNumber = level.id,
                        stars = stars,
                        isUnlocked = isUnlocked,
                        isCompleted = levelProgress?.isCompleted == true,
                        difficulty = level.difficulty,
                        onClick = {
                            if (isUnlocked) onLevelSelected(level.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    levelNumber: Int,
    stars: Int,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    difficulty: String,
    onClick: () -> Unit
) {
    val bgColor = when {
        !isUnlocked -> CardBackgroundLight.copy(alpha = 0.3f)
        isCompleted -> CardBackground
        else -> CardBackgroundLight
    }

    val borderColor = when {
        isCompleted && stars == 3 -> GoldColor
        isCompleted -> PurplePrimary
        isUnlocked -> PinkAccent.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Card(
        onClick = onClick,
        enabled = isUnlocked,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .aspectRatio(0.85f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!isUnlocked) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Заблоковано",
                    tint = TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(28.dp)
                )
            } else {
                // Level number
                Text(
                    text = "$levelNumber",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isCompleted) Color.White else PinkAccent
                )

                // Difficulty indicator
                val diffColor = when (difficulty) {
                    "EASY" -> SuccessGreen
                    "MEDIUM" -> WarningYellow
                    "HARD" -> DangerRed
                    else -> CrystalPurple
                }
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(diffColor)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Stars
                Row {
                    repeat(3) { i ->
                        Text(
                            text = if (i < stars) "⭐" else "☆",
                            fontSize = if (i < stars) 14.sp else 12.sp,
                            color = if (i < stars) StarFilled else StarEmpty
                        )
                    }
                }
            }
        }
    }
}
