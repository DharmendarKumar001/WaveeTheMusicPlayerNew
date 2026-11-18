package com.dharmendar.waveethemusicplayer.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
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
            is HomeAction.OnCategoryTabClick -> {
                val current = _uiState.value
                if (current is HomeUiState.Content) {
                    _uiState.value = current.copy(selectedCategoryIndex = action.index)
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
            is HomeAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(HomeEvent.NavigateTo("player"))
                }
            }
            is HomeAction.OnSongClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is HomeAction.OnPlaySongClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is HomeAction.OnFavoriteClick -> {
                // TODO: Wire to FavouriteRepository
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
                        HomeUiState.Content(
                            lastAdded = lastAdded,
                            favorites = favorites,
                            mostPlayed = mostPlayed,
                            recentlyPlayed = recentlyPlayed,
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
}
