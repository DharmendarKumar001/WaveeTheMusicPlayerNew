package com.dharmendar.waveethemusicplayer.ui.screens.artists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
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
class ArtistsViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtistsUiState>(ArtistsUiState.Loading)
    val uiState: StateFlow<ArtistsUiState> = _uiState.asStateFlow()

    private val _events = Channel<ArtistsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadArtists()
    }

    fun onAction(action: ArtistsAction) {
        when (action) {
            is ArtistsAction.OnArtistClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.NavigateToArtistDetail(action.artist.id))
                }
            }
            is ArtistsAction.OnSortClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.ShowToast("Sort Artists"))
                }
            }
            is ArtistsAction.OnRescanClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.ShowToast("Rescanning local audio folders"))
                }
                loadArtists()
            }
            is ArtistsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.NavigateTo("search"))
                }
            }
            is ArtistsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.NavigateTo("settings"))
                }
            }
            is ArtistsAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is ArtistsUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is ArtistsAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to MediaController
            }
            is ArtistsAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to MediaController
            }
            is ArtistsAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.NavigateTo("queue"))
                }
            }
            is ArtistsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(ArtistsEvent.NavigateTo("player"))
                }
            }
            is ArtistsAction.OnRetryClick -> {
                loadArtists()
            }
            is ArtistsAction.OnCategoryTabClick -> {
                // Handled in navigation
            }
        }
    }

    private fun loadArtists() {
        _uiState.value = ArtistsUiState.Loading
        viewModelScope.launch {
            try {
                combine(
                    homeRepository.getArtists(),
                    homeRepository.getRecentlyPlayedSongs()
                ) { artists, songs ->
                    if (artists.isEmpty()) {
                        ArtistsUiState.Empty
                    } else {
                        val activeSong = songs.firstOrNull()?.toUi(isPlaying = true)
                        ArtistsUiState.Content(
                            artists = artists.map { it.toUi() },
                            totalArtistCount = 114,
                            sortOrder = "Name (A–Z)",
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = ArtistsUiState.Error(e.localizedMessage ?: "Failed to load artists")
            }
        }
    }
}
