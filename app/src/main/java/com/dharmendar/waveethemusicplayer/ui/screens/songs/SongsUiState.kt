package com.dharmendar.waveethemusicplayer.ui.screens.songs

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi

sealed interface SongsUiState {
    data object Loading : SongsUiState

    @Immutable
    data class Content(
        val songs: List<SongUi>,
        val totalSongCount: Int = 248,
        val totalStorageSize: String = "18.4 GB",
        val currentlyPlayingSong: SongUi? = null,
        val isPlaying: Boolean = false,
        val playbackProgress: Float = 0.35f,
        val sortOrder: String = "Name (A–Z)"
    ) : SongsUiState

    data object Empty : SongsUiState

    @Immutable
    data class Error(val message: String) : SongsUiState
}

sealed interface SongsAction {
    data class OnSongClick(val song: SongUi) : SongsAction
    data class OnSongOptionsClick(val song: SongUi) : SongsAction
    data object OnShuffleAllClick : SongsAction
    data object OnSortClick : SongsAction
    data object OnFilterClick : SongsAction
    data object OnRescanClick : SongsAction
    data object OnSearchClick : SongsAction
    data object OnSettingsClick : SongsAction
    data class OnCategoryTabClick(val index: Int) : SongsAction
    data object OnMiniPlayerPlayPauseClick : SongsAction
    data object OnMiniPlayerPreviousClick : SongsAction
    data object OnMiniPlayerNextClick : SongsAction
    data object OnMiniPlayerQueueClick : SongsAction
    data object OnMiniPlayerClick : SongsAction
    data object OnStorageCardClick : SongsAction
    data object OnRetryClick : SongsAction
}

sealed interface SongsEvent {
    data class ShowToast(val message: String) : SongsEvent
    data class NavigateTo(val route: String) : SongsEvent
}
