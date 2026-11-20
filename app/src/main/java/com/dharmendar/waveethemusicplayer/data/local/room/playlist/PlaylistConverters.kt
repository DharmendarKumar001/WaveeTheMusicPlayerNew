package com.dharmendar.waveethemusicplayer.data.local.room.playlist

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PlaylistConverters {
    @TypeConverter
    fun fromLongList(list: List<Long>): String = Json.encodeToString(list)

    @TypeConverter
    fun toLongList(data: String): List<Long> = Json.decodeFromString(data)
}
