package com.dharmendar.waveethemusicplayer.data.repository

import com.dharmendar.waveethemusicplayer.domain.model.Album
import com.dharmendar.waveethemusicplayer.domain.model.Artist
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.Song
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeHomeRepository @Inject constructor() : HomeRepository {

    private val mockSongs = listOf(
        Song(
            id = "1",
            title = "Midnight City",
            artist = "M83",
            album = "Hurry Up, We're Dreaming",
            durationMs = 244000L,
            playCount = 120,
            isFavorite = true,
            addedDateText = "ADDED TODAY",
            audioQuality = "FLAC",
            relativeTime = "Just now"
        ),
        Song(
            id = "2",
            title = "Instant Crush",
            artist = "Daft Punk ft. Julian Casablancas",
            album = "RAM",
            durationMs = 337000L,
            playCount = 52,
            isFavorite = true,
            addedDateText = "ADDED 2W AGO",
            audioQuality = "FLAC",
            relativeTime = "5d ago"
        ),
        Song(
            id = "3",
            title = "Solar Sailer",
            artist = "Daft Punk",
            album = "TRON: Legacy",
            durationMs = 162000L,
            playCount = 98,
            isFavorite = true,
            addedDateText = "ADDED YESTERDAY",
            audioQuality = "320kbps",
            relativeTime = "24m ago"
        ),
        Song(
            id = "4",
            title = "Dayvan Cowboy",
            artist = "Boards of Canada",
            album = "The Campfire Headphase",
            durationMs = 301000L,
            playCount = 85,
            isFavorite = false,
            addedDateText = "ADDED 2D AGO",
            audioQuality = "FLAC",
            relativeTime = "2h ago"
        ),
        Song(
            id = "5",
            title = "Resonance",
            artist = "HOME",
            album = "Odyssey",
            durationMs = 212000L,
            playCount = 142,
            isFavorite = true,
            addedDateText = "ADDED 3D AGO",
            audioQuality = "MP3 320kbps",
            relativeTime = "Yesterday"
        ),
        Song(
            id = "6",
            title = "Starálfur",
            artist = "Sigur Rós",
            album = "Ágætis byrjun",
            durationMs = 407000L,
            playCount = 118,
            isFavorite = true,
            addedDateText = "ADDED 4D AGO",
            audioQuality = "FLAC",
            relativeTime = "2d ago"
        ),
        Song(
            id = "7",
            title = "Teardrop",
            artist = "Massive Attack",
            album = "Mezzanine",
            durationMs = 330000L,
            playCount = 95,
            isFavorite = true,
            addedDateText = "ADDED 1W AGO",
            audioQuality = "FLAC",
            relativeTime = "3d ago"
        ),
        Song(
            id = "8",
            title = "Intro",
            artist = "The xx",
            album = "xx",
            durationMs = 128000L,
            playCount = 94,
            isFavorite = true,
            addedDateText = "ADDED 5D AGO",
            audioQuality = "96kHz",
            relativeTime = "3d ago"
        ),
        Song(
            id = "9",
            title = "Kite",
            artist = "Tycho",
            album = "Epoch",
            durationMs = 254000L,
            playCount = 88,
            isFavorite = false,
            addedDateText = "ADDED 2W AGO",
            audioQuality = "FLAC",
            relativeTime = "5d ago"
        ),
        Song(
            id = "10",
            title = "Audio_20241014_HQ.wav",
            artist = "Unknown Artist",
            album = "Storage / Recordings",
            durationMs = 105000L,
            playCount = 12,
            isFavorite = false,
            addedDateText = "ADDED 1M AGO",
            audioQuality = "WAV",
            relativeTime = "1w ago"
        )
    )

    private val m83PopularSongs = listOf(
        Song(
            id = "m1",
            title = "Midnight City",
            artist = "M83",
            album = "Hurry Up, We're Dreaming",
            durationMs = 244000L,
            audioQuality = "FLAC"
        ),
        Song(
            id = "m2",
            title = "Wait",
            artist = "M83",
            album = "Hurry Up, We're Dreaming",
            durationMs = 345000L
        ),
        Song(
            id = "m3",
            title = "Reunion",
            artist = "M83",
            album = "Hurry Up, We're Dreaming",
            durationMs = 235000L
        ),
        Song(
            id = "m4",
            title = "Oceans Nipper",
            artist = "M83",
            album = "Fantasy",
            durationMs = 252000L
        ),
        Song(
            id = "m5",
            title = "Do It, Try It",
            artist = "M83",
            album = "Junk",
            durationMs = 223000L
        ),
        Song(
            id = "m6",
            title = "My Tears Are Becoming a Sea",
            artist = "M83",
            album = "Hurry Up, We're Dreaming",
            durationMs = 151000L
        )
    )

    private val mockArtists = listOf(
        Artist(
            id = "m83",
            name = "M83",
            trackCount = 49,
            albumCount = 6,
            genre = "Electronic • Synthpop",
            bio = "French electronic music project formed in Antibes by Anthony Gonzalez, known for expansive synth-driven soundscapes and cinematic dream pop."
        ),
        Artist(
            id = "a1",
            name = "Arctic Monkeys",
            trackCount = 28,
            albumCount = 4,
            genre = "Indie Rock • Post-Punk",
            bio = "English rock band formed in Sheffield in 2002, known for clever lyricism and versatile guitar tones."
        ),
        Artist(
            id = "a2",
            name = "Daft Punk",
            trackCount = 54,
            albumCount = 5,
            genre = "French House • Electronic",
            bio = "Legendary French electronic duo widely regarded as one of the most influential acts in dance music history."
        ),
        Artist(
            id = "a3",
            name = "Gorillaz",
            trackCount = 32,
            albumCount = 4,
            genre = "Alternative Rock • Hip Hop",
            bio = "British virtual band created in 1998 by musician Damon Albarn and artist Jamie Hewlett."
        ),
        Artist(
            id = "a4",
            name = "Tame Impala",
            trackCount = 41,
            albumCount = 4,
            genre = "Psychedelic Pop • Synthpop",
            bio = "Psych-pop musical project of Australian multi-instrumentalist Kevin Parker."
        ),
        Artist(
            id = "a5",
            name = "Massive Attack",
            trackCount = 37,
            albumCount = 5,
            genre = "Trip Hop • Downtempo",
            bio = "Pioneering electronic music group formed in Bristol, England in 1988."
        ),
        Artist(
            id = "a6",
            name = "Radiohead",
            trackCount = 64,
            albumCount = 9,
            genre = "Art Rock • Experimental",
            bio = "Acclaimed English rock band celebrated for innovative, genre-defying sonic exploration."
        ),
        Artist(
            id = "a7",
            name = "The xx",
            trackCount = 19,
            albumCount = 3,
            genre = "Indie Pop • Minimal",
            bio = "English indie pop band characterized by distinctive minimalist arrangements and paired vocals."
        ),
        Artist(
            id = "a8",
            name = "Bonobo",
            trackCount = 52,
            albumCount = 6,
            genre = "Downtempo • Ambient",
            bio = "British musician, producer, and DJ renowned for lush, organic electronic soundscapes."
        )
    )

    private val mockPlaylists = listOf(
        Playlist(
            id = "p1",
            title = "My Favorites",
            trackCount = 112,
            subtitle = "112 Tracks",
            isFavorite = true
        ),
        Playlist(
            id = "p2",
            title = "Late Night Lo-Fi",
            trackCount = 28,
            subtitle = "28 tracks"
        ),
        Playlist(
            id = "p3",
            title = "Chill Vibes",
            trackCount = 42,
            subtitle = "42 tracks"
        ),
        Playlist(
            id = "p4",
            title = "Workout Energy",
            trackCount = 33,
            subtitle = "33 tracks"
        ),
        Playlist(
            id = "p5",
            title = "Road Trip Classics",
            trackCount = 64,
            subtitle = "64 tracks"
        ),
        Playlist(
            id = "p6",
            title = "Deep Focus FLAC",
            trackCount = 19,
            subtitle = "19 tracks",
            qualityTag = "FLAC"
        ),
        Playlist(
            id = "p7",
            title = "Recently Added",
            trackCount = 15,
            subtitle = "15 tracks"
        ),
        Playlist(
            id = "p8",
            title = "Discover Weekly",
            trackCount = 30,
            subtitle = "30 tracks"
        )
    )

    private val mockAlbums = listOf(
        Album(
            id = "al1",
            title = "Random Access Memories",
            artist = "Daft Punk",
            year = "2013",
            trackCount = 13
        ),
        Album(
            id = "al2",
            title = "Currents",
            artist = "Tame Impala",
            year = "2015",
            trackCount = 13
        ),
        Album(
            id = "al3",
            title = "In Rainbows",
            artist = "Radiohead",
            year = "2007",
            trackCount = 10
        ),
        Album(
            id = "al4",
            title = "AM",
            artist = "Arctic Monkeys",
            year = "2013",
            trackCount = 12
        ),
        Album(
            id = "al5",
            title = "Demon Days",
            artist = "Gorillaz",
            year = "2005",
            trackCount = 15
        ),
        Album(
            id = "al6",
            title = "Mezzanine",
            artist = "Massive Attack",
            year = "1998",
            trackCount = 11
        ),
        Album(
            id = "al7",
            title = "Unknown Audio Files",
            artist = "Various Artists",
            year = "Local",
            trackCount = 42,
            isGenericArtwork = true
        ),
        Album(
            id = "al8",
            title = "Discovery",
            artist = "Daft Punk",
            year = "2001",
            trackCount = 14
        )
    )

    override fun getLastAddedSongs(): Flow<List<Song>> = flowOf(listOf(mockSongs[0], mockSongs[2]))

    override fun getFavoriteSongs(): Flow<List<Song>> = flowOf(mockSongs.filter { it.isFavorite })

    override fun getMostPlayedSongs(): Flow<List<Song>> = flowOf(
        listOf(
            mockSongs[1], // Instant Crush
            mockSongs[2], // Solar Sailer
            mockSongs[4], // Resonance
            mockSongs[0]  // Midnight City
        )
    )

    override fun getRecentlyPlayedSongs(): Flow<List<Song>> = flowOf(
        listOf(
            mockSongs[0], // Midnight City
            mockSongs[2], // Solar Sailer
            mockSongs[3], // Dayvan Cowboy
            mockSongs[4]  // Resonance
        )
    )

    override fun getAllSongs(): Flow<List<Song>> = flowOf(mockSongs)

    override fun getPlaylists(): Flow<List<Playlist>> = flowOf(mockPlaylists)

    override fun getArtists(): Flow<List<Artist>> = flowOf(mockArtists)

    override fun getAlbums(): Flow<List<Album>> = flowOf(mockAlbums)

    override fun getArtistById(artistId: String): Flow<Artist?> {
        val found = mockArtists.find { it.id == artistId || it.name.equals(artistId, ignoreCase = true) }
            ?: mockArtists.first() // Fallback to M83
        return flowOf(found)
    }

    override fun getSongsByArtist(artistName: String): Flow<List<Song>> {
        return flowOf(m83PopularSongs)
    }
}
