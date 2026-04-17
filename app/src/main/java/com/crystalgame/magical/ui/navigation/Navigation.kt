package com.crystalgame.magical.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.ui.screens.*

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

@Composable
fun MagicalNavHost(
    navController: NavHostController,
    gamePreferences: GamePreferences
) {
    NavHost(
        navController = navController,
        startDestination = Screen.MainMenu.route
    ) {
        composable(Screen.MainMenu.route) {
            MainMenuScreen(
                onPlayClicked = { navController.navigate(Screen.LevelSelect.route) },
                onShopClicked = { navController.navigate(Screen.Shop.route) },
                onProfileClicked = { navController.navigate(Screen.Account.route) },
                onLeaderboardClicked = { navController.navigate(Screen.Leaderboard.route) },
                onSettingsClicked = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.LevelSelect.route) {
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
