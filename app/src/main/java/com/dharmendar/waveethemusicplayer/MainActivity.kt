package com.dharmendar.waveethemusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.dharmendar.waveethemusicplayer.ui.navigation.WaveeNavHost
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaveeTheMusicPlayerTheme {
                val navController = rememberNavController()
                WaveeNavHost(navController = navController)
            }
        }
    }
}
