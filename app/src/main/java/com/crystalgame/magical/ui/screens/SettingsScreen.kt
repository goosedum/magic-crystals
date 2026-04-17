package com.crystalgame.magical.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.ui.theme.*
import com.crystalgame.magical.R

@Composable
fun SettingsScreen(
    gamePreferences: GamePreferences,
    onBack: () -> Unit
) {
    var soundEnabled by remember { mutableStateOf(gamePreferences.soundEnabled) }
    var musicEnabled by remember { mutableStateOf(gamePreferences.musicEnabled) }
    var vibrationEnabled by remember { mutableStateOf(gamePreferences.vibrationEnabled) }
    var selectedLanguage by remember { mutableStateOf(gamePreferences.language) }
    var graphicsQuality by remember { mutableStateOf(gamePreferences.graphicsQuality) }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(MenuBgTop, PurpleDark, Color(0xFF1A0F30))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, stringResource(R.string.back), tint = Color.White)
                }
                Text(stringResource(R.string.settings_title), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sound & Music
            SettingsSection(stringResource(R.string.settings_sound_music_title)) {
                SettingsToggle(stringResource(R.string.settings_sound_effects), soundEnabled) {
                    soundEnabled = it
                    gamePreferences.soundEnabled = it
                }
                SettingsToggle(stringResource(R.string.settings_music), musicEnabled) {
                    musicEnabled = it
                    gamePreferences.musicEnabled = it
                }
                SettingsToggle(stringResource(R.string.settings_vibration), vibrationEnabled) {
                    vibrationEnabled = it
                    gamePreferences.vibrationEnabled = it
                }
            }

            // Graphics
            SettingsSection(stringResource(R.string.settings_graphics_title)) {
                Text(stringResource(R.string.settings_graphics_quality), fontSize = 14.sp, color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("LOW", "MEDIUM", "HIGH").forEach { quality ->
                        val isSelected = graphicsQuality == quality
                        Button(
                            onClick = {
                                graphicsQuality = quality
                                gamePreferences.graphicsQuality = quality
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) PurplePrimary else CardBackgroundLight
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                when (quality) {
                                    "LOW" -> stringResource(R.string.settings_graphics_low)
                                    "MEDIUM" -> stringResource(R.string.settings_graphics_medium)
                                    else -> stringResource(R.string.settings_graphics_high)
                                },
                                fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Language
            SettingsSection(stringResource(R.string.settings_language_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("uk" to "🇺🇦 Укр", "en" to "🇬🇧 Eng", "ru" to "🇷🇺 Рус").forEach { (code, name) ->
                        val isSelected = selectedLanguage == code
                        Button(
                            onClick = {
                                selectedLanguage = code
                                gamePreferences.language = code
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) PurplePrimary else CardBackgroundLight
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // About
            SettingsSection(stringResource(R.string.settings_about_title)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_name), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(stringResource(R.string.version), fontSize = 13.sp, color = TextSecondary)
                    Text(stringResource(R.string.copyright), fontSize = 12.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = PinkAccent, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 15.sp, color = Color.White)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PurplePrimary,
                checkedTrackColor = PurplePrimary.copy(alpha = 0.3f)
            )
        )
    }
}
