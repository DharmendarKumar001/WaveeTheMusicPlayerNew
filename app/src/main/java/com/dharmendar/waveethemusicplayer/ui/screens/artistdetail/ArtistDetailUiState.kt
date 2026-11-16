package com.dharmendar.waveethemusicplayer.ui.screens.artistdetail

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi

sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState

    @Immutable
    data class Content(
        val artist: ArtistUi,
        val popularSongs: List<SongUi>,
        val isFavorite: Boolean = false,
        val currentlyPlayingSong: SongUi? = null,
        val isPlaying: Boolean = false,
        val playbackProgress: Float = 0.35f
    ) : ArtistDetailUiState

    data object Empty : ArtistDetailUiState

    @Immutable
    data class Error(val message: String) : ArtistDetailUiState
}

sealed interface ArtistDetailAction {
    data class OnSongClick(val song: SongUi) : ArtistDetailAction
    data class OnSongOptionsClick(val song: SongUi) : ArtistDetailAction
    data object OnPlayAllClick : ArtistDetailAction
    data object OnShuffleClick : ArtistDetailAction
    data object OnToggleFavoriteClick : ArtistDetailAction
    data object OnBackClick : ArtistDetailAction
    data object OnMoreOptionsClick : ArtistDetailAction
    data object OnFilterPopularClick : ArtistDetailAction
    data object OnMiniPlayerPlayPauseClick : ArtistDetailAction
    data object OnMiniPlayerPreviousClick : ArtistDetailAction
    data object OnMiniPlayerNextClick : ArtistDetailAction
    data object OnMiniPlayerQueueClick : ArtistDetailAction
    data object OnMiniPlayerClick : ArtistDetailAction
    data object OnRetryClick : ArtistDetailAction
}

sealed interface ArtistDetailEvent {
    data class ShowToast(val message: String) : ArtistDetailEvent
    data object NavigateBack : ArtistDetailEvent
    data class NavigateTo(val route: String) : ArtistDetailEvent
}
