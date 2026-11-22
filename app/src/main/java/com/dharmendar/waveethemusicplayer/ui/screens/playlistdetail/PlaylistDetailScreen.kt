package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistAudioTracksHeader
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistDeleteButtonSection
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistDetailTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistEditTrackItem
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistEditingHeader
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistEmptyHeroHeader
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistEmptyRadarCard
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistHeroHeader
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistNameInputField
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistQuickAddSection
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistReorderHeader
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistSongOptionsBottomSheet
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components.PlaylistTrackItem
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistDetailUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlaylistDetailScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onNavigateToAddSongs: (Int) -> Unit = {},
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is PlaylistDetailEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is PlaylistDetailEvent.NavigateBack -> {
                    onNavigateBack()
                }

                is PlaylistDetailEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }

                is PlaylistDetailEvent.NavigateToAddSongs -> {
                    onNavigateToAddSongs(event.playlistId)
                }
            }
        }
    }

    PlaylistDetailContent(
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedSortOrder,
        onAction = viewModel::onAction,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun PlaylistDetailContent(
    uiState: PlaylistDetailUiState,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onAction: (PlaylistDetailAction) -> Unit,
    playbackViewModel: PlaybackViewModel,
    modifier: Modifier = Modifier
) {
    val playbackState by playbackViewModel.playbackState.collectAsState()
    val playbackUi by playbackViewModel.uiState.collectAsState()

    val topBarTitle = when (uiState) {
        is PlaylistDetailUiState.Content -> {
            if (uiState.isEditMode) {
                stringResource(R.string.title_edit_playlist)
            } else if (uiState.songs.isEmpty()) {
                stringResource(R.string.title_empty_playlist)
            } else {
                stringResource(R.string.title_playlist_detail)
            }
        }

        else -> stringResource(R.string.title_playlist_detail)
    }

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
                PlaylistDetailTopBar(
                    title = topBarTitle,
                    onBackClick = { onAction(PlaylistDetailAction.OnBackClick) },
                    onMoreOptionsClick = { onAction(PlaylistDetailAction.OnMoreOptionsClick) },
                    onProfileClick = { onAction(PlaylistDetailAction.OnProfileClick) }
                )
            }
        },
        bottomBar = {
            val isEditing = (uiState as? PlaylistDetailUiState.Content)?.isEditMode ?: false
            if (playbackState.currentSong != null && !isEditing) {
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
                        onClick = { onAction(PlaylistDetailAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is PlaylistDetailUiState.Loading -> {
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

            is PlaylistDetailUiState.Empty -> {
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
                            text = stringResource(R.string.state_empty_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = stringResource(R.string.state_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is PlaylistDetailUiState.Error -> {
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
                            onClick = { onAction(PlaylistDetailAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is PlaylistDetailUiState.Content -> {
                // If options sheet is active
                uiState.selectedSongForOptions?.let { selectedSong ->
                    PlaylistSongOptionsBottomSheet(
                        song = selectedSong,
                        isFavorite = uiState.isFavorite,
                        onDismissRequest = { onAction(PlaylistDetailAction.OnDismissSongOptions) },
                        onToggleFavorite = { onAction(PlaylistDetailAction.OnToggleFavoriteClick) },
                        onPlayNextClick = { onAction(PlaylistDetailAction.OnPlayNextClick(it)) },
                        onAddToQueueClick = { onAction(PlaylistDetailAction.OnAddToQueueClick(it)) },
                        onAddToOtherPlaylistClick = { onAction(PlaylistDetailAction.OnAddToOtherPlaylistClick(it)) },
                        onSongInfoClick = { onAction(PlaylistDetailAction.OnSongInfoClick(it)) },
                        onSetAsRingtoneClick = { onAction(PlaylistDetailAction.OnSetAsRingtoneClick(it)) },
                        onShareClick = { onAction(PlaylistDetailAction.OnShareSongClick(it)) },
                        onRemoveFromPlaylistClick = {
                            onAction(PlaylistDetailAction.OnDismissSongOptions)
                            onAction(PlaylistDetailAction.OnRemoveSongFromPlaylist(it))
                        }
                    )
                }

                if (uiState.isEditMode) {
                    // SCREEN 3: EDIT PLAYLIST
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                    ) {
                        item(key = "edit_header") {
                            PlaylistEditingHeader(
                                onDoneClick = { onAction(PlaylistDetailAction.OnSavePlaylistName) }
                            )
                        }

                        item(key = "edit_playlist_name") {
                            Spacer(modifier = Modifier.height(Dimens.spaceSm))
                            PlaylistNameInputField(
                                playlistName = uiState.editableTitle,
                                onPlaylistNameChange = { onAction(PlaylistDetailAction.OnPlaylistNameChange(it)) },
                                onDone = { onAction(PlaylistDetailAction.OnSavePlaylistName) }
                            )
                            Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        }

                        item(key = "reorder_header") {
                            PlaylistReorderHeader(
                                onReorderByClick = { onAction(PlaylistDetailAction.OnSortClick) }
                            )
                            Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        }

                        itemsIndexed(
                            items = uiState.songs,
                            key = { _, song -> song.id }
                        ) { _, song ->
                            PlaylistEditTrackItem(
                                song = song,
                                onRemoveClick = { onAction(PlaylistDetailAction.OnRemoveSongFromPlaylist(it)) },
                                modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding, vertical = 3.dp)
                            )
                        }

                        item(key = "delete_playlist_section") {
                            PlaylistDeleteButtonSection(
                                onDeleteClick = { onAction(PlaylistDetailAction.OnDeletePlaylistClick) }
                            )
                        }
                    }
                } else if (uiState.songs.isEmpty()) {
                    // SCREEN 2: EMPTY PLAYLIST
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                    ) {
                        item(key = "empty_hero_header") {
                            Spacer(modifier = Modifier.height(Dimens.spaceSm))
                            PlaylistEmptyHeroHeader(playlist = uiState.playlist)
                            Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        }

                        item(key = "empty_radar_card") {
                            PlaylistEmptyRadarCard(
                                onAddSongsClick = { onAction(PlaylistDetailAction.OnAddSongsClick) }
                            )
                            Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        }

                        if (uiState.quickAddSongs.isNotEmpty()) {
                            item(key = "quick_add_section") {
                                PlaylistQuickAddSection(
                                    quickAddSongs = uiState.quickAddSongs,
                                    onQuickAddSong = { onAction(PlaylistDetailAction.OnQuickAddSong(it)) },
                                    onScanAudioClick = { onAction(PlaylistDetailAction.OnScanAudioClick) }
                                )
                            }
                        }
                    }
                } else {
                    // SCREEN 1: PLAYLIST DETAIL WITH SONGS
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                    ) {
                        // Hero Header (Collage artwork, title, stats, action buttons)
                        item(key = "playlist_hero_header") {
                            Spacer(modifier = Modifier.height(Dimens.spaceSm))
                            PlaylistHeroHeader(
                                playlist = uiState.playlist,
                                songs = uiState.songs,
                                totalDurationFormatted = uiState.totalDurationFormatted,
                                onPlayAllClick = {
                                    if (uiState.songs.isNotEmpty()) {
                                        playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, 0))
                                    }
                                },
                                onShuffleClick = {
                                    if (uiState.songs.isNotEmpty()) {
                                        val maxIndex = uiState.songs.size - 1
                                        val randomPlayIndex = (0..maxIndex ).random()
                                        playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                                        playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, randomPlayIndex))
                                    }
                                },
                                onAddSongsClick = { onAction(PlaylistDetailAction.OnAddSongsClick) },
                                onEditPlaylistClick = { onAction(PlaylistDetailAction.OnEnterEditMode) }
                            )
                            Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        }

                        // Audio Tracks section header ("AUDIO TRACKS" + "Custom Order")
                        item(key = "playlist_tracks_header") {
                            PlaylistAudioTracksHeader(
                                showSortDropDown = showSortDropDown,
                                selectedSortOrder =selectedSortOrder,
                                onSortClick = { onAction(PlaylistDetailAction.OnSortClick) },
                                onSortSelect = {selectedSort->
                                    onAction(PlaylistDetailAction.OnSortSelect(selectedSort))
                                }
                            )
                            Spacer(modifier = Modifier.height(Dimens.spaceXs))
                        }

                        // Tracks list
                        itemsIndexed(
                            items = uiState.songs,
                            key = { _, song -> song.id }
                        ) { index, song ->
                            PlaylistTrackItem(
                                song = song,
                                isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying),
                                onSongClick = {
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, index))
                                },
                                onOptionsClick = { onAction(PlaylistDetailAction.OnSongOptionsClick(it)) },
                                modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================= PREVIEWS =================

private val samplePlaylist = PlaylistDetailUi(
    id = "1",
    title = "Night Drive",
    trackCount = 3,
    isFavorite = true
)

private val sampleSongs = listOf(
    Audio(id = 1L, uri = android.net.Uri.EMPTY, title = "Midnight City", artist = "M83", album = "Hurry Up, We're Dreaming", durationMs = 244000L),
    Audio(id = 2L, uri = android.net.Uri.EMPTY, title = "Wait", artist = "M83", album = "Hurry Up, We're Dreaming", durationMs = 345000L),
    Audio(id = 3L, uri = android.net.Uri.EMPTY, title = "Reunion", artist = "M83", album = "Hurry Up, We're Dreaming", durationMs = 235000L)
)

private val sampleContentState = PlaylistDetailUiState.Content(
    playlist = samplePlaylist,
    songs = sampleSongs,
    isFavorite = true,
    totalDurationFormatted = "1 hr 45 min"
)
