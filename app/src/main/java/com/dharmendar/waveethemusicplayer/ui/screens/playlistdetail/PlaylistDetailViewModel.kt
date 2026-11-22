package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.domain.repository.PlaylistRepository
import com.dharmendar.waveethemusicplayer.ui.navigation.NavRoutes
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.toPlaylistDetailUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val homeRepository: HomeRepository
) : ViewModel() {

    var showSortDropDown by mutableStateOf(false)
        private set

    private var _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder: StateFlow<SortOrder> = _selectedSortOrder.asStateFlow()

    private val playlistRoute =
        runCatching { savedStateHandle.toRoute<NavRoutes.PlaylistDetail>() }.getOrNull()
    private val playlistId = playlistRoute?.playlistId ?: 0

    private val _uiState = MutableStateFlow<PlaylistDetailUiState>(PlaylistDetailUiState.Loading)
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<PlaylistDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadPlaylistDetail()
    }

    fun onAction(action: PlaylistDetailAction) {
        when (action) {
            is PlaylistDetailAction.OnSongClick -> {
                // Handled in screen via PlaybackViewModel
            }

            is PlaylistDetailAction.OnSongOptionsClick -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(selectedSongForOptions = action.song)
                }
            }

            is PlaylistDetailAction.OnDismissSongOptions -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(selectedSongForOptions = null)
                }
            }

            is PlaylistDetailAction.OnPlayAllClick -> {
                // Handled in screen via PlaybackViewModel
            }

            is PlaylistDetailAction.OnShuffleClick -> {
                // Handled in screen via PlaybackViewModel
            }

            is PlaylistDetailAction.OnToggleFavoriteClick -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(isFavorite = !current.isFavorite)
                }
            }

            is PlaylistDetailAction.OnBackClick -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content && current.isEditMode) {
                    _uiState.value = current.copy(isEditMode = false)
                } else {
                    viewModelScope.launch {
                        _events.send(PlaylistDetailEvent.NavigateBack)
                    }
                }
            }

            is PlaylistDetailAction.OnMoreOptionsClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("More options"))
                }
            }

            is PlaylistDetailAction.OnProfileClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("User Profile"))
                }
            }

            is PlaylistDetailAction.OnSortClick -> {
                showSortDropDown = !showSortDropDown
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Sort: Custom Order"))
                }
            }

            is PlaylistDetailAction.OnSortSelect->{
                _selectedSortOrder.update {
                    action.selectedSort
                }
            }

            is PlaylistDetailAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.NavigateTo("player"))
                }
            }

            is PlaylistDetailAction.OnRetryClick -> {
                loadPlaylistDetail()
            }

            // Edit Mode Actions
            is PlaylistDetailAction.OnEnterEditMode -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(
                        isEditMode = true,
                        editableTitle = current.playlist.title
                    )
                }
            }

            is PlaylistDetailAction.OnExitEditMode -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(isEditMode = false)
                }
            }

            is PlaylistDetailAction.OnPlaylistNameChange -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    _uiState.value = current.copy(editableTitle = action.newName)
                }
            }

            is PlaylistDetailAction.OnSavePlaylistName -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    val newName = current.editableTitle.trim()
                    if (newName.isNotBlank()) {
                        viewModelScope.launch {
                            playlistRepository.updatePlaylistName(playlistId, newName)
                            _uiState.value = current.copy(
                                isEditMode = false,
                                playlist = current.playlist.copy(title = newName)
                            )
                            _events.send(PlaylistDetailEvent.ShowToast("Playlist renamed to $newName"))
                        }
                    } else {
                        _uiState.value = current.copy(isEditMode = false)
                    }
                }
            }

            is PlaylistDetailAction.OnRemoveSongFromPlaylist -> {
                viewModelScope.launch {
                    playlistRepository.removeSongFromPlaylist(playlistId, action.song.id)
                    loadPlaylistDetail()
                    _events.send(PlaylistDetailEvent.ShowToast("Removed ${action.song.title}"))
                }
            }

            is PlaylistDetailAction.OnDeletePlaylistClick -> {
                viewModelScope.launch {
                    playlistRepository.deletePlaylist(playlistId)
                    _events.send(PlaylistDetailEvent.ShowToast("Playlist deleted"))
                    _events.send(PlaylistDetailEvent.NavigateBack)
                }
            }

            // Empty State Actions / Add Songs
            is PlaylistDetailAction.OnAddSongsClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.NavigateToAddSongs(playlistId))
                }
            }

            is PlaylistDetailAction.OnQuickAddSong -> {
                val current = _uiState.value
                if (current is PlaylistDetailUiState.Content) {
                    viewModelScope.launch {
                        playlistRepository.insertSongIntoPlaylist(
                            playlistId,
                            current.playlist.title,
                            action.song
                        )
                        loadPlaylistDetail()
                        _events.send(PlaylistDetailEvent.ShowToast("Added ${action.song.title} to playlist"))
                    }
                }
            }

            is PlaylistDetailAction.OnScanAudioClick -> {
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Scanning local audio..."))
                }
            }

            // Bottom Sheet Actions
            is PlaylistDetailAction.OnPlayNextClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Playing next: ${action.song.title}"))
                }
            }

            is PlaylistDetailAction.OnAddToQueueClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Added to queue: ${action.song.title}"))
                }
            }

            is PlaylistDetailAction.OnAddToOtherPlaylistClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Add to other playlist"))
                }
            }

            is PlaylistDetailAction.OnSongInfoClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Info: ${action.song.title}"))
                }
            }

            is PlaylistDetailAction.OnSetAsRingtoneClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Set as ringtone: ${action.song.title}"))
                }
            }

            is PlaylistDetailAction.OnShareSongClick -> {
                dismissOptionsSheet()
                viewModelScope.launch {
                    _events.send(PlaylistDetailEvent.ShowToast("Sharing ${action.song.title}"))
                }
            }
        }
    }

    private fun dismissOptionsSheet() {
        val current = _uiState.value
        if (current is PlaylistDetailUiState.Content) {
            _uiState.value = current.copy(selectedSongForOptions = null)
        }
    }

    private fun loadPlaylistDetail() {
        viewModelScope.launch {
            try {
                _selectedSortOrder.collectLatest { selectedSort ->
                when (val result = playlistRepository.getPlaylistById(playlistId, selectedSort)) {
                    is Result.Error -> {
                        _uiState.value = PlaylistDetailUiState.Error("Playlist not found")
                    }

                    is Result.Success -> {
                        val playlist = result.data
                        val songs = playlist.list
                        val totalMs = songs.sumOf { it.durationMs }
                        val totalMinutes = totalMs / 1000 / 60
                        val hours = totalMinutes / 60
                        val minutes = totalMinutes % 60
                        val durationFormatted = if (hours > 0) {
                            "$hours hr $minutes min"
                        } else {
                            "$minutes min"
                        }

                        // Fetch device songs for Quick Add
                        val allDeviceSongs = homeRepository.getAllSongs().firstOrNull().orEmpty()
                        val existingIds = songs.map { it.id }.toSet()
                        val quickAddSongs = allDeviceSongs
                            .filter { !existingIds.contains(it.id) }
                            .take(6)

                        val current = _uiState.value
                        val isEdit =
                            (current as? PlaylistDetailUiState.Content)?.isEditMode ?: false
                        val currentTitle =
                            (current as? PlaylistDetailUiState.Content)?.editableTitle
                                ?: playlist.title

                        _uiState.value = PlaylistDetailUiState.Content(
                            playlist = playlist.toPlaylistDetailUi(),
                            songs = songs,
                            isFavorite = playlist.isFavorite,
                            totalDurationFormatted = durationFormatted,
                            isEditMode = isEdit,
                            editableTitle = currentTitle,
                            quickAddSongs = quickAddSongs,
                            selectedSongForOptions = null
                        )
                    }
                }
            }
            } catch (e: Exception) {
                _uiState.value = PlaylistDetailUiState.Error(e.localizedMessage ?: "Failed to load playlist")
            }
        }
    }
}
