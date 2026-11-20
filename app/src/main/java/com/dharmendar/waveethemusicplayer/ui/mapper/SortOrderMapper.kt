package com.dharmendar.waveethemusicplayer.ui.mapper

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder

@Composable
fun SortOrder.toDisplayName(): String = when(this){
    SortOrder.TITLE_ASC -> stringResource(R.string.sort_name_asc)
    SortOrder.TITLE_DESC -> stringResource(R.string.sort_name_desc)
    SortOrder.DATE_ADDED_ASC -> stringResource(R.string.sort_added_asc)
    SortOrder.DATE_ADDED_DESC -> stringResource(R.string.sort_added_desc)
}