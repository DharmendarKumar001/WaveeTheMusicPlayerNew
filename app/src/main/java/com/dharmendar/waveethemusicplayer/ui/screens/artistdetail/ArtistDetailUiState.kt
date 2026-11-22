package com.dharmendar.waveethemusicplayer.ui.screens.artistdetail

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi

sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState

    @Immutable
    data class Content(
        val artist: ArtistUi,
        val popularSongs: List<Audio>,
        val isFavorite: Boolean = false
    ) : ArtistDetailUiState

    data object Empty : ArtistDetailUiState

    @Immutable
    data class Error(val message: String) : ArtistDetailUiState
}

sealed interface ArtistDetailAction {
    data class OnSongClick(val song: Audio) : ArtistDetailAction
    data class OnSongOptionsClick(val song: Audio) : ArtistDetailAction
    data object OnPlayAllClick : ArtistDetailAction
    data object OnShuffleClick : ArtistDetailAction
    data object OnToggleFavoriteClick : ArtistDetailAction
    data object OnBackClick : ArtistDetailAction
    data object OnMoreOptionsClick : ArtistDetailAction
    data object OnSortClick : ArtistDetailAction
    data class OnSortSelect(val selectedSort: SortOrder) : ArtistDetailAction
    data object OnMiniPlayerClick : ArtistDetailAction
    data object OnRetryClick : ArtistDetailAction
}

sealed interface ArtistDetailEvent {
    data class ShowToast(val message: String) : ArtistDetailEvent
    data object NavigateBack : ArtistDetailEvent
    data class NavigateTo(val route: String) : ArtistDetailEvent
}
