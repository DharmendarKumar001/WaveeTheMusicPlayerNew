package com.dharmendar.waveethemusicplayer.ui.screens.albumdetail

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.navigation.NavRoutes
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val homeRepository: HomeRepository
) : ViewModel() {

    var showSortDropDown by mutableStateOf(false)
        private set

    private var _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder: StateFlow<SortOrder> = _selectedSortOrder.asStateFlow()

    private val albumRoute = runCatching { savedStateHandle.toRoute<NavRoutes.AlbumDetail>() }.getOrNull()
    private val albumId = albumRoute?.albumId ?: ""

    private val _uiState = MutableStateFlow<AlbumDetailUiState>(AlbumDetailUiState.Loading)
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<AlbumDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadAlbumDetail()
    }

    fun onAction(action: AlbumDetailAction) {
        when (action) {
            is AlbumDetailAction.OnSongClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is AlbumDetailAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.ShowToast("Options for ${action.song.title}"))
                }
            }
            is AlbumDetailAction.OnPlayAllClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is AlbumDetailAction.OnShuffleClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is AlbumDetailAction.OnToggleFavoriteClick -> {
                val current = _uiState.value
                if (current is AlbumDetailUiState.Content) {
                    _uiState.value = current.copy(isFavorite = !current.isFavorite)
                }
            }
            is AlbumDetailAction.OnToggleLibraryClick -> {
                val current = _uiState.value
                if (current is AlbumDetailUiState.Content) {
                    _uiState.value = current.copy(isSavedToLibrary = !current.isSavedToLibrary)
                }
            }
            is AlbumDetailAction.OnBackClick -> {
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.NavigateBack)
                }
            }
            is AlbumDetailAction.OnMoreOptionsClick -> {
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.ShowToast("More options"))
                }
            }
            is AlbumDetailAction.OnProfileClick -> {
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.ShowToast("User Profile"))
                }
            }
            is AlbumDetailAction.OnSortClick -> {
                showSortDropDown = !showSortDropDown
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.ShowToast("Sort: Album Order"))
                }
            }
            is AlbumDetailAction.OnSortSelect->{
                _selectedSortOrder.update {
                    action.selectedSort
                }
            }
            is AlbumDetailAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(AlbumDetailEvent.NavigateTo("player"))
                }
            }
            is AlbumDetailAction.OnRetryClick -> {
                loadAlbumDetail()
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadAlbumDetail() {
        _uiState.value = AlbumDetailUiState.Loading
        viewModelScope.launch {
            try {
                _selectedSortOrder.collectLatest { selectedSort ->
                homeRepository.getAlbumById(albumId, selectedSort)
                    .flatMapLatest { album ->
                        val targetAlbumTitle = album?.title ?: albumId
                        homeRepository.getSongsByAlbum(targetAlbumTitle, selectedSort).map { songs ->
                            album to songs
                        }
                    }
                    .collect { (album, songs) ->
                        if (album == null && songs.isEmpty()) {
                            Log.d("AlbumDetailViewModel", "Empty List")
                            _uiState.value = AlbumDetailUiState.Empty
                        } else {
                            Log.d("AlbumDetailViewModel", "Audio Count ${songs.size}")
                            val albumUi = album?.toUi()
                                ?: com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi(
                                    id = albumId,
                                    title = album?.title ?: songs.firstOrNull()?.album ?: albumId,
                                    artist = album?.artist ?: songs.firstOrNull()?.artist
                                    ?: "Unknown Artist",
                                    year = "Local",
                                    trackCount = songs.size,
                                    artworkUri = album?.artworkUri
                                        ?: songs.firstOrNull()?.artworkUri?.toString()
                                )

                            val totalDurationMs = songs.sumOf { it.durationMs }
                            val totalMinutes = totalDurationMs / 1000 / 60
                            val hours = totalMinutes / 60
                            val mins = totalMinutes % 60
                            val formattedDuration =
                                if (hours > 0) "${hours} hr ${mins} min" else "${mins} min"

                            _uiState.value = AlbumDetailUiState.Content(
                                album = albumUi,
                                songs = songs,
                                isFavorite = false,
                                isSavedToLibrary = true,
                                totalDurationFormatted = formattedDuration
                            )
                        }
                    }
            }
            } catch (e: Exception) {
                _uiState.value = AlbumDetailUiState.Error(e.localizedMessage ?: "Failed to load album")
            }
        }
    }
}
