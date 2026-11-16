package com.dharmendar.waveethemusicplayer.ui.screens.artistdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.navigation.Screen
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.toUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.toUi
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
class ArtistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val artistRoute = runCatching { savedStateHandle.toRoute<Screen.ArtistDetail>() }.getOrNull()
    private val artistId = artistRoute?.artistId ?: "m83"

    private val _uiState = MutableStateFlow<ArtistDetailUiState>(ArtistDetailUiState.Loading)
    val uiState: StateFlow<ArtistDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<ArtistDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadArtistDetail()
    }

    fun onAction(action: ArtistDetailAction) {
        when (action) {
            is ArtistDetailAction.OnSongClick -> {
                updatePlayback(action.song)
            }
            is ArtistDetailAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Options for ${action.song.title}"))
                }
            }
            is ArtistDetailAction.OnPlayAllClick -> {
                val current = _uiState.value
                if (current is ArtistDetailUiState.Content && current.popularSongs.isNotEmpty()) {
                    updatePlayback(current.popularSongs.first())
                }
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Playing all songs"))
                }
            }
            is ArtistDetailAction.OnShuffleClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Shuffling artist songs"))
                }
            }
            is ArtistDetailAction.OnToggleFavoriteClick -> {
                val current = _uiState.value
                if (current is ArtistDetailUiState.Content) {
                    _uiState.value = current.copy(isFavorite = !current.isFavorite)
                }
            }
            is ArtistDetailAction.OnBackClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.NavigateBack)
                }
            }
            is ArtistDetailAction.OnMoreOptionsClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("More options"))
                }
            }
            is ArtistDetailAction.OnFilterPopularClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Filter: Popular"))
                }
            }
            is ArtistDetailAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is ArtistDetailUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is ArtistDetailAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to MediaController
            }
            is ArtistDetailAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to MediaController
            }
            is ArtistDetailAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.NavigateTo("queue"))
                }
            }
            is ArtistDetailAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.NavigateTo("player"))
                }
            }
            is ArtistDetailAction.OnRetryClick -> {
                loadArtistDetail()
            }
        }
    }

    private fun loadArtistDetail() {
        _uiState.value = ArtistDetailUiState.Loading
        viewModelScope.launch {
            try {
                combine(
                    homeRepository.getArtistById(artistId),
                    homeRepository.getSongsByArtist(artistId),
                    homeRepository.getRecentlyPlayedSongs()
                ) { artist, songs, recent ->
                    if (artist == null) {
                        ArtistDetailUiState.Empty
                    } else {
                        val activeSong = recent.firstOrNull()?.toUi(isPlaying = true)
                        ArtistDetailUiState.Content(
                            artist = artist.toUi(),
                            popularSongs = songs.mapIndexed { index, song ->
                                song.toUi(isPlaying = index == 0)
                            },
                            isFavorite = false,
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = ArtistDetailUiState.Error(e.localizedMessage ?: "Failed to load artist")
            }
        }
    }

    private fun updatePlayback(song: SongUi) {
        val current = _uiState.value
        if (current is ArtistDetailUiState.Content) {
            _uiState.value = current.copy(
                currentlyPlayingSong = song.copy(isPlaying = true),
                isPlaying = true,
                popularSongs = current.popularSongs.map { it.copy(isPlaying = it.id == song.id) }
            )
        }
    }
}
