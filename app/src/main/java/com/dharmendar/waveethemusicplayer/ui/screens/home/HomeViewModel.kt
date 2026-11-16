package com.dharmendar.waveethemusicplayer.ui.screens.home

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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadHomeData()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.OnSongClick -> {
                updatePlaybackState(action.song)
            }
            is HomeAction.OnPlaySongClick -> {
                updatePlaybackState(action.song)
            }
            is HomeAction.OnFavoriteClick -> {
                toggleFavorite(action.song)
            }
            is HomeAction.OnCategoryTabClick -> {
                val current = _uiState.value
                if (current is HomeUiState.Content) {
                    _uiState.value = current.copy(selectedCategoryIndex = action.index)
                }
            }
            is HomeAction.OnMiniPlayerPlayPauseClick -> {
                val current = _uiState.value
                if (current is HomeUiState.Content) {
                    _uiState.value = current.copy(isPlaying = !current.isPlaying)
                }
            }
            is HomeAction.OnRetryClick -> {
                loadHomeData()
            }
            is HomeAction.OnSeeAllClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.ShowToast("See All: ${action.sectionTitle}"))
                }
            }
            is HomeAction.OnFilterClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.ShowToast("Filter clicked"))
                }
            }
            is HomeAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.NavigateTo("search"))
                }
            }
            is HomeAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.NavigateTo("settings"))
                }
            }
            is HomeAction.OnMiniPlayerPreviousClick -> {
                // TODO: Wire to MediaController
            }
            is HomeAction.OnMiniPlayerNextClick -> {
                // TODO: Wire to MediaController
            }
            is HomeAction.OnMiniPlayerQueueClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.NavigateTo("queue"))
                }
            }
            is HomeAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.NavigateTo("player"))
                }
            }
            is HomeAction.OnSongOptionsClick -> {
                // Options menu click
            }
        }
    }

    private fun loadHomeData() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                combine(
                    homeRepository.getLastAddedSongs(),
                    homeRepository.getFavoriteSongs(),
                    homeRepository.getMostPlayedSongs(),
                    homeRepository.getRecentlyPlayedSongs()
                ) { lastAdded, favorites, mostPlayed, recentlyPlayed ->
                    if (lastAdded.isEmpty() && favorites.isEmpty() && recentlyPlayed.isEmpty()) {
                        HomeUiState.Empty
                    } else {
                        val activeSong = recentlyPlayed.firstOrNull()?.toUi(isPlaying = true)
                        HomeUiState.Content(
                            lastAdded = lastAdded.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            favorites = favorites.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            mostPlayed = mostPlayed.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            recentlyPlayed = recentlyPlayed.map { it.toUi(isPlaying = it.id == activeSong?.id) },
                            currentlyPlayingSong = activeSong,
                            isPlaying = true,
                            playbackProgress = 0.35f,
                            selectedCategoryIndex = 0
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    private fun updatePlaybackState(song: SongUi) {
        val current = _uiState.value
        if (current is HomeUiState.Content) {
            _uiState.value = current.copy(
                currentlyPlayingSong = song.copy(isPlaying = true),
                isPlaying = true,
                recentlyPlayed = current.recentlyPlayed.map { it.copy(isPlaying = it.id == song.id) },
                lastAdded = current.lastAdded.map { it.copy(isPlaying = it.id == song.id) },
                favorites = current.favorites.map { it.copy(isPlaying = it.id == song.id) },
                mostPlayed = current.mostPlayed.map { it.copy(isPlaying = it.id == song.id) }
            )
        }
    }

    private fun toggleFavorite(song: SongUi) {
        val current = _uiState.value
        if (current is HomeUiState.Content) {
            val updatedFavorites = current.favorites.map {
                if (it.id == song.id) it.copy(isFavorite = !it.isFavorite) else it
            }
            _uiState.value = current.copy(favorites = updatedFavorites)
        }
    }
}
