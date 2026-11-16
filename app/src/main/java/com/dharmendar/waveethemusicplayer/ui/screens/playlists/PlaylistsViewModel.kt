package com.dharmendar.waveethemusicplayer.ui.screens.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.toUi
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlaylistsUiState>(PlaylistsUiState.Loading)
    val uiState: StateFlow<PlaylistsUiState> = _uiState.asStateFlow()

    private val _events = Channel<PlaylistsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadPlaylists()
    }

    fun onAction(action: PlaylistsAction) {
        when (action) {
            is PlaylistsAction.OnPlaylistClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Open playlist: ${action.playlist.title}"))
                }
            }
            is PlaylistsAction.OnPlayPlaylistClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Playing ${action.playlist.title}"))
                }
            }
            is PlaylistsAction.OnPlaylistOptionsClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Options for ${action.playlist.title}"))
                }
            }
            is PlaylistsAction.OnCreateNewPlaylistClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Create New Playlist"))
                }
            }
            is PlaylistsAction.OnSortClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Sort Playlists"))
                }
            }
            is PlaylistsAction.OnFolderAutoSyncClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.ShowToast("Folder Auto-Sync settings"))
                }
            }
            is PlaylistsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.NavigateTo("search"))
                }
            }
            is PlaylistsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.NavigateTo("settings"))
                }
            }
            is PlaylistsAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is PlaylistsUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is PlaylistsAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to MediaController
            }
            is PlaylistsAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to MediaController
            }
            is PlaylistsAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.NavigateTo("queue"))
                }
            }
            is PlaylistsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.NavigateTo("player"))
                }
            }
            is PlaylistsAction.OnRetryClick -> {
                loadPlaylists()
            }
            is PlaylistsAction.OnCategoryTabClick -> {
                // Tab switching handled in screen / nav
            }
        }
    }

    private fun loadPlaylists() {
        _uiState.value = PlaylistsUiState.Loading
        viewModelScope.launch {
            try {
                combine(
                    homeRepository.getPlaylists(),
                    homeRepository.getRecentlyPlayedSongs()
                ) { playlists, songs ->
                    if (playlists.isEmpty()) {
                        PlaylistsUiState.Empty
                    } else {
                        val activeSong = songs.firstOrNull()?.toUi(isPlaying = true)
                        PlaylistsUiState.Content(
                            playlists = playlists.map { it.toUi() },
                            totalPlaylistCount = 14,
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f,
                            sortOrder = "Recent",
                            syncErrorsCount = 12
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistsUiState.Error(e.localizedMessage ?: "Failed to load playlists")
            }
        }
    }
}
