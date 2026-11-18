package com.dharmendar.waveethemusicplayer.ui.screens.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AlbumsUiState>(AlbumsUiState.Loading)
    val uiState: StateFlow<AlbumsUiState> = _uiState.asStateFlow()

    private val _events = Channel<AlbumsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadAlbums()
    }

    fun onAction(action: AlbumsAction) {
        when (action) {
            is AlbumsAction.OnAlbumClick -> {
                viewModelScope.launch {
                    _events.send(AlbumsEvent.NavigateToAlbumDetail(action.album.id))
                }
            }
            is AlbumsAction.OnSortClick -> {
                viewModelScope.launch {
                    _events.send(AlbumsEvent.ShowToast("Sort Albums: Name (A–Z)"))
                }
            }
            is AlbumsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(AlbumsEvent.NavigateTo("search"))
                }
            }
            is AlbumsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(AlbumsEvent.NavigateTo("settings"))
                }
            }
            is AlbumsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(AlbumsEvent.NavigateTo("player"))
                }
            }
            is AlbumsAction.OnRetryClick -> {
                loadAlbums()
            }
            is AlbumsAction.OnCategoryTabClick -> {
                // Handled in navigation
            }
        }
    }

    private fun loadAlbums() {
        _uiState.value = AlbumsUiState.Loading
        viewModelScope.launch {
            try {
                homeRepository.getAlbums().collect { albums ->
                    if (albums.isEmpty()) {
                        _uiState.value = AlbumsUiState.Empty
                    } else {
                        _uiState.value = AlbumsUiState.Content(
                            albums = albums.map { it.toUi() },
                            totalAlbumCount = albums.size,
                            sortOrder = "Name (A–Z)"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = AlbumsUiState.Error(e.localizedMessage ?: "Failed to load albums")
            }
        }
    }
}
