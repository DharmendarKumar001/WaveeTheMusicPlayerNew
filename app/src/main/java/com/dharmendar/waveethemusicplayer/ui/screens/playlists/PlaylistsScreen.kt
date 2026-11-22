package com.dharmendar.waveethemusicplayer.ui.screens.playlists

import android.content.res.Configuration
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.dharmendar.waveethemusicplayer.playback.AudioPlaybackState
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_PLAYLISTS
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackUiState
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.albums.AlbumsAction
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.components.CreatePlaylistCard
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.components.CreatePlaylistDialog
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.components.FolderAutoSyncCard
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.components.PlaylistItemCard
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlaylistsScreen(
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit,
    onNavigateToArtistDetail: (Int) -> Unit = {},
    onNavigateToPlaylistDetail: (Int) -> Unit = onNavigateToArtistDetail,
    viewModel: PlaylistsViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle()
    val playbackUi by playbackViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is PlaylistsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is PlaylistsEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }

                is PlaylistsEvent.NavigateToPlaylistDetail -> {
                    onNavigateToPlaylistDetail(event.playlistId)
                }
            }
        }
    }

    PlaylistsContent(
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedSortOrder,
        showCreatePlaylistDialog = viewModel.showCreatePlaylist,
        newPlaylistValue = viewModel.newPlaylistValue,
        playbackState = playbackState,
        playbackUi = playbackUi,
        onAction = viewModel::onAction,
        onPlaybackAction = playbackViewModel::onAction,
        onNavigateToCategory = onNavigateToCategory,
        modifier = modifier
    )
}

