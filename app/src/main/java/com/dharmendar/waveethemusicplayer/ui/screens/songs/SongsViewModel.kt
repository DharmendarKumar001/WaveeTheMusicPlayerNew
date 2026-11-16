package com.dharmendar.waveethemusicplayer.ui.screens.songs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SongsUiState>(SongsUiState.Loading)
    val uiState: StateFlow<SongsUiState> = _uiState.asStateFlow()

    private val _events = Channel<SongsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadSongs()
    }

    fun onAction(action: SongsAction) {
        when (action) {
            is SongsAction.OnSongClick -> {
                updatePlayback(action.song)
            }
            is SongsAction.OnShuffleAllClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Shuffling all songs"))
                }
            }
            is SongsAction.OnSortClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Sort order"))
                }
            }
            is SongsAction.OnFilterClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Filter clicked"))
                }
            }
            is SongsAction.OnRescanClick -> {
                loadSongs()
            }
            is SongsAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Options for ${action.song.title}"))
                }
            }
            is SongsAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is SongsUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is SongsAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to media player
            }
            is SongsAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to media player
            }
            is SongsAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("queue"))
                }
            }
            is SongsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("player"))
                }
            }
            is SongsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("search"))
                }
            }
            is SongsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("settings"))
                }
            }
            is SongsAction.OnStorageCardClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Device Storage (16.4 GB - 248 items)"))
                }
            }
            is SongsAction.OnRetryClick -> {
                loadSongs()
            }
            is SongsAction.OnCategoryTabClick -> {
                // Tab switching handled in screen / nav
            }
        }
    }

    private fun loadSongs() {
        _uiState.value = SongsUiState.Loading
        viewModelScope.launch {
            try {
                homeRepository.getAllSongs().collect { songs ->
                    if (songs.isEmpty()) {
                        _uiState.value = SongsUiState.Empty
                    } else {
                        val activeSong = songs.firstOrNull()?.toUi(isPlaying = true)
                        _uiState.value = SongsUiState.Content(
                            songs = songs.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            totalSongCount = 248,
                            totalStorageSize = "18.4 GB",
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = SongsUiState.Error(e.localizedMessage ?: "Failed to load songs")
            }
        }
    }

    private fun updatePlayback(song: SongUi) {
        val current = _uiState.value
        if (current is SongsUiState.Content) {
            _uiState.value = current.copy(
                currentlyPlayingSong = song.copy(isPlaying = true),
                isPlaying = true,
                songs = current.songs.map { it.copy(isPlaying = it.id == song.id) }
            )
        }
    }
}
