package com.dharmendar.waveethemusicplayer.ui.screens.addsongs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.domain.repository.PlaylistRepository
import com.dharmendar.waveethemusicplayer.ui.navigation.NavRoutes
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.toPlaylistDetailUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddSongsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val addSongsRoute =
        runCatching { savedStateHandle.toRoute<NavRoutes.AddSongs>() }.getOrNull()
    private val playlistId = addSongsRoute?.playlistId ?: 0

    private val _uiState = MutableStateFlow<AddSongsUiState>(AddSongsUiState.Loading)
    val uiState: StateFlow<AddSongsUiState> = _uiState.asStateFlow()

    private val _events = Channel<AddSongsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var allDeviceSongs: List<Audio> = emptyList()
    private var recentlyAddedSongs: List<Audio> = emptyList()
    private var favoriteSongs: List<Audio> = emptyList()

    init {
        loadData()
    }

    fun onAction(action: AddSongsAction) {
        when (action) {
            is AddSongsAction.OnSearchQueryChange -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content) {
                    val filtered = applyFilterAndSearch(
                        allSongs = current.allSongs,
                        filter = current.selectedFilter,
                        query = action.query
                    )
                    _uiState.value = current.copy(
                        searchQuery = action.query,
                        filteredSongs = filtered
                    )
                }
            }

            is AddSongsAction.OnClearSearch -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content) {
                    val filtered = applyFilterAndSearch(
                        allSongs = current.allSongs,
                        filter = current.selectedFilter,
                        query = ""
                    )
                    _uiState.value = current.copy(
                        searchQuery = "",
                        filteredSongs = filtered
                    )
                }
            }

            is AddSongsAction.OnFilterSelect -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content) {
                    val filtered = applyFilterAndSearch(
                        allSongs = current.allSongs,
                        filter = action.filter,
                        query = current.searchQuery
                    )
                    _uiState.value = current.copy(
                        selectedFilter = action.filter,
                        filteredSongs = filtered
                    )
                }
            }

            is AddSongsAction.OnToggleSongSelection -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content) {
                    if (current.existingSongIds.contains(action.song.id)) {
                        viewModelScope.launch {
                            _events.send(AddSongsEvent.ShowToast("Song already in playlist"))
                        }
                        return
                    }

                    val updatedSelection = if (current.selectedSongIds.contains(action.song.id)) {
                        current.selectedSongIds - action.song.id
                    } else {
                        current.selectedSongIds + action.song.id
                    }
                    _uiState.value = current.copy(selectedSongIds = updatedSelection)
                }
            }

            is AddSongsAction.OnClearSelection -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content) {
                    _uiState.value = current.copy(selectedSongIds = emptySet())
                }
            }

            is AddSongsAction.OnAddSelectedSongs -> {
                val current = _uiState.value
                if (current is AddSongsUiState.Content && current.selectedSongIds.isNotEmpty()) {
                    val songsToAdd = current.allSongs.filter { current.selectedSongIds.contains(it.id) }
                    val playlistTitle = current.playlist?.title ?: "Playlist"
                    viewModelScope.launch {
                        playlistRepository.insertSongsToPlaylist(playlistId, playlistTitle, songsToAdd)
                        _events.send(
                            AddSongsEvent.SongsAdded(
                                count = songsToAdd.size,
                                songIds = songsToAdd.map { it.id },
                                message = "${songsToAdd.size} songs added to playlist"
                            )
                        )
                        _events.send(AddSongsEvent.Dismiss)
                    }
                }
            }

            is AddSongsAction.OnAlphabetLetterClick -> {
                // Handled in screen scrolling to header
            }

            is AddSongsAction.OnScanAudioClick -> {
                viewModelScope.launch {
                    _events.send(AddSongsEvent.ShowToast("Scanning audio library..."))
                    loadData()
                }
            }

            is AddSongsAction.OnSelectStorageFolderClick -> {
                viewModelScope.launch {
                    _events.send(AddSongsEvent.ShowToast("Select storage folder"))
                }
            }

            is AddSongsAction.OnDismiss -> {
                viewModelScope.launch {
                    _events.send(AddSongsEvent.Dismiss)
                }
            }

            is AddSongsAction.OnProfileClick -> {
                viewModelScope.launch {
                    _events.send(AddSongsEvent.ShowToast("Profile"))
                }
            }
        }
    }

    private fun loadData() {
        _uiState.value = AddSongsUiState.Loading
        viewModelScope.launch {
            try {
                // Load playlist detail
                val playlistResult = playlistRepository.getPlaylistById(playlistId)
                val playlist = (playlistResult as? Result.Success)?.data
                val existingIds = playlist?.list?.map { it.id }?.toSet().orEmpty()

                // Load device songs
                allDeviceSongs = homeRepository.getAllSongs().firstOrNull().orEmpty()
                recentlyAddedSongs = homeRepository.getLastAddedSongs().firstOrNull().orEmpty()
                favoriteSongs = homeRepository.getFavoriteSongs().firstOrNull().orEmpty()

                if (allDeviceSongs.isEmpty()) {
                    _uiState.value = AddSongsUiState.Content(
                        playlist = playlist?.toPlaylistDetailUi(),
                        allSongs = emptyList(),
                        filteredSongs = emptyList(),
                        existingSongIds = existingIds,
                        selectedSongIds = emptySet(),
                        isEmptyDevice = true
                    )
                } else {
                    _uiState.value = AddSongsUiState.Content(
                        playlist = playlist?.toPlaylistDetailUi(),
                        allSongs = allDeviceSongs,
                        filteredSongs = allDeviceSongs,
                        existingSongIds = existingIds,
                        selectedSongIds = emptySet(),
                        isEmptyDevice = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AddSongsUiState.Error(e.localizedMessage ?: "Failed to load songs")
            }
        }
    }

    private fun applyFilterAndSearch(
        allSongs: List<Audio>,
        filter: AddSongsFilter,
        query: String
    ): List<Audio> {
        val baseList = when (filter) {
            AddSongsFilter.ALL_TRACKS -> allSongs
            AddSongsFilter.RECENTLY_ADDED -> if (recentlyAddedSongs.isNotEmpty()) recentlyAddedSongs else allSongs
            AddSongsFilter.FAVORITES -> if (favoriteSongs.isNotEmpty()) favoriteSongs else allSongs
            AddSongsFilter.ALBUMS -> allSongs.sortedBy { it.album.lowercase() }
            AddSongsFilter.ARTISTS -> allSongs.sortedBy { it.artist.lowercase() }
            AddSongsFilter.DOWNLOADS -> allSongs
        }

        return if (query.isBlank()) {
            baseList
        } else {
            val q = query.trim().lowercase()
            baseList.filter {
                it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q)
            }
        }
    }
}
