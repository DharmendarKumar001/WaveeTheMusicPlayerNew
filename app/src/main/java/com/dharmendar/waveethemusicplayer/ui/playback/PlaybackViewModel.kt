package com.dharmendar.waveethemusicplayer.ui.playback

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.playback.AudioController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaybackViewModel @Inject constructor(
    private val audioController: AudioController
) : ViewModel() {

    private val local = MutableStateFlow(LocalUiState())
    val uiState: StateFlow<PlaybackUiState> = combine(
        audioController.playbackState,
        audioController.queueSongs,
        audioController.positionMs,
        local,
    ) { playback, queue, position, local ->
        PlaybackUiState(
            playback = playback,
            queue = queue,
            positionMs = position,
            dragPositionMs = local.dragPositionMs,
            isQueueSheetVisible = local.isQueueSheetVisible,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaybackUiState())
    private var _showMiniPlayer = MutableStateFlow(false)
    val showMiniPlayer: StateFlow<Boolean> = _showMiniPlayer.asStateFlow()
    val playbackState = audioController.playbackState

//    fun updateCurrentPositionFrequently() {
//        viewModelScope.launch {
//            combine(
//                audioController.playbackState
//                    .map { it.isPlaying }
//                    .distinctUntilChanged(),
//                uiState.value.
//                }.distinctUntilChanged()
//            ) { isPlaying, isSeeking ->
//                isPlaying && !isSeeking
//            }.distinctUntilChanged()
//                .collectLatest { shouldUpdate ->
//                    if (shouldUpdate) {
//                        audioController.updateCurrentPositionFrequently()
//                    }
//                }
//        }

    fun onAction(action: PlaybackAction){
        when(action) {
            PlaybackAction.OnNextClick -> {
                audioController.skipToNext()
            }
            PlaybackAction.OnPlayPauseClick -> {
                audioController.playPauseToggle()
            }
            PlaybackAction.OnPreviousClick -> {
                audioController.seekToPrevious()
            }
            is PlaybackAction.ToggleQueueSheet -> {
                local.update { it.copy(isQueueSheetVisible = action.visible) }
            }
            PlaybackAction.ToggleShuffle -> {
                audioController.toggleShuffleMode()
            }
            is PlaybackAction.PlayFromList -> {

                audioController.playFromList(action.audios, action.index)
            }
            is PlaybackAction.PlayAudio -> {
                audioController.playMediaItem(action.audio)
            }
            PlaybackAction.RepeatToggle -> {
                audioController.toggleRepeatMode()
            }
            is PlaybackAction.SeekChange -> {
                local.update { it.copy(dragPositionMs = action.positionMs) }
            }
            is PlaybackAction.MoveMusicIndex -> {
                audioController.moveMusicIndex(currentIndex = action.from, newIndex = action.to)
            }
            is PlaybackAction.RemoveFromQueue -> {
                audioController.removeMusicFromQueue(action.index)
            }
            PlaybackAction.ClearQueue -> {
                audioController.clearQueue()
            }
            PlaybackAction.SeekFinished -> {
                local.value.dragPositionMs?.let { audioController.seekTo(position = it) }
                local.update { it.copy(dragPositionMs = null) }
            }

        }
    }
}