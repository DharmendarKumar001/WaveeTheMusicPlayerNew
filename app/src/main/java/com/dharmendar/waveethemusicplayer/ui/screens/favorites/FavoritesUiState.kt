package com.dharmendar.waveethemusicplayer.ui.screens.favorites

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState

    @Immutable
    data class Content(
        val favoriteSongs: List<SongUi>,
        val likedSongsCount: Int = 54,
        val totalDurationFormatted: String = "4h 12m",
        val offlineStorageSizeFormatted: String = "1.4 GB",
        val currentlyPlayingSong: SongUi? = null,
        val isPlaying: Boolean = false,
        val playbackProgress: Float = 0.35f,
        val sortOrder: String = "Recent"
    ) : FavoritesUiState

    data object Empty : FavoritesUiState

    @Immutable
    data class Error(val message: String) : FavoritesUiState
}

sealed interface FavoritesAction {
    data class OnSongClick(val song: SongUi) : FavoritesAction
    data class OnSongOptionsClick(val song: SongUi) : FavoritesAction
    data object OnPlayAllClick : FavoritesAction
    data object OnShuffleClick : FavoritesAction
    data object OnSortClick : FavoritesAction
    data object OnOfflineStorageCardClick : FavoritesAction
    data object OnSearchClick : FavoritesAction
    data object OnSettingsClick : FavoritesAction
    data class OnCategoryTabClick(val index: Int) : FavoritesAction
    data object OnMiniPlayerPlayPauseClick : FavoritesAction
    data object OnMiniPlayerPreviousClick : FavoritesAction
    data object OnMiniPlayerNextClick : FavoritesAction
    data object OnMiniPlayerQueueClick : FavoritesAction
    data object OnMiniPlayerClick : FavoritesAction
    data object OnRetryClick : FavoritesAction
}

sealed interface FavoritesEvent {
    data class ShowToast(val message: String) : FavoritesEvent
    data class NavigateTo(val route: String) : FavoritesEvent
}
