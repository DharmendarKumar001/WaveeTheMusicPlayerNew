package com.dharmendar.waveethemusicplayer.ui.screens.albums

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_ALBUMS
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.albums.components.AlbumCard
import com.dharmendar.waveethemusicplayer.ui.screens.albums.components.AlbumsSyncFooter
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AlbumsScreen(
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit,
    onNavigateToAlbumDetail: (String) -> Unit = {},
    viewModel: AlbumsViewModel,
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AlbumsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is AlbumsEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT)
                            .show()
                    }
                }

                is AlbumsEvent.NavigateToAlbumDetail -> {
                    onNavigateToAlbumDetail(event.albumId)
                }
            }
        }
    }

    AlbumsContent(
        modifier = modifier,
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedSortOrder,
        onAction = viewModel::onAction,
        onNavigateToCategory = onNavigateToCategory,
        playbackViewModel = playbackViewModel
    )
}

@Composable
fun AlbumsContent(
    uiState: AlbumsUiState,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onAction: (AlbumsAction) -> Unit,
    onNavigateToCategory: (Int) -> Unit,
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
                HomeTopBar(
                    onSearchClick = { onAction(AlbumsAction.OnSearchClick) },
                    onSettingsClick = { onAction(AlbumsAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = TAB_INDEX_ALBUMS,
                    onCategorySelected = onNavigateToCategory
                )
            }
        },
        bottomBar = {
            if (playbackState.currentSong != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = Dimens.screenHorizontalPadding,
                            vertical = Dimens.spaceSm
                        )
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
                        onQueueClick = {
                            playbackViewModel.onAction(
                                PlaybackAction.ToggleQueueSheet(
                                    !playbackUi.isQueueSheetVisible
                                )
                            )
                        },
                        onClick = { onAction(AlbumsAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is AlbumsUiState.Loading -> {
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

            is AlbumsUiState.Empty -> {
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
                            text = "No Albums Found",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = "Audio files stored on your device will appear here organized by album.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is AlbumsUiState.Error -> {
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
                            onClick = { onAction(AlbumsAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is AlbumsUiState.Content -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = Dimens.screenHorizontalPadding,
                        end = Dimens.screenHorizontalPadding,
                        bottom = Dimens.spaceXxl
                    ),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceLg)
                ) {
                    // Header row: "Albums" + "38 Albums on device" + "Name (A–Z) v"
                    item(
                        key = "albums_header",
                        span = { GridItemSpan(2) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.spaceSm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.title_albums),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.subtitle_albums,
                                        uiState.totalAlbumCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Sort pill: "Name (A-Z)"
                            Column {
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(PillShape)
                                        .background(colors.cardBackground)
                                        .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                                        .clickable { onAction(AlbumsAction.OnSortClick) }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = stringResource(R.string.cd_sort),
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
                                        onAction(AlbumsAction.OnSortClick)
                                    },
                                    onSelectClick = { selectSortOrder ->
                                        onAction(AlbumsAction.OnSortSelectClick(selectSortOrder))
                                        onAction(AlbumsAction.OnSortClick)
                                    }
                                )
                            }
                        }
                    }

//                    item {
//
//                    }

                    // Albums 2-column cards
                    itemsIndexed(
                        items = uiState.albums,
                        key = { _, album -> album.id }
                    ) { index, album ->
                        val gradients = listOf(
                            listOf(Color(0xFF2E243F), Color(0xFF1E1929)),
                            listOf(Color(0xFF1C2C47), Color(0xFF131A26)),
                            listOf(Color(0xFF38153A), Color(0xFF1E0E21)),
                            listOf(Color(0xFF212E23), Color(0xFF131B15)),
                            listOf(Color(0xFF3B2E21), Color(0xFF221A15)),
                            listOf(Color(0xFF1E1E2E), Color(0xFF11111B)),
                            listOf(Color(0xFF2B3A42), Color(0xFF131E24)),
                            listOf(Color(0xFF3B1E38), Color(0xFF1D0E1C))
                        )
                        val chosenGradient = gradients[index % gradients.size]

                        AlbumCard(
                            album = album,
                            onClick = { onAction(AlbumsAction.OnAlbumClick(album)) },
                            artworkGradient = chosenGradient
                        )
                    }

                    // Sync status footer spanning 2 columns
                    item(
                        key = "albums_sync_footer",
                        span = { GridItemSpan(2) }
                    ) {
                        AlbumsSyncFooter(
                            totalCount = uiState.totalAlbumCount
                        )
                    }
                }
            }
        }
    }
}

// ================= PREVIEWS =================

private val sampleAlbums = listOf(
    AlbumUi(
        id = "al1",
        title = "Random Access Memories",
        artist = "Daft Punk",
        year = "2013",
        trackCount = 13
    ),
    AlbumUi(
        id = "al2",
        title = "Currents",
        artist = "Tame Impala",
        year = "2015",
        trackCount = 13
    ),
    AlbumUi(
        id = "al3",
        title = "In Rainbows",
        artist = "Radiohead",
        year = "2007",
        trackCount = 10
    ),
    AlbumUi(
        id = "al4",
        title = "AM",
        artist = "Arctic Monkeys",
        year = "2013",
        trackCount = 12
    ),
    AlbumUi(
        id = "al5",
        title = "Demon Days",
        artist = "Gorillaz",
        year = "2005",
        trackCount = 15
    ),
    AlbumUi(
        id = "al6",
        title = "Mezzanine",
        artist = "Massive Attack",
        year = "1998",
        trackCount = 11
    ),
    AlbumUi(
        id = "al7",
        title = "Unknown Audio Files",
        artist = "Various Artists",
        year = "Local",
        trackCount = 42,
        isGenericArtwork = true
    ),
    AlbumUi(
        id = "al8",
        title = "Discovery",
        artist = "Daft Punk",
        year = "2001",
        trackCount = 14
    )
)

private val sampleAlbumsContentState = AlbumsUiState.Content(
    albums = sampleAlbums,
    totalAlbumCount = 38
)

//@Preview(name = "Albums Content - Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
//@Composable
//fun AlbumsContentDarkPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = true) {
//        AlbumsContent(
//            uiState = sampleAlbumsContentState,
//            onAction = {},
//            onNavigateToCategory = {}
//        )
//    }
//}
//
//@Preview(name = "Albums Content - Light", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
//@Composable
//fun AlbumsContentLightPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = false) {
//        AlbumsContent(
//            uiState = sampleAlbumsContentState,
//            onAction = {},
//            onNavigateToCategory = {}
//        )
//    }
//}
