package com.dharmendar.waveethemusicplayer.ui.screens.queue

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.playback.AudioPlaybackState
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackUiState
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.queue.components.QueueAutoplayCard
import com.dharmendar.waveethemusicplayer.ui.screens.queue.components.QueueNowPlayingCard
import com.dharmendar.waveethemusicplayer.ui.screens.queue.components.QueueSectionHeader
import com.dharmendar.waveethemusicplayer.ui.screens.queue.components.QueueTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.queue.components.QueueTrackItem
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.time.Duration.Companion.milliseconds

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun QueueBottomSheet(
//    modifier: Modifier = Modifier,
//    onDismiss: () -> Unit,
//    viewModel: QueueViewModel = hiltViewModel(),
//    playbackViewModel: PlaybackViewModel,
//) {
//    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
//    val playbackUi by playbackViewModel.uiState.collectAsStateWithLifecycle()
//    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle(
//        initialValue = AudioPlaybackState()
//    )
//    val context = LocalContext.current
//    val scope = rememberCoroutineScope()
//    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//
//    var dragList by remember { mutableStateOf<List<Audio>?>(null) }
//    var isDragging by remember { mutableStateOf(false) }
//
//    // Sync queue from playback if available (ignore while actively dragging)
//    LaunchedEffect(playbackUi.queue, playbackState.currentSongId, isDragging) {
//        if (isDragging) return@LaunchedEffect
//        if (playbackUi.queue.isNotEmpty()) {
//            viewModel.syncQueueFromPlayback(
//                queue = playbackUi.queue,
//                currentSongId = playbackState.currentSongId
//            )
//        }
//    }
//
//    // Dismiss with smooth reverse animation to reveal back screen gradually
//    val dismissWithAnimation: () -> Unit = {
//        scope.launch {
//            sheetState.hide()
//        }.invokeOnCompletion {
//            if (!sheetState.isVisible) {
//                onDismiss()
//            }
//        }
//    }
//
//    LaunchedEffect(Unit) {
//        viewModel.events.collectLatest { event ->
//            when (event) {
//                is QueueEvent.ShowToast -> {
//                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
//                }
//
//                is QueueEvent.Dismiss -> {
//                    dismissWithAnimation()
//                }
//            }
//        }
//    }
//
//    LaunchedEffect(uiState.upNextSongs, isDragging) {
//        if (isDragging) return@LaunchedEffect
//        val override = dragList ?: return@LaunchedEffect
//        if (override.map { it.id } != uiState.upNextSongs.map { it.id }) {
//            delay(500.milliseconds)
//        }
//        dragList = null
//    }
//
//
//        QueueContent(
//            uiState = uiState,
//            playbackUi = playbackUi,
//            playbackState = playbackState,
//            ac= viewModel::onAction,
//            playbackViewModel:: = playbackViewModel::onAction,
//            onDismissClick = dismissWithAnimation,
//            dragList = dragList,
////            isDragging = isDragging,
//            onDragChange = { newIsDragging -> isDragging = newIsDragging },
//            updateDragList = { newDragList -> dragList = newDragList },
//            modifier = Modifier.fillMaxSize()
//        )
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueContent(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    viewModel: QueueViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackUi by playbackViewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle(
        initialValue = AudioPlaybackState()
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var dragList by remember { mutableStateOf<List<Audio>?>(null) }
    var isDragging by remember { mutableStateOf(false) }

    // Sync queue from playback if available (ignore while actively dragging)
    LaunchedEffect(playbackUi.queue, isDragging) {
        if (isDragging) return@LaunchedEffect
        if (playbackUi.queue.isNotEmpty()) {
            viewModel.syncQueueFromPlayback(
                queue = playbackUi.queue
            )
        }
    }

    // Dismiss with smooth reverse animation to reveal back screen gradually
    val dismissWithAnimation: () -> Unit = {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                onDismiss()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is QueueEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is QueueEvent.Dismiss -> {
                    dismissWithAnimation()
                }
            }
        }
    }

    LaunchedEffect(uiState.upNextSongs, isDragging) {
        if (isDragging) return@LaunchedEffect
        val override = dragList ?: return@LaunchedEffect
        if (override.map { it.id } != uiState.upNextSongs.map { it.id }) {
            delay(500.milliseconds)
        }
        dragList = null
    }
    
    val lazyListState = rememberLazyListState()
//    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
//        val fromIndex = from.index
//        val toIndex = to.index
//        viewModel::(QueueAction.OnMoveSong(fromIndex, toIndex))
//        playbackViewModel::(PlaybackAction.MoveMusicIndex(from = fromIndex, to = toIndex))
//    }

    //My

    val hapticFeedback = LocalHapticFeedback.current
    val displayList = dragList ?: uiState.upNextSongs

    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val current = (dragList ?: uiState.upNextSongs).toMutableList()
        val fromIndex = current.indexOfFirst { it.id == from.key }
        val toIndex = current.indexOfFirst { it.id == to.key }

        if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
            // 1) update the UI instantly
            val item = current.removeAt(fromIndex)
            current.add(toIndex, item)
            dragList = current

            // 2) update the queue state in QueueViewModel
            viewModel.onAction(QueueAction.OnMoveSong(fromIndex, toIndex))

            // 3) tell the player about this swap via PlaybackViewModel
            playbackViewModel.onAction(PlaybackAction.MoveMusicIndex(from = fromIndex, to = toIndex))

            hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    // End

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Top Bar
            QueueTopBar(
                onDismissClick = dismissWithAnimation,
                onMoreOptionsClick = { viewModel.onAction(QueueAction.OnMoreOptions) }
            )

            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
            ) {
                // NOW PLAYING Section
                item(key = "now_playing_card") {
                    val isFavorite = uiState.upNextSongs.find { it.id == playbackState.currentSongId }?.isFavorite ?: false
                    QueueNowPlayingCard(
                        songTitle = playbackState.currentSong.orEmpty(),
                        artist = playbackState.artist.orEmpty(),
                        album = "",
                        artworkUri = playbackState.currentSongThumbnail,
                        sourceName = uiState.sourcePlaylistTitle,
                        qualityTag = uiState.qualityTag,
                        isFavorite = isFavorite,
                        progress = playbackUi.progress,
                        currentPositionMs = playbackUi.displayPositionMs,
                        durationMs = playbackState.duration,
                        onToggleFavorite = { viewModel.onAction(QueueAction.OnToggleFavorite) },
                        onSeekTo = {
                            playbackViewModel.onAction(PlaybackAction.SeekChange(it))
                            playbackViewModel.onAction(PlaybackAction.SeekFinished)
                        }
                    )
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))
                }

                // UP NEXT Section Header
                item(key = "up_next_header") {
                    QueueSectionHeader(
                        count = uiState.upNextCount,
                        durationFormatted = uiState.upNextDurationFormatted,
                        onShuffleClick = {
                            viewModel.onAction(QueueAction.OnShuffleQueue)
                            playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                        },
                        onClearClick = {
                            viewModel.onAction(QueueAction.OnClearQueue)
                            playbackViewModel.onAction(PlaybackAction.ClearQueue)
                        }
                    )
                    Spacer(modifier = Modifier.height(Dimens.spaceXs))
                }

                // Reorderable Queue Track Items
                if (uiState.upNextSongs.isEmpty()) {
                    item(key = "empty_queue") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.spaceXl),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.queue_empty_title),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = displayList,
