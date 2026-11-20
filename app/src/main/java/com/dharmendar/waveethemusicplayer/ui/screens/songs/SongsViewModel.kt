package com.dharmendar.waveethemusicplayer.ui.screens.songs

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.AudioRepository
import com.dharmendar.waveethemusicplayer.ui.common.toMessage
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
class SongsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRepository: AudioRepository
) : ViewModel() {

    private val _selectedSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val selectedSortOrder = _selectedSortOrder.asStateFlow()

    private val _uiState = MutableStateFlow<SongsUiState>(SongsUiState.Loading)
    val uiState: StateFlow<SongsUiState> = _uiState.asStateFlow()

    private val _events = Channel<SongsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadSongs()
    }

    fun onAction(action: SongsAction) {
        when (action) {
            is SongsAction.OnSongClick -> {
                // Handled in screen via PlaybackViewModel
            }

            is SongsAction.OnShuffleAllClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Shuffling all songs"))
                }
            }

            is SongsAction.OnSortClick -> {
                viewModelScope.launch {
                    _selectedSortOrder.update {
                        action.selectedSort
                    }
                    _events.send(SongsEvent.ShowToast("Sort order ${action.selectedSort}"))
                }
            }

            is SongsAction.OnFilterClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Filter clicked"))
                }
            }

            is SongsAction.OnRescanClick -> {
                loadSongs()
            }

            is SongsAction.OnSongOptionsClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Options for ${action.song.title}"))
                }
            }

            is SongsAction.OnMiniPlayerClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("player"))
                }
            }

            is SongsAction.OnSearchClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("search"))
                }
            }

            is SongsAction.OnSettingsClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.NavigateTo("settings"))
                }
            }

            is SongsAction.OnStorageCardClick -> {
                viewModelScope.launch {
                    _events.send(SongsEvent.ShowToast("Device Storage"))
                }
            }

            is SongsAction.OnRetryClick -> {
                loadSongs()
            }

            is SongsAction.OnCategoryTabClick -> {
                // Handled in navigation
            }
        }
    }

    private fun loadSongs() {
        _uiState.value = SongsUiState.Loading
        viewModelScope.launch {
//            val latestSortOrder = selectedSortOrder.value
            _selectedSortOrder.collect { latestSortOrder ->
                audioRepository.getAllSongs(latestSortOrder).collect { result ->
                    when (result) {
                        is Result.Success -> {
                            val songs = result.data
                            if (songs.isEmpty()) {
                                _uiState.value = SongsUiState.Empty
                            } else {
                                _uiState.value = SongsUiState.Content(
                                    songs = songs,
                                    totalSongCount = songs.size,
//                                    totalStorageSize = "18.4 GB"
                                )
                            }
                        }

                        is Result.Error -> {
                            _uiState.value = SongsUiState.Error(result.error.toMessage(context))
                        }
                    }
                }
            }
        }
    }
}
