package com.dharmendar.waveethemusicplayer.ui.screens.artists

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi

sealed interface ArtistsUiState {
    data object Loading : ArtistsUiState

    @Immutable
    data class Content(
        val artists: List<ArtistUi>,
        val totalArtistCount: Int = 114,
        val sortOrder: String = "Name (A–Z)"
    ) : ArtistsUiState

    data object Empty : ArtistsUiState

    @Immutable
    data class Error(val message: String) : ArtistsUiState
}

sealed interface ArtistsAction {
    data class OnArtistClick(val artist: ArtistUi) : ArtistsAction
    data object OnSortClick : ArtistsAction
    data class OnSortSelect(val selectedSortOrder: SortOrder) : ArtistsAction
    data object OnRescanClick : ArtistsAction
    data object OnSearchClick : ArtistsAction
    data object OnSettingsClick : ArtistsAction
    data class OnCategoryTabClick(val index: Int) : ArtistsAction
    data object OnMiniPlayerClick : ArtistsAction
    data object OnRetryClick : ArtistsAction
}

sealed interface ArtistsEvent {
    data class ShowToast(val message: String) : ArtistsEvent
    data class NavigateTo(val route: String) : ArtistsEvent
    data class NavigateToArtistDetail(val artistId: String) : ArtistsEvent
}
