package com.dharmendar.waveethemusicplayer.ui.screens.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
            is PlaylistsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistsEvent.NavigateTo("player"))
                }
            }
            is PlaylistsAction.OnRetryClick -> {
                loadPlaylists()
            }
            is PlaylistsAction.OnCategoryTabClick -> {
                // Handled in navigation
            }
        }
    }

    private fun loadPlaylists() {
        _uiState.value = PlaylistsUiState.Loading
        viewModelScope.launch {
            try {
                homeRepository.getPlaylists().collect { playlists ->
                    if (playlists.isEmpty()) {
                        _uiState.value = PlaylistsUiState.Empty
                    } else {
                        _uiState.value = PlaylistsUiState.Content(
                            playlists = playlists.map { it.toUi() },
                            totalPlaylistCount = playlists.size,
                            sortOrder = "Recent",
                            syncErrorsCount = 0
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistsUiState.Error(e.localizedMessage ?: "Failed to load playlists")
            }
        }
    }
}
