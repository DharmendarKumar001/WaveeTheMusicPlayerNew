package com.dharmendar.waveethemusicplayer.ui.screens.home

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio

sealed interface HomeUiState {
    data object Loading : HomeUiState

    @Immutable
    data class Content(
        val lastAdded: List<Audio>,
        val favorites: List<Audio>,
        val mostPlayed: List<Audio>,
        val recentlyPlayed: List<Audio>,
        val selectedCategoryIndex: Int = 0
    ) : HomeUiState

    data object Empty : HomeUiState

    @Immutable
    data class Error(val message: String) : HomeUiState
}

sealed interface HomeAction {
    data class OnSongClick(val song: Audio) : HomeAction
    data class OnPlaySongClick(val song: Audio) : HomeAction
    data class OnFavoriteClick(val song: Audio) : HomeAction
    data class OnSongOptionsClick(val song: Audio) : HomeAction
    data class OnCategoryTabClick(val index: Int) : HomeAction
    data class OnSeeAllClick(val sectionTitle: String) : HomeAction
    data object OnFilterClick : HomeAction
    data object OnSearchClick : HomeAction
    data object OnSettingsClick : HomeAction
    data object OnMiniPlayerClick : HomeAction
    data object OnRetryClick : HomeAction
}

sealed interface HomeEvent {
    data class ShowToast(val message: String) : HomeEvent
    data class NavigateTo(val route: String) : HomeEvent
}
