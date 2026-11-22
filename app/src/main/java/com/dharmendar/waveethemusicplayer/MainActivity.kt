package com.dharmendar.waveethemusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.dharmendar.waveethemusicplayer.ui.navigation.WaveeNavHost
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.queue.QueueContent
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val playbackViewModel by viewModels<PlaybackViewModel>()
//    val queueViewModel by viewModels<QueueViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaveeTheMusicPlayerTheme {
                val uiState by playbackViewModel.uiState.collectAsState()
//                val queueUiState by queueViewModel.uiState.collectAsState()
                val navController = rememberNavController()
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    WaveeNavHost(navController = navController, playbackViewModel = playbackViewModel)

                    AnimatedVisibility(
                        uiState.isQueueSheetVisible,
                        enter = slideInVertically(initialOffsetY = {it}) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = {it}) + fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        QueueContent(
                            onDismiss = {
                                playbackViewModel.onAction(PlaybackAction.ToggleQueueSheet(!uiState.isQueueSheetVisible))
                            },
                            playbackViewModel = playbackViewModel,
                        )
                    }
                }
            }
        }
    }
}
