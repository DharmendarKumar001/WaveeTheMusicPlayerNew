package com.dharmendar.waveethemusicplayer.ui.screens.artistdetail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.components.ArtistActionButtonsBar
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.components.ArtistDetailTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.components.ArtistHeroHeader
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.components.PopularSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.toSong
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsAction
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ArtistDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArtistDetailViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ArtistDetailEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is ArtistDetailEvent.NavigateBack -> {
                    onNavigateBack()
                }
                is ArtistDetailEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }
    }

    ArtistDetailContent(
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedSortOrder,
        onAction = viewModel::onAction,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun ArtistDetailContent(
    uiState: ArtistDetailUiState,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onAction: (ArtistDetailAction) -> Unit,
    playbackViewModel: PlaybackViewModel,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors
    val playbackState by playbackViewModel.playbackState.collectAsState()
    val playbackUi by playbackViewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                ArtistDetailTopBar(
                    onBackClick = { onAction(ArtistDetailAction.OnBackClick) },
                    onMoreOptionsClick = { onAction(ArtistDetailAction.OnMoreOptionsClick) }
                )
            }
        },
        bottomBar = {
            if (playbackState.currentSong != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm)
                ) {
                    MiniPlayer(
                        songTitle = playbackState.currentSong ?: "",
                        songArtist = playbackState.artist ?: "",
                        artworkUri = playbackState.currentSongThumbnail,
                        isPlaying = playbackState.isPlaying,
                        progress = playbackUi.progress,
                        onPlayPauseClick = { playbackViewModel.onAction(PlaybackAction.OnPlayPauseClick) },
                        onPreviousClick = { playbackViewModel.onAction(PlaybackAction.OnPreviousClick) },
                        onNextClick = { playbackViewModel.onAction(PlaybackAction.OnNextClick) },
                        onQueueClick = { playbackViewModel.onAction(PlaybackAction.ToggleQueueSheet(!playbackUi.isQueueSheetVisible)) },
                        onClick = { onAction(ArtistDetailAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is ArtistDetailUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }

            is ArtistDetailUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Artist Not Found",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = "This artist could not be located on your device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is ArtistDetailUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.state_error_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        Button(
                            onClick = { onAction(ArtistDetailAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is ArtistDetailUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                ) {
                    // Hero Header: Large avatar, name, stats, bio
                    item(key = "artist_hero_header") {
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        ArtistHeroHeader(artist = uiState.artist)
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // Action Buttons: Play All, Shuffle, Favorite
                    item(key = "artist_action_buttons") {
                        ArtistActionButtonsBar(
                            onPlayAllClick = {
                                if (uiState.popularSongs.isNotEmpty()) {
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.popularSongs, 0))
                                }
                            },
                            onShuffleClick = {
                                if (uiState.popularSongs.isNotEmpty()) {
                                    playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                                    val maxIndex = uiState.popularSongs.size - 1
                                    val randomPlayIndex = (0..maxIndex ).random()
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.popularSongs, randomPlayIndex))
                                }
                            },
                            isFavorite = uiState.isFavorite,
                            onToggleFavoriteClick = { onAction(ArtistDetailAction.OnToggleFavoriteClick) }
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // Section Header: "Popular Songs" + "Popular v" pill
                    item(key = "popular_songs_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.section_popular_songs),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            Column {
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(PillShape)
                                        .background(colors.cardBackground)
                                        .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                                        .clickable { onAction(ArtistDetailAction.OnSortClick) }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = selectedSortOrder.toDisplayName(),
                                        tint = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = selectedSortOrder.toDisplayName(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                SortDropDown(
                                    showSortOrderDropDown = showSortDropDown,
                                    selectedSortOrder = selectedSortOrder,
                                    onDropDownClick = {
                                        onAction(ArtistDetailAction.OnSortClick)
                                    },
                                    onSelectClick = { selectSortOrder ->
                                        onAction(ArtistDetailAction.OnSortSelect(selectSortOrder))
                                        onAction(ArtistDetailAction.OnSortClick)
                                    }
                                )
                            }
                        }
                    }

                    // Popular Songs list
                    itemsIndexed(
                        items = uiState.popularSongs,
                        key = { _, song -> song.id }
                    ) { index, song ->
                        PopularSongItem(
                            rank = index + 1,
                            song = song,
                            isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying),
                            onSongClick = {
                                playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.popularSongs, index))
                            },
                            onOptionsClick = { onAction(ArtistDetailAction.OnSongOptionsClick(it)) },
                            modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// ================= PREVIEWS =================

private val sampleArtist = ArtistUi(
    id = "m83",
    name = "M83",
    trackCount = 49,
    albumCount = 6,
    genre = "Electronic • Synthpop",
    bio = "French electronic music project formed in Antibes by Anthony Gonzalez, known for expansive synth-driven soundscapes and cinematic dream pop.",
    isVerified = true
)

private val samplePopularSongs = listOf(
    SongUi(id = 1L, title = "Midnight City", artist = "M83", album = "Hurry Up, We're Dreaming", durationFormatted = "4:04", isPlaying = true, audioQuality = "FLAC"),
    SongUi(id = 2L, title = "Wait", artist = "M83", album = "Hurry Up, We're Dreaming", durationFormatted = "5:45", isPlaying = false),
    SongUi(id = 3L, title = "Reunion", artist = "M83", album = "Hurry Up, We're Dreaming", durationFormatted = "3:55", isPlaying = false),
    SongUi(id = 4L, title = "Oceans Nipper", artist = "M83", album = "Fantasy", durationFormatted = "4:12", isPlaying = false),
    SongUi(id = 5L, title = "Do It, Try It", artist = "M83", album = "Junk", durationFormatted = "3:43", isPlaying = false),
    SongUi(id = 6L, title = "My Tears Are Becoming a Sea", artist = "M83", album = "Hurry Up, We're Dreaming", durationFormatted = "2:31", isPlaying = false)
)

private val sampleContentState = ArtistDetailUiState.Content(
    artist = sampleArtist,
    popularSongs = samplePopularSongs.map { it.toSong() },
    isFavorite = false
)

//@Preview(name = "Artist Detail - Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
//@Composable
//fun ArtistDetailContentDarkPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = true) {
//        ArtistDetailContent(
//            uiState = sampleContentState,
//            onAction = {}
//        )
//    }
//}
//
//@Preview(name = "Artist Detail - Light", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
//@Composable
//fun ArtistDetailContentLightPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = false) {
//        ArtistDetailContent(
//            uiState = sampleContentState,
//            onAction = {}
//        )
//    }
//}
