package com.crystalgame.magical.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.ui.screens.*
import com.crystalgame.magical.utils.SoundManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

sealed class Screen(val route: String) {
    object MainMenu : Screen("main_menu")
    object LevelSelect : Screen("level_select")
    object Game : Screen("game/{levelId}") {
        fun createRoute(levelId: Int) = "game/$levelId"
    }
    object Shop : Screen("shop")
    object Account : Screen("account")
    object Leaderboard : Screen("leaderboard")
    object Settings : Screen("settings")
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SoundManagerEntryPoint {
    fun soundManager(): SoundManager
}

@Composable
fun MagicalNavHost(
    navController: NavHostController,
    gamePreferences: GamePreferences
) {
    val context = LocalContext.current
    val entryPoint = EntryPointAccessors.fromApplication(
        context.applicationContext,
        SoundManagerEntryPoint::class.java
    )
    val soundManager = entryPoint.soundManager()

    // Sync sound settings from preferences
    LaunchedEffect(Unit) {
        soundManager.soundEnabled = gamePreferences.soundEnabled
        soundManager.musicEnabled = gamePreferences.musicEnabled
    }

    NavHost(
        navController = navController,
        startDestination = Screen.MainMenu.route
    ) {
        composable(Screen.MainMenu.route) {
            // Play menu music when entering main menu
            LaunchedEffect(Unit) {
                soundManager.soundEnabled = gamePreferences.soundEnabled
                soundManager.musicEnabled = gamePreferences.musicEnabled
                soundManager.playMusic("music_menu")
            }

            MainMenuScreen(
                onPlayClicked = { navController.navigate(Screen.LevelSelect.route) },
                onShopClicked = { navController.navigate(Screen.Shop.route) },
                onProfileClicked = { navController.navigate(Screen.Account.route) },
                onLeaderboardClicked = { navController.navigate(Screen.Leaderboard.route) },
                onSettingsClicked = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.LevelSelect.route) {
            // Keep menu music playing on level select
            LevelSelectScreen(
                onLevelSelected = { levelId ->
                    navController.navigate(Screen.Game.createRoute(levelId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Game.route,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1

            // Game music is started by GameViewModel, but stop on exit
            DisposableEffect(Unit) {
                onDispose {
                    soundManager.stopMusic()
                }
            }

            GameScreen(
                levelId = levelId,
                onBackToMenu = {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                },
                onNextLevel = {
                    navController.popBackStack()
                    navController.navigate(Screen.Game.createRoute(levelId + 1))
                }
            )
        }

        composable(Screen.Shop.route) {
            // Play shop music
            LaunchedEffect(Unit) {
                soundManager.playMusic("music_shop")
            }
            DisposableEffect(Unit) {
                onDispose {
                    soundManager.stopMusic()
                }
            }

            ShopScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Account.route) {
            AccountScreen(
                onBack = { navController.popBackStack() },
                onSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                gamePreferences = gamePreferences,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
