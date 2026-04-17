package com.crystalgame.magical

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.crystalgame.magical.data.local.preferences.GamePreferences
import com.crystalgame.magical.ui.navigation.MagicalNavHost
import com.crystalgame.magical.ui.theme.MagicalCrystalsTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var gamePreferences: GamePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MagicalCrystalsTheme {
                val navController = rememberNavController()
                MagicalNavHost(
                    navController = navController,
                    gamePreferences = gamePreferences
                )
            }
        }
    }
}
