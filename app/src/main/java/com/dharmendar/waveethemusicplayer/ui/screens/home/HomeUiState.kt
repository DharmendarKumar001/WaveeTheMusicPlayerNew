package com.dharmendar.waveethemusicplayer.ui.screens.home

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi

sealed interface HomeUiState {
    data object Loading : HomeUiState

    @Immutable
    data class Content(
        val lastAdded: List<SongUi>,
        val favorites: List<SongUi>,
        val mostPlayed: List<SongUi>,
        val recentlyPlayed: List<SongUi>,
        val currentlyPlayingSong: SongUi? = null,
        val isPlaying: Boolean = false,
        val playbackProgress: Float = 0.35f,
        val selectedCategoryIndex: Int = 0
    ) : HomeUiState

    data object Empty : HomeUiState

    @Immutable
    data class Error(val message: String) : HomeUiState
}

sealed interface HomeAction {
    data class OnSongClick(val song: SongUi) : HomeAction
    data class OnPlaySongClick(val song: SongUi) : HomeAction
    data class OnFavoriteClick(val song: SongUi) : HomeAction
    data class OnSongOptionsClick(val song: SongUi) : HomeAction
    data class OnCategoryTabClick(val index: Int) : HomeAction
    data class OnSeeAllClick(val sectionTitle: String) : HomeAction
    data object OnFilterClick : HomeAction
    data object OnSearchClick : HomeAction
    data object OnSettingsClick : HomeAction
    data object OnMiniPlayerPlayPauseClick : HomeAction
    data object OnMiniPlayerPreviousClick : HomeAction
    data object OnMiniPlayerNextClick : HomeAction
    data object OnMiniPlayerQueueClick : HomeAction
    data object OnMiniPlayerClick : HomeAction
    data object OnRetryClick : HomeAction
}

sealed interface HomeEvent {
    data class ShowToast(val message: String) : HomeEvent
    data class NavigateTo(val route: String) : HomeEvent
}
