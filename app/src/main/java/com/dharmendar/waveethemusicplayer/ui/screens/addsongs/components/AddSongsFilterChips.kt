package com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.AddSongsFilter
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun AddSongsFilterChips(
    selectedFilter: AddSongsFilter,
    onFilterSelect: (AddSongsFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    val filters = listOf(
        AddSongsFilter.ALL_TRACKS to stringResource(R.string.filter_all_tracks),
        AddSongsFilter.RECENTLY_ADDED to stringResource(R.string.filter_recently_added),
        AddSongsFilter.FAVORITES to stringResource(R.string.filter_favorites),
        AddSongsFilter.ALBUMS to stringResource(R.string.filter_albums),
        AddSongsFilter.ARTISTS to stringResource(R.string.filter_artists),
        AddSongsFilter.DOWNLOADS to stringResource(R.string.filter_downloads)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        filters.forEach { (filter, label) ->
            val isSelected = filter == selectedFilter

            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(PillShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else colors.cardBackground)
                    .border(
                        Dimens.borderHairline,
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else colors.cardBorder,
                        PillShape
                    )
                    .clickable { onFilterSelect(filter) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = if (isSelected) colors.playButtonIcon else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
