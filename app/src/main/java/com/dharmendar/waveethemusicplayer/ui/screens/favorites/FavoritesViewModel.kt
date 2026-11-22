package com.dharmendar.waveethemusicplayer.ui.screens.favorites

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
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
class FavoritesViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    var showSortDropDown by mutableStateOf(false)
        private set

    private var _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder: StateFlow<SortOrder> = _selectedSortOrder.asStateFlow()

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
                // Handled in screen via PlaybackViewModel
            }
            is FavoritesAction.OnPlayAllClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is FavoritesAction.OnShuffleClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is FavoritesAction.OnSortClick -> {
                showSortDropDown = !showSortDropDown
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Sort favorites: Recent"))
                }
            }
            is FavoritesAction.OnSortSelect -> {
                _selectedSortOrder.update {
                    action.selectedSort
                }
            }
            is FavoritesAction.OnOfflineStorageCardClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Offline Storage"))
                }
            }
            is FavoritesAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(FavoritesEvent.ShowToast("Options for ${action.song.title}"))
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
                _selectedSortOrder.collectLatest { selectedSort->
                    homeRepository.getAllSongs(selectedSort).collect { allSongs ->
                        val favorites = allSongs.filter { it.isFavorite }
                        if (favorites.isEmpty()) {
                            _uiState.value = FavoritesUiState.Empty
                        } else {
                            val totalDurationMs = favorites.sumOf { it.durationMs }
                            val totalMinutes = totalDurationMs / 1000 / 60
                            val hours = totalMinutes / 60
                            val mins = totalMinutes % 60
                            val formattedDuration =
                                if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

                            _uiState.value = FavoritesUiState.Content(
                                favoriteSongs = favorites,
                                likedSongsCount = favorites.size,
                                totalDurationFormatted = formattedDuration,
                                offlineStorageSizeFormatted = "Ready"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = FavoritesUiState.Error(e.localizedMessage ?: "Failed to load favorites")
            }
        }
    }
}
