package com.dharmendar.waveethemusicplayer.data.mapper

import android.provider.MediaStore
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder

fun SortOrder.toMediaStoreOrder(): String = when(this){
    SortOrder.TITLE_ASC -> "${MediaStore.Audio.Media.TITLE} ASC"
    SortOrder.TITLE_DESC -> "${MediaStore.Audio.Media.TITLE} DESC"
    SortOrder.DATE_ADDED_ASC -> "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    SortOrder.DATE_ADDED_DESC -> "${MediaStore.Audio.Media.DATE_ADDED} DESC"
}