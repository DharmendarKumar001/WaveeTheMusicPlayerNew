package com.dharmendar.waveethemusicplayer.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.screens.artists.ArtistsAction
import kotlin.enums.EnumEntries

@Composable
fun SortDropDown(
    modifier: Modifier = Modifier,
    selectedSortOrder: SortOrder,
    showSortOrderDropDown: Boolean = false,
    onDropDownClick:()-> Unit,
    onSelectClick:(SortOrder)-> Unit
) {
    DropdownMenu(
        showSortOrderDropDown,
        onDismissRequest = {
            onDropDownClick()
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        SortOrder.entries.forEach { item ->
            DropdownMenuItem(
                text = {
                    Text(
                        item.toDisplayName(),
                        color = if (item == selectedSortOrder) MaterialTheme.colorScheme.secondary else Color.Unspecified
                    )
                },
                onClick = {
                    onSelectClick(item)
                },
//                                            colors = MenuItemColors
            )
        }
    }
}