//                    items = uiState.upNextSongs,
                        key = { it.id }
                    ) { song ->
                        ReorderableItem(
                            state = reorderableState,
                            key = song.id
                        ) { isItemDragging ->
                            QueueTrackItem(
                                song = song,
                                isDragging = isItemDragging,
                                isPlaying = (song.id == playbackState.currentSongId),
                                onClick = {
                                    val targetIndex = displayList.indexOfFirst { it.id == song.id }
                                    if (targetIndex >= 0) {
                                        playbackViewModel.onAction(
                                            PlaybackAction.SeekToQueueIndex(targetIndex)
                                        )
                                    }
                                },
                                handleModifier = Modifier.draggableHandle(
                                    onDragStarted = {
                                       isDragging = true
                                    },
                                    onDragStopped = {
                                        isDragging = false
                                    }
                                ),
                                modifier = Modifier.padding(horizontal = Dimens.spaceSm)
                            )
                        }
                    }
                }

                // Bottom Autoplay Card
                item(key = "autoplay_card") {
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))
                    QueueAutoplayCard(
                        isEnabled = uiState.isAutoplayEnabled,
                        onToggle = { viewModel.onAction(QueueAction.OnToggleAutoplay(it)) }
                    )
                }
            }
        }
    }
}


//private val sampleQueueSongs = listOf(
//    Audio(id = 1L, uri = android.net.Uri.EMPTY, title = "Solar Sailer", artist = "Daft Punk", album = "TRON: Legacy", durationMs = 162000L),
//    Audio(id = 2L, uri = android.net.Uri.EMPTY, title = "Starálfur", artist = "Sigur Rós", album = "Ágætis byrjun", durationMs = 407000L),
//    Audio(id = 3L, uri = android.net.Uri.EMPTY, title = "Intro", artist = "The xx", album = "xx", durationMs = 127000L),
//    Audio(id = 4L, uri = android.net.Uri.EMPTY, title = "Do I Wanna Know?", artist = "Arctic Monkeys", album = "AM", durationMs = 272000L),
//    Audio(id = 5L, uri = android.net.Uri.EMPTY, title = "Resonance", artist = "HOME", album = "Odyssey", durationMs = 212000L),
//    Audio(id = 6L, uri = android.net.Uri.EMPTY, title = "Dayvan Cowboy", artist = "Boards of Canada", album = "The Campfire Headphase", durationMs = 301000L),
//    Audio(id = 7L, uri = android.net.Uri.EMPTY, title = "Instant Crush", artist = "Daft Punk", album = "RAM", durationMs = 337000L),
//    Audio(id = 8L, uri = android.net.Uri.EMPTY, title = "Kite", artist = "Tycho", album = "Dive", durationMs = 254000L),
//    Audio(id = 9L, uri = android.net.Uri.EMPTY, title = "Awake", artist = "Tycho", album = "Awake", durationMs = 283000L),
//    Audio(id = 10L, uri = android.net.Uri.EMPTY, title = "Borderline", artist = "Tame Impala", album = "The Slow Rush", durationMs = 237000L)
//)
//
//@Preview(showBackground = true, backgroundColor = 0xFF121319)
//@Composable
//private fun QueueContentPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = true) {
//        QueueContent(
//            uiState = QueueUiState(
//                upNextSongs = sampleQueueSongs,
//                sourcePlaylistTitle = "Synthwave Mix",
//                isFavorite = true,
//                isAutoplayEnabled = true
//            ),
//            playbackUi = PlaybackUiState(
//                positionMs = 105000L,
//                dragPositionMs = null
//            ),
//            playbackState = AudioPlaybackState(
//                currentSong = "Midnight City",
//                artist = "M83 • Hurry Up, We're Dreaming",
//                duration = 244000L,
//                isPlaying = true
//            ),
//            viewModel:: = {},
//            playbackViewModel:: = {},
//            onDismissClick = {}
//        )
//    }
//}
