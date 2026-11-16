package com.dharmendar.waveethemusicplayer.domain.model

data class Artist(
    val id: String,
    val name: String,
    val trackCount: Int,
    val albumCount: Int = 6,
    val genre: String = "Electronic • Synthpop",
    val bio: String = "French electronic music project formed in Antibes by Anthony Gonzalez, known for expansive synth-driven soundscapes and cinematic dream pop.",
    val artworkUri: String? = null,
    val isVerified: Boolean = true
)
