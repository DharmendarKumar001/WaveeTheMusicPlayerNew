package com.dharmendar.waveethemusicplayer.ui.screens.artists.model

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Artist

@Immutable
data class ArtistUi(
    val id: String,
    val name: String,
    val trackCount: Int,
    val albumCount: Int = 6,
    val genre: String = "Electronic • Synthpop",
    val bio: String = "French electronic music project formed in Antibes by Anthony Gonzalez, known for expansive synth-driven soundscapes and cinematic dream pop.",
    val artworkUri: String? = null,
    val isVerified: Boolean = true,
    val statsFormatted: String = "$albumCount Albums • $trackCount Songs • $genre",
    val trackCountFormatted: String = "$trackCount tracks"
)

fun Artist.toUi(): ArtistUi = ArtistUi(
    id = id,
    name = name,
    trackCount = trackCount,
    albumCount = albumCount,
    genre = genre,
    bio = bio,
    artworkUri = artworkUri,
    isVerified = isVerified,
    statsFormatted = "$albumCount Albums • $trackCount Songs • $genre",
    trackCountFormatted = "$trackCount tracks"
)
