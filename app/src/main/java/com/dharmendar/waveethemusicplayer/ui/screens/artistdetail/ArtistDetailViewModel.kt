package com.dharmendar.waveethemusicplayer.ui.screens.artistdetail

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
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArtistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val homeRepository: HomeRepository
) : ViewModel() {

    var showSortDropDown by mutableStateOf(false)
        private set

    private var _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder: StateFlow<SortOrder> = _selectedSortOrder.asStateFlow()

    private val artistRoute = runCatching { savedStateHandle.toRoute<NavRoutes.ArtistDetail>() }.getOrNull()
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
                // Handled in screen via PlaybackViewModel
            }
            is ArtistDetailAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Options for ${action.song.title}"))
                }
            }
            is ArtistDetailAction.OnPlayAllClick -> {
                // Handled in screen via PlaybackViewModel
            }
            is ArtistDetailAction.OnShuffleClick -> {
                // Handled in screen via PlaybackViewModel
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
            is ArtistDetailAction.OnSortClick -> {

                showSortDropDown = !showSortDropDown
                viewModelScope.launch {
                    _events.send(ArtistDetailEvent.ShowToast("Filter: Popular"))
                }
            }
            is ArtistDetailAction.OnSortSelect->{
                _selectedSortOrder.update {
                    action.selectedSort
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
                _selectedSortOrder.collectLatest { selectedSort ->
                    combine(
                        homeRepository.getArtistById(artistId, selectedSort),
                        homeRepository.getSongsByArtist(artistId, selectedSort)
                    ) { artist, songs ->
                        if (artist == null) {
                            ArtistDetailUiState.Empty
                        } else {
                            ArtistDetailUiState.Content(
                                artist = artist.toUi(),
                                popularSongs = songs,
                                isFavorite = false
                            )
                        }
                    }.collect { state ->
                        _uiState.value = state
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ArtistDetailUiState.Error(e.localizedMessage ?: "Failed to load artist")
            }
        }
    }
}
