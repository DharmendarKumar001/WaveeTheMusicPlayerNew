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
    val addedAtTimestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlists_songs",
    primaryKeys = ["playlistId", "musicId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)


data class PlaylistSongEntity(
    val playlistId: Int,
    val musicId: Long,
//    val position: Int,
    val addedAtTimestamp: Long = System.currentTimeMillis()
)


data class PlaylistWithSongs(
    @Embedded
    val playlist: PlaylistEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "playlistId"
    )
    val songs: List<PlaylistSongEntity>
)