package com.dharmendar.waveethemusicplayer.ui.screens.artists

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi

sealed interface ArtistsUiState {
    data object Loading : ArtistsUiState

    @Immutable
    data class Content(
        val artists: List<ArtistUi>,
        val totalArtistCount: Int = 114,
        val sortOrder: String = "Name (A–Z)",
        val currentlyPlayingSong: SongUi? = null,
        val isPlaying: Boolean = false,
        val playbackProgress: Float = 0.35f
    ) : ArtistsUiState

    data object Empty : ArtistsUiState

    @Immutable
    data class Error(val message: String) : ArtistsUiState
}

sealed interface ArtistsAction {
    data class OnArtistClick(val artist: ArtistUi) : ArtistsAction
    data object OnSortClick : ArtistsAction
    data object OnRescanClick : ArtistsAction
    data object OnSearchClick : ArtistsAction
    data object OnSettingsClick : ArtistsAction
    data class OnCategoryTabClick(val index: Int) : ArtistsAction
    data object OnMiniPlayerPlayPauseClick : ArtistsAction
    data object OnMiniPlayerPreviousClick : ArtistsAction
    data object OnMiniPlayerNextClick : ArtistsAction
    data object OnMiniPlayerQueueClick : ArtistsAction
    data object OnMiniPlayerClick : ArtistsAction
    data object OnRetryClick : ArtistsAction
}

sealed interface ArtistsEvent {
    data class ShowToast(val message: String) : ArtistsEvent
    data class NavigateTo(val route: String) : ArtistsEvent
    data class NavigateToArtistDetail(val artistId: String) : ArtistsEvent
}
