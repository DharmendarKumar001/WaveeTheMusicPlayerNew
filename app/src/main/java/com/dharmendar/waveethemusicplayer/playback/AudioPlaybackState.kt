package com.dharmendar.waveethemusicplayer.playback

import android.net.Uri
import androidx.media3.common.Player

data class AudioPlaybackState(
    val currentSongId: Long? = null,
    val currentSong: String? = null,
    val artist: String? = null,
    val currentSongThumbnail: Uri? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isShuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val duration: Long = 0L,
    val error: String? = null,
)
