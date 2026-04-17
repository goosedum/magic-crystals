package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.crystalgame.magical.domain.model.BoosterType
import com.crystalgame.magical.ui.components.CrystalBoard
import com.crystalgame.magical.ui.theme.*
import com.crystalgame.magical.viewmodel.GameViewModel
import androidx.compose.ui.res.stringResource
import com.crystalgame.magical.R

@Composable
fun GameScreen(
    levelId: Int,
    onBackToMenu: () -> Unit,
    onNextLevel: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(levelId) {
        viewModel.initializeGame(levelId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Top HUD
            GameTopBar(
                hearts = uiState.hearts,
                coins = uiState.coins,
                gems = uiState.gems,
                levelNumber = uiState.levelNumber,
                onPause = { viewModel.pauseGame() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Goal description
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardBackground.copy(alpha = 0.6f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.goalDescription,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Crystal Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.board.isNotEmpty()) {
                    CrystalBoard(
                        board = uiState.board,
                        boardWidth = uiState.boardWidth,
                        boardHeight = uiState.boardHeight,
                        selectedPosition = uiState.selectedPosition,
                        activeBooster = uiState.activeBooster,
                        onCrystalTapped = { row, col -> viewModel.onCrystalTapped(row, col) },
                        onSwipe = { fr, fc, tr, tc -> viewModel.onSwipe(fr, fc, tr, tc) },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom HUD
            GameBottomBar(
                movesLeft = uiState.movesLeft,
                score = uiState.score,
                progress = if (uiState.goalTarget > 0)
                    uiState.goalProgress.toFloat() / uiState.goalTarget else 0f,
                boosters = uiState.boosters,
                activeBooster = uiState.activeBooster,
                onBoosterClicked = { viewModel.activateBooster(it) },
                onCancelBooster = { viewModel.cancelBooster() }
            )
        }

        // Win Dialog
        if (uiState.showWinDialog) {
            WinDialog(
                stars = uiState.stars,
                score = uiState.score,
                onNextLevel = {
                    viewModel.dismissWinDialog()
                    onNextLevel()
                },
                onMenu = {
                    viewModel.dismissWinDialog()
                    onBackToMenu()
                }
            )
        }

        // Lose Dialog
        if (uiState.showLoseDialog) {
            LoseDialog(
                score = uiState.score,
                onRetry = {
                    viewModel.dismissLoseDialog()
                    viewModel.retryLevel()
                },
                onMenu = {
                    viewModel.dismissLoseDialog()
                    onBackToMenu()
                }
            )
        }

        // Pause Dialog
        if (uiState.showPauseDialog) {
            PauseDialog(
                onResume = { viewModel.resumeGame() },
                onMenu = {
                    viewModel.resumeGame()
                    onBackToMenu()
                }
            )
        }
    }
}

@Composable
private fun GameTopBar(
    hearts: Int,
    coins: Int,
    gems: Int,
    levelNumber: Int,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBackground.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyBadge(icon = "❤️", value = "$hearts", color = HeartRed)
        CurrencyBadge(icon = "💰", value = "$coins", color = CoinGold)
        CurrencyBadge(icon = "💎", value = "$gems", color = GemBlue)
        Text(
            text = stringResource(R.string.level, levelNumber),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )
        IconButton(onClick = onPause, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Pause, "Пауза", tint = Color.White)
        }
    }
}

@Composable
private fun GameBottomBar(
    movesLeft: Int,
    score: Int,
    progress: Float,
    boosters: Map<BoosterType, Int>,
    activeBooster: BoosterType?,
    onBoosterClicked: (BoosterType) -> Unit,
    onCancelBooster: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBackground.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Score and Moves
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.game_moves_left, movesLeft),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (movesLeft <= 3) DangerRed else Color.White
            )
            Text(
                text = stringResource(R.string.game_score, score),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GoldColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Progress bar
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = PinkAccent,
            trackColor = CardBackgroundLight,
            drawStopIndicator = {}
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Boosters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BoosterType.values().forEach { type ->
                val count = boosters[type] ?: 0
                val isActive = activeBooster == type
                BoosterButton(
                    type = type,
                    count = count,
                    isActive = isActive,
                    onClick = {
                        if (isActive) onCancelBooster()
                        else onBoosterClicked(type)
                    }
                )
            }
        }
    }
}

@Composable
private fun BoosterButton(
    type: BoosterType,
    count: Int,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val icon = com.crystalgame.magical.domain.model.Booster.getIcon(type)
    val bgColor = if (isActive) PinkAccent.copy(alpha = 0.3f) else CardBackgroundLight

    Button(
        onClick = onClick,
        enabled = count > 0,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            disabledContainerColor = CardBackgroundLight.copy(alpha = 0.3f)
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = icon, fontSize = 18.sp)
            Text(
                text = "×$count",
                fontSize = 10.sp,
                color = if (count > 0) Color.White else TextSecondary
            )
        }
    }
}

@Composable
private fun WinDialog(
    stars: Int,
    score: Int,
    onNextLevel: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = CardBackground,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🎉 " + stringResource(R.string.game_won_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (1..3).map { if (it <= stars) "⭐" else "☆" }.joinToString(" "),
                    fontSize = 36.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        text = {
            Text(
                text = stringResource(R.string.game_score, score),
                fontSize = 18.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onNextLevel,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(stringResource(R.string.game_next), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(stringResource(R.string.game_menu), color = TextSecondary)
            }
        }
    )
}

@Composable
private fun LoseDialog(
    score: Int,
    onRetry: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = CardBackground,
        title = {
            Text(
                text = "😔 " + stringResource(R.string.game_over_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = DangerRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = stringResource(R.string.game_score, score) + "\n" + stringResource(R.string.game_over_desc),
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(stringResource(R.string.game_retry), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(stringResource(R.string.game_menu), color = TextSecondary)
            }
        }
    )
}

@Composable
private fun PauseDialog(
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        containerColor = CardBackground,
        title = {
            Text(
                text = "⏸ " + stringResource(R.string.game_pause),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = null,
        confirmButton = {
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(stringResource(R.string.game_resume), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(stringResource(R.string.game_exit_menu), color = DangerRed)
            }
        }
    )
}
