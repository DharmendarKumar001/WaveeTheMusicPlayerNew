package com.dharmendar.waveethemusicplayer.ui.screens.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QueueUiState())
    val uiState: StateFlow<QueueUiState> = _uiState.asStateFlow()

    private val _events = Channel<QueueEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadInitialQueue()
    }

    private fun loadInitialQueue() {
        viewModelScope.launch {
            val allSongs = homeRepository.getAllSongs().firstOrNull().orEmpty()
            if (allSongs.isNotEmpty()) {
                val upNext = if (allSongs.size > 1) allSongs.drop(1) else allSongs
                _uiState.update { current ->
                    if (current.upNextSongs.isEmpty()) {
                        current.copy(upNextSongs = upNext)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun syncQueueFromPlayback(queue: List<Audio>, currentSongId: Long?) {
        if (queue.isNotEmpty()) {
            val upNext = if (currentSongId != null) {
                val currentIndex = queue.indexOfFirst { it.id == currentSongId }
                if (currentIndex >= 0 && currentIndex + 1 < queue.size) {
                    queue.subList(currentIndex + 1, queue.size)
                } else if (currentIndex >= 0) {
                    emptyList()
                } else {
                    queue
                }
            } else {
                queue
            }
            _uiState.update { it.copy(upNextSongs = upNext) }
        }
    }

    fun onAction(action: QueueAction) {
        when (action) {
            QueueAction.OnDismiss -> {
                viewModelScope.launch {
                    _events.send(QueueEvent.Dismiss)
                }
            }

            QueueAction.OnMoreOptions -> {
                viewModelScope.launch {
                    _events.send(QueueEvent.ShowToast("Queue options"))
                }
            }

            QueueAction.OnToggleFavorite -> {
                _uiState.update { it.copy(isFavorite = !it.isFavorite) }
            }

            is QueueAction.OnToggleAutoplay -> {
                _uiState.update { it.copy(isAutoplayEnabled = action.enabled) }
            }

            is QueueAction.OnMoveSong -> {
                val current = _uiState.value.upNextSongs.toMutableList()
                if (action.from in current.indices && action.to in current.indices) {
                    val item = current.removeAt(action.from)
                    current.add(action.to, item)
                    _uiState.update { it.copy(upNextSongs = current) }
                }
            }

            is QueueAction.OnRemoveSong -> {
                val current = _uiState.value.upNextSongs.toMutableList()
                if (action.index in current.indices) {
                    current.removeAt(action.index)
                    _uiState.update { it.copy(upNextSongs = current) }
                }
            }

            is QueueAction.OnPlaySongAt -> {
                // Handled in coordination with PlaybackViewModel
            }

            QueueAction.OnShuffleQueue -> {
                val current = _uiState.value.upNextSongs.shuffled()
                _uiState.update { it.copy(upNextSongs = current) }
            }

            QueueAction.OnClearQueue -> {
                _uiState.update { it.copy(upNextSongs = emptyList()) }
            }
        }
    }
}
