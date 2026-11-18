package com.dharmendar.waveethemusicplayer.data.local.room.favourite

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
@Entity("favourite_songs")
data class FavouriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val addedAtTimestamp: Long = System.currentTimeMillis(),
    val musicId: Long,
//    val musicIndex: Int
)
