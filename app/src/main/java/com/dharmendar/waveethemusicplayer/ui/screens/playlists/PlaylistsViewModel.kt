package com.dharmendar.waveethemusicplayer.ui.screens.playlists

import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.domain.repository.PlaylistRepository
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsEvent.*
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {

    var showSortDropDown by mutableStateOf(false)
        private set

    private var _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder: StateFlow<SortOrder> = _selectedSortOrder.asStateFlow()

    var showCreatePlaylist by mutableStateOf(false)
        private set

    var newPlaylistValue by mutableStateOf("")
        private set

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
                    _events.send(NavigateToPlaylistDetail(playlistId = action.playlist.id.toInt()))
                }
            }

            is PlaylistsAction.OnPlayPlaylistClick -> {
                viewModelScope.launch {
                    _events.send(ShowToast("Playing ${action.playlist.title}"))
                }
            }

            is PlaylistsAction.OnPlaylistOptionsClick -> {
                viewModelScope.launch {
                    _events.send(ShowToast("Options for ${action.playlist.title}"))
                }
            }

            is PlaylistsAction.OnCreateNewPlaylistClick -> {
                viewModelScope.launch {
                    playlistRepository.insertPlaylist(action.playlistName)
                    _events.send(ShowToast("Create New Playlist"))
                }
                showHideCreatePlaylist()
            }

            is PlaylistsAction.OnSortClick -> {
                viewModelScope.launch {
                    showSortDropDown = !showSortDropDown
                    _events.send(ShowToast("Sort Playlists"))
                }
            }

            is PlaylistsAction.OnSortOrderSelect -> {
                _selectedSortOrder.update {
                    action.selectSortOrder
                }
            }

            is PlaylistsAction.OnFolderAutoSyncClick -> {
                viewModelScope.launch {
                    _events.send(ShowToast("Folder Auto-Sync settings"))
                }
            }

            is PlaylistsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(NavigateTo("search"))
                }
            }

            is PlaylistsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(NavigateTo("settings"))
                }
            }

            is PlaylistsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(NavigateTo("player"))
                }
            }

            is PlaylistsAction.OnRetryClick -> {
                loadPlaylists()
            }

            is PlaylistsAction.OnCategoryTabClick -> {
                // Handled in navigation
            }

            is PlaylistsAction.OnPlaylistNewValue -> {
                newPlaylistValue = action.playlistName
            }

            PlaylistsAction.ShowHideCreatePlaylistDialog -> {
                showHideCreatePlaylist()
            }
        }
    }

    fun showHideCreatePlaylist() {
        showCreatePlaylist = !showCreatePlaylist
    }

    private fun loadPlaylists() {
        _uiState.value = PlaylistsUiState.Loading
        viewModelScope.launch {
            try {
                _selectedSortOrder.collectLatest { sortOrder ->
                playlistRepository.observePlaylists(sortOrder)
                    .collectLatest { playlists ->
                        Log.d("PlaylistViewModel", "${playlists.size}")
                        if (playlists.isEmpty()) {
                            _uiState.value = PlaylistsUiState.Empty
                            Log.d("PlaylistViewModel", "Empty")
                        } else {
                            Log.d("PlaylistViewModelSuccess", playlists[0].title)


                            _uiState.value = PlaylistsUiState.Content(
                                playlists = playlists.map { it.toUi() },
                                totalPlaylistCount = playlists.size,
                                syncErrorsCount = 0
                            )
                        }
                    }
            }
            } catch (e: Exception) {
                _uiState.value =
                    PlaylistsUiState.Error(e.localizedMessage ?: "Failed to load playlists")
            }
        }
    }
}
