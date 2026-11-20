package com.dharmendar.waveethemusicplayer.ui.screens.songs.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SongsAction
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SortOrders
import com.dharmendar.waveethemusicplayer.ui.screens.songs.toMessage
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun SongsFilterBar(
    modifier: Modifier = Modifier,
    onShuffleAllClick: () -> Unit,
    onSortClick: (SortOrder) -> Unit,
//    onFilterClick: () -> Unit,
    selectedSortOrder: SortOrder = SortOrder.TITLE_ASC,
) {
    val colors = WaveeTheme.customColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle All Capsule Button
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(PillShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                .clickable(onClick = onShuffleAllClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_shuffle_all),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Sort Pill: SwapVert + Name (A-Z) + ArrowDropDown

        var shorShortDropDown by remember {  mutableStateOf(false)}
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(PillShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                .clickable(onClick = {shorShortDropDown = !shorShortDropDown})
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = stringResource(R.string.cd_sort),
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = selectedSortOrder.toDisplayName(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )

            DropdownMenu(
                shorShortDropDown,
                onDismissRequest = {
                    shorShortDropDown = false
                },
            ) {
                SortOrder.entries.forEach { sortOrder ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = sortOrder.toDisplayName()
                            )
                        },
                        onClick = {
                            onSortClick(sortOrder)
                            shorShortDropDown = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Filter IconButton
//        IconButton(
//            onClick = onFilterClick,
//            modifier = Modifier
//                .size(36.dp)
//                .clip(CircleShape)
//                .background(colors.cardBackground)
//                .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
//        ) {
//            Icon(
//                imageVector = Icons.Rounded.FilterList,
//                contentDescription = stringResource(R.string.cd_filter),
//                tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                modifier = Modifier.size(18.dp)
//            )
//        }
    }
}
