package com.dharmendar.waveethemusicplayer.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape

/**
 * Predefined tab categories with constant indices across all top-level screens:
 * 0 -> For You
 * 1 -> Songs
 * 2 -> Artists
 * 3 -> Albums
 * 4 -> Playlists
 * 5 -> Favourites
 * 6 -> Folders
 */
val TopNavigationCategories: List<Int> = listOf(
    R.string.tab_for_you,
    R.string.tab_songs,
    R.string.tab_artists,
    R.string.tab_albums,
    R.string.tab_playlists,
    R.string.tab_favourites,
    R.string.tab_folders
)

const val TAB_INDEX_FOR_YOU = 0
const val TAB_INDEX_SONGS = 1
const val TAB_INDEX_ARTISTS = 2
const val TAB_INDEX_ALBUMS = 3
const val TAB_INDEX_PLAYLISTS = 4
const val TAB_INDEX_FAVOURITES = 5
const val TAB_INDEX_FOLDERS = 6

@Composable
fun TopTabsNavigation(
    selectedCategoryIndex: Int,
    onCategorySelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<String> = TopNavigationCategories.map { stringResource(it) }
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceSm),
        contentPadding = PaddingValues(horizontal = Dimens.screenHorizontalPadding)
    ) {
        itemsIndexed(categories) { index, category ->
            val isSelected = index == selectedCategoryIndex

            Column(
                modifier = Modifier
                    .clip(PillShape)
                    .clickable { onCategorySelected(index) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