@Composable
fun PlaylistsContent(
    modifier: Modifier = Modifier,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    uiState: PlaylistsUiState,
    showCreatePlaylistDialog: Boolean,
    playbackState: AudioPlaybackState,
    playbackUi: PlaybackUiState,
    onAction: (PlaylistsAction) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    onNavigateToCategory: (Int) -> Unit,
    newPlaylistValue: String
) {
    val colors = WaveeTheme.customColors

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
                    onSearchClick = { onAction(PlaylistsAction.OnSearchClick) },
                    onSettingsClick = { onAction(PlaylistsAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = TAB_INDEX_PLAYLISTS,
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
                        songTitle = playbackState.currentSong,
                        songArtist = playbackState.artist ?: "",
                        artworkUri = playbackState.currentSongThumbnail,
                        isPlaying = playbackState.isPlaying,
                        progress = playbackUi.progress,
                        onPlayPauseClick = { onPlaybackAction(PlaybackAction.OnPlayPauseClick) },
                        onPreviousClick = { onPlaybackAction(PlaybackAction.OnPreviousClick) },
                        onNextClick = { onPlaybackAction(PlaybackAction.OnNextClick) },
                        onQueueClick = {
                            onPlaybackAction(
                                PlaybackAction.ToggleQueueSheet(
                                    !playbackUi.isQueueSheetVisible
                                )
                            )
                        },
                        onClick = { onAction(PlaylistsAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        CreatePlaylistDialog(
            showCreatePlaylistDialog = showCreatePlaylistDialog,
            onDismiss = {
                onAction(PlaylistsAction.ShowHideCreatePlaylistDialog)
            },
            newPlaylistValue = newPlaylistValue,
            onNewPlaylistValueChange = {newValue->
                onAction(PlaylistsAction.OnPlaylistNewValue(newValue))
            },
            onCreate = {
                onAction(PlaylistsAction.OnCreateNewPlaylistClick(newPlaylistValue))
            }
        )

        when (uiState) {
            is PlaylistsUiState.Loading -> {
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

            is PlaylistsUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Default.QueueMusic,
                                contentDescription = "Empty Playlist",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Text(
                            text = "No Playlists Yet",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Create your first playlist and curate your\n" +
                                    "favorite vibes for workouts, focus, or travel.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                onAction(PlaylistsAction.ShowHideCreatePlaylistDialog)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(99)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create Playlist",
                            )

                            Text(
                                text = "Create Playlist",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            is PlaylistsUiState.Error -> {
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
                            onClick = { onAction(PlaylistsAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is PlaylistsUiState.Content -> {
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
                    // Header row: "Your Playlists" + "14 Playlists • Auto-synced" + "Recent v"
                    item(
                        key = "playlists_header",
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
                                    text = stringResource(R.string.title_your_playlists),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.subtitle_your_playlists,
                                        uiState.totalPlaylistCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Recent sort pill
                            Column {
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(PillShape)
                                        .background(colors.cardBackground)
                                        .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                                        .clickable { onAction(PlaylistsAction.OnSortClick) }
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
                                        onAction(PlaylistsAction.OnSortClick)
                                    },
                                    onSelectClick = { selectSortOrder ->
                                        onAction(PlaylistsAction.OnSortOrderSelect(selectSortOrder))
                                        onAction(PlaylistsAction.OnSortClick)
                                    }
                                )
                            }
                        }


                    }

                    // First Grid Item: "Create New" card
                    item(key = "create_new_playlist_card") {
                        CreatePlaylistCard(
                            onClick = { onAction(PlaylistsAction.ShowHideCreatePlaylistDialog) }
                        )
                    }

                    // Playlists items
                    itemsIndexed(
                        items = uiState.playlists,
                        key = { _, playlist -> playlist.id }
                    ) { index, playlist ->
                        val gradients = listOf(
                            listOf(Color(0xFF4A154B), Color(0xFF1B0B2E)),
                            listOf(Color(0xFF1E284A), Color(0xFF151928)),
                            listOf(Color(0xFF3B2E21), Color(0xFF221A15)),
                            listOf(Color(0xFF38153A), Color(0xFF1A0A26)),
                            listOf(Color(0xFF2B3A42), Color(0xFF131E24)),
                            listOf(Color(0xFF1E1E2E), Color(0xFF11111B))
                        )
                        val chosenGradient = gradients[index % gradients.size]


                        PlaylistItemCard(
//                            playlist = playlistUi,
                            playlist = playlist,
                            onPlaylistClick = {
                                onAction(PlaylistsAction.OnPlaylistClick(it))
                            },
                            onPlayClick = {
                                onAction(PlaylistsAction.OnPlayPlaylistClick(it))
                                onPlaybackAction(PlaybackAction.PlayFromList(it.audios, 0))
                            },
                            onOptionsClick = {
                                onAction(PlaylistsAction.OnPlaylistOptionsClick(it))
                            },
                            artworkGradient = chosenGradient
                        )
                    }

                    // Folder Auto-Sync Card spanning full width at bottom
                    item(
                        key = "folder_auto_sync_card",
                        span = { GridItemSpan(2) }
                    ) {
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        FolderAutoSyncCard(
                            errorsCount = uiState.syncErrorsCount,
                            onClick = { onAction(PlaylistsAction.OnFolderAutoSyncClick) }
                        )
                    }
                }
            }
        }
    }
}
//
//private val samplePlaylists = listOf(
//    PlaylistUi(
//        id = "1",
//        title = "Favorites",
//        trackCount = 42,
//        isFavorite = true,
//        qualityTag = "HQ"
//    ),
//    PlaylistUi(
//        id = "2",
//        title = "Chill Beats",
//        trackCount = 18,
//        isAutoSync = true,
//        subtitle = "Auto-synced"
//    ),
//    PlaylistUi(
//        id = "3",
//        title = "Workout Energy",
//        trackCount = 25,
//        qualityTag = "FLAC"
//    ),
//    PlaylistUi(
//        id = "4",
//        title = "Road Trip Hits",
//        trackCount = 60
//    )
//)

//private val samplePlaylistsUiState = PlaylistsUiState.Content(
//    playlists = samplePlaylists,
//    totalPlaylistCount = samplePlaylists.size,
//    sortOrder = "Recent",
//    syncErrorsCount = 0
//)

//@Preview(name = "Playlists Screen Preview", showBackground = true)
//@Composable
//fun PlaylistsScreenPreview() {
//    WaveeTheMusicPlayerTheme {
//        PlaylistsContent(
//            uiState = samplePlaylistsUiState,
//            playbackState = AudioPlaybackState(
//                currentSong = "Sample Song",
//                artist = "Sample Artist",
//                isPlaying = true
//            ),
//            playbackUi = PlaybackUiState(),
//            onAction = {},
//            onPlaybackAction = {},
//            onNavigateToCategory = {}
//        )
//    }
//}

@Preview(name = "Playlists Screen - Empty State", showBackground = true, showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
fun PlaylistsScreenEmptyPreview() {
    WaveeTheMusicPlayerTheme {
        PlaylistsContent(
            uiState = PlaylistsUiState.Empty,
            showSortDropDown = false,
            selectedSortOrder = SortOrder.TITLE_ASC,
            showCreatePlaylistDialog = false,
            newPlaylistValue = "",
            playbackState = AudioPlaybackState(),
            playbackUi = PlaybackUiState(),
            onAction = {},
            onPlaybackAction = {},
            onNavigateToCategory = {}
        )
    }
}
