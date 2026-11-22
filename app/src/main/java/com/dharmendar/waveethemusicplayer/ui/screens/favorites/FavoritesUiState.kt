package com.dharmendar.waveethemusicplayer.ui.screens.favorites

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState

    @Immutable
    data class Content(
        val favoriteSongs: List<Audio>,
        val likedSongsCount: Int = 0,
        val totalDurationFormatted: String = "0m",
        val offlineStorageSizeFormatted: String = "0 MB"
    ) : FavoritesUiState

    data object Empty : FavoritesUiState

    @Immutable
    data class Error(val message: String) : FavoritesUiState
}

sealed interface FavoritesAction {
    data class OnSongClick(val song: Audio) : FavoritesAction
    data class OnSongOptionsClick(val song: Audio) : FavoritesAction
    data object OnPlayAllClick : FavoritesAction
    data object OnShuffleClick : FavoritesAction
    data object OnSortClick : FavoritesAction
    data class OnSortSelect(val selectedSort: SortOrder) : FavoritesAction
    data object OnOfflineStorageCardClick : FavoritesAction
    data object OnSearchClick : FavoritesAction
    data object OnSettingsClick : FavoritesAction
    data class OnCategoryTabClick(val index: Int) : FavoritesAction
    data object OnMiniPlayerClick : FavoritesAction
    data object OnRetryClick : FavoritesAction
}

sealed interface FavoritesEvent {
    data class ShowToast(val message: String) : FavoritesEvent
    data class NavigateTo(val route: String) : FavoritesEvent
}
