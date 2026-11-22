package com.dharmendar.waveethemusicplayer.ui.screens.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.FavouriteRepository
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
class NowPlayingViewModel @Inject constructor(
    private val favouriteRepository: FavouriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NowPlayingUiState())
    val uiState: StateFlow<NowPlayingUiState> = _uiState.asStateFlow()

    private val _events = Channel<NowPlayingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var currentSongId: Long? = null

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favouriteRepository.observeFavoriteIds().collectLatest { favoriteIds ->
                val songId = currentSongId
                if (songId != null) {
                    _uiState.update { it.copy(isFavorite = songId in favoriteIds) }
                }
            }
        }
    }

    fun updateCurrentSong(songId: Long?, albumName: String?) {
        if (currentSongId != songId) {
            currentSongId = songId
            viewModelScope.launch {
                val isFav = songId != null && favouriteRepository.isFavorite(songId)
                _uiState.update { current ->
                    current.copy(
                        albumTitle = albumName?.takeIf { it.isNotBlank() } ?: current.albumTitle,
                        isFavorite = isFav
                    )
                }
            }
        }
    }

    fun onAction(action: NowPlayingAction) {
        when (action) {
            NowPlayingAction.OnCollapseClick -> {
                viewModelScope.launch {
                    _events.send(NowPlayingEvent.Collapse)
                }
            }

            NowPlayingAction.OnQueueClick -> {
                viewModelScope.launch {
                    _events.send(NowPlayingEvent.OpenQueue)
                }
            }

            NowPlayingAction.OnToggleFavorite -> {
                val songId = currentSongId ?: return
                viewModelScope.launch {
                    val currentlyFav = _uiState.value.isFavorite
                    if (currentlyFav) {
                        favouriteRepository.removeFavouriteItem(songId)
                        _uiState.update { it.copy(isFavorite = false) }
                        _events.send(NowPlayingEvent.ShowToast("Removed from favorites"))
                    } else {
                        favouriteRepository.insetFavouriteId(songId)
                        _uiState.update { it.copy(isFavorite = true) }
                        _events.send(NowPlayingEvent.ShowToast("Added to favorites"))
                    }
                }
            }
        }
    }
}
