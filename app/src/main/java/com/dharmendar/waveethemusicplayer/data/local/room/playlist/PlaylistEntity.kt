package com.dharmendar.waveethemusicplayer.data.local.room.playlist

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playlistName: String,
    val songIds: List<Long> = emptyList(),
    val addedAtTimestamp: Long = System.currentTimeMillis()
)
