package com.dharmendar.waveethemusicplayer.ui.screens.artists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
                homeRepository.getArtists().collect { artists ->
                    if (artists.isEmpty()) {
                        _uiState.value = ArtistsUiState.Empty
                    } else {
                        _uiState.value = ArtistsUiState.Content(
                            artists = artists.map { it.toUi() },
                            totalArtistCount = artists.size,
                            sortOrder = "Name (A–Z)"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ArtistsUiState.Error(e.localizedMessage ?: "Failed to load artists")
            }
        }
    }
}
