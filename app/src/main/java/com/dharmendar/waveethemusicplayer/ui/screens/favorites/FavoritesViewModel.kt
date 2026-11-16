package com.dharmendar.waveethemusicplayer.ui.screens.favorites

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
class FavoritesViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private val _events = Channel<FavoritesEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadFavorites()
    }

    fun onAction(action: FavoritesAction) {
        when (action) {
            is FavoritesAction.OnSongClick -> {
                updatePlayback(action.song)
            }
            is FavoritesAction.OnPlayAllClick -> {
                val current = _uiState.value
                if (current is FavoritesUiState.Content && current.favoriteSongs.isNotEmpty()) {
                    updatePlayback(current.favoriteSongs.first())
                }
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Playing all favorite songs"))
                }
            }
            is FavoritesAction.OnShuffleClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Shuffling favorites"))
                }
            }
            is FavoritesAction.OnSortClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Sort favorites: Recent"))
                }
            }
            is FavoritesAction.OnOfflineStorageCardClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Offline Storage: 1.4 GB ready"))
                }
            }
            is FavoritesAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Options for ${action.song.title}"))
                }
            }
            is FavoritesAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is FavoritesUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is FavoritesAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to MediaController
            }
            is FavoritesAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to MediaController
            }
            is FavoritesAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.NavigateTo("queue"))
                }
            }
            is FavoritesAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.NavigateTo("player"))
                }
            }
            is FavoritesAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.NavigateTo("search"))
                }
            }
            is FavoritesAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.NavigateTo("settings"))
                }
            }
            is FavoritesAction.OnRetryClick -> {
                loadFavorites()
            }
            is FavoritesAction.OnCategoryTabClick -> {
                // Tab switching handled in navigation
            }
        }
    }

    private fun loadFavorites() {
        _uiState.value = FavoritesUiState.Loading
        viewModelScope.launch {
            try {
                homeRepository.getAllSongs().collect { allSongs ->
                    val favorites = allSongs.filter { it.isFavorite }
                    if (favorites.isEmpty()) {
                        _uiState.value = FavoritesUiState.Empty
                    } else {
                        val activeSong = favorites.firstOrNull()?.toUi(isPlaying = true)
                        _uiState.value = FavoritesUiState.Content(
                            favoriteSongs = favorites.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            likedSongsCount = 54,
                            totalDurationFormatted = "4h 12m",
                            offlineStorageSizeFormatted = "1.4 GB",
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f,
                            sortOrder = "Recent"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = FavoritesUiState.Error(e.localizedMessage ?: "Failed to load favorites")
            }
        }
    }

    private fun updatePlayback(song: SongUi) {
        val current = _uiState.value
        if (current is FavoritesUiState.Content) {
            _uiState.value = current.copy(
                currentlyPlayingSong = song.copy(isPlaying = true),
                isPlaying = true,
                favoriteSongs = current.favoriteSongs.map { it.copy(isPlaying = it.id == song.id) }
            )
        }
    }
}
