package com.crystalgame.magical.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import com.crystalgame.magical.R
import com.crystalgame.magical.ui.theme.*
import com.crystalgame.magical.viewmodel.MainViewModel

@Composable
fun MainMenuScreen(
    onPlayClicked: () -> Unit,
    onShopClicked: () -> Unit,
    onProfileClicked: () -> Unit,
    onLeaderboardClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val player by viewModel.player.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Logo scale animation
    val infiniteTransition = rememberInfiniteTransition(label = "menu")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )

    // Glow animation
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MenuBgTop, MenuBgBottom, Color(0xFF1A0F30))
                )
            )
    ) {
        // Decorative particles (simplified)
        repeat(8) { i ->
            val particleX by infiniteTransition.animateFloat(
                initialValue = (i * 45f) % 360f,
                targetValue = (i * 45f + 360f) % 720f,
                animationSpec = infiniteRepeatable(
                    animation = tween(8000 + i * 1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "particleX$i"
            )
            Box(
                modifier = Modifier
                    .offset(
                        x = (((particleX % 360) / 360 * 350) + 20).dp,
                        y = (100 + i * 80).dp
                    )
                    .size((3 + i % 4).dp)
                    .clip(CircleShape)
                    .background(
                        PurpleLight.copy(alpha = 0.2f + (i % 3) * 0.1f)
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Hearts, Coins, Gems, Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hearts
                CurrencyBadge(
                    icon = "❤️",
                    value = "${player?.hearts ?: 5}/${player?.maxHearts ?: 5}",
                    color = HeartRed
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Coins
                    CurrencyBadge(
                        icon = "💰",
                        value = "${player?.coins ?: 1000}",
                        color = CoinGold
                    )
                    // Gems
                    CurrencyBadge(
                        icon = "💎",
                        value = "${player?.gems ?: 0}",
                        color = GemBlue
                    )
                }

                // Settings
                IconButton(onClick = onSettingsClicked) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Налаштування",
                        tint = TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.3f))

            // Logo with glow
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.scale(logoScale)
            ) {
                // Glow behind logo
                Text(
                    text = "✨",
                    fontSize = 60.sp,
                    color = CrystalPurple.copy(alpha = glowAlpha),
                    modifier = Modifier.offset(y = (-30).dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "💎",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.app_name_magic),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 6.sp
                    )
                    Text(
                        text = stringResource(R.string.app_name_crystals),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = PinkAccent,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = stringResource(R.string.app_desc),
                        fontSize = 14.sp,
                        color = TextSecondary,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.3f))

            // Main buttons
            MenuButton(
                text = stringResource(R.string.menu_play),
                gradient = listOf(PurplePrimary, PinkAccent),
                onClick = onPlayClicked
            )

            Spacer(modifier = Modifier.height(14.dp))

            MenuButton(
                text = stringResource(R.string.menu_shop),
                gradient = listOf(CrystalGreen, Color(0xFF00B894)),
                onClick = onShopClicked
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MenuButton(
                    text = stringResource(R.string.menu_profile),
                    gradient = listOf(CrystalBlue, Color(0xFF0984E3)),
                    onClick = onProfileClicked,
                    modifier = Modifier.weight(1f)
                )
                MenuButton(
                    text = "ТОП", // Needs translation key later, but ok
                    gradient = listOf(CrystalYellow, Color(0xFFFFA502)),
                    onClick = onLeaderboardClicked,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Version
            Text(
                text = "v1.0.0",
                fontSize = 11.sp,
                color = TextSecondary.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun MenuButton(
    text: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradient), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 3.sp
            )
        }
    }
}

@Composable
fun CurrencyBadge(
    icon: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                color.copy(alpha = 0.15f),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = icon, fontSize = 16.sp)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
