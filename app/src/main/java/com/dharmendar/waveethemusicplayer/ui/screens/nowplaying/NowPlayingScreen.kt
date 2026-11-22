package com.dharmendar.waveethemusicplayer.ui.screens.nowplaying

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.playback.AudioPlaybackState
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackUiState
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingArtwork
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingControlsRow
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingHeader
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingInfoRow
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingProgressScrubber
import com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components.NowPlayingTopBar
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NowPlayingScreen(
    onNavigateBack: () -> Unit,
    onNavigateToQueue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NowPlayingViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackUi by playbackViewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle(
        initialValue = AudioPlaybackState(),
    )
    val context = LocalContext.current

    // Sync current playing song details to NowPlayingViewModel
    LaunchedEffect(playbackState.currentSongId, playbackState.currentSong) {
        viewModel.updateCurrentSong(
            songId = playbackState.currentSongId,
            albumName = null,
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                NowPlayingEvent.Collapse -> onNavigateBack()
                NowPlayingEvent.OpenQueue -> onNavigateToQueue()
                is NowPlayingEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    NowPlayingContent(
        uiState = uiState,
        playbackUi = playbackUi,
        playbackState = playbackState,
        onAction = viewModel::onAction,
        onPlaybackAction = playbackViewModel::onAction,
        modifier = modifier
    )
}

@Composable
fun NowPlayingContent(
    uiState: NowPlayingUiState,
    playbackUi: PlaybackUiState,
    playbackState: AudioPlaybackState,
    onAction: (NowPlayingAction) -> Unit,
    onPlaybackAction: (PlaybackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
    ) {
        // Top Bar: Collapse arrow, "NOW PLAYING", Queue icon
        NowPlayingTopBar(
            onCollapseClick = { onAction(NowPlayingAction.OnCollapseClick) },
            onQueueClick = { onAction(NowPlayingAction.OnQueueClick) }
        )

        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        // Subtitle: "PLAYING FROM ALBUM" and Album name
        NowPlayingHeader(
            albumTitle = uiState.albumTitle
        )

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        // Large Album Art with rounded corners and subtle shadow
        NowPlayingArtwork(
            artworkUri = playbackState.currentSongThumbnail
        )

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        // Song title, artist, audio quality pill tag, and favorite heart button
        NowPlayingInfoRow(
            title = playbackState.currentSong.orEmpty(),
            artist = playbackState.artist.orEmpty(),
            audioQualityTag = uiState.audioQualityTag,
            isFavorite = uiState.isFavorite,
            onToggleFavorite = { onAction(NowPlayingAction.OnToggleFavorite) }
        )

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        // Progress bar scrubber with interactive seek and elapsed/remaining time
        NowPlayingProgressScrubber(
            positionMs = playbackUi.displayPositionMs,
            durationMs = playbackState.duration,
            progress = playbackUi.progress,
            onSeekChange = { onPlaybackAction(PlaybackAction.SeekChange(it)) },
            onSeekFinished = { onPlaybackAction(PlaybackAction.SeekFinished) }
        )

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        // Primary controls row: Shuffle, Previous, Play/Pause, Next, Repeat
        NowPlayingControlsRow(
            isPlaying = playbackState.isPlaying,
            isShuffle = playbackState.isShuffle,
            repeatMode = playbackState.repeatMode,
            onPlayPauseClick = { onPlaybackAction(PlaybackAction.OnPlayPauseClick) },
            onPreviousClick = { onPlaybackAction(PlaybackAction.OnPreviousClick) },
            onNextClick = { onPlaybackAction(PlaybackAction.OnNextClick) },
            onToggleShuffle = { onPlaybackAction(PlaybackAction.ToggleShuffle) },
            onToggleRepeat = { onPlaybackAction(PlaybackAction.RepeatToggle) }
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121319)
@Composable
fun NowPlayingContentPreview() {
    WaveeTheMusicPlayerTheme(darkTheme = true) {
        NowPlayingContent(
            uiState = NowPlayingUiState(
                albumTitle = "Hurry Up, We're Dreaming",
                isFavorite = true,
                audioQualityTag = "• FLAC • 24-bit / 96kHz • Lossless"
            ),
            playbackUi = PlaybackUiState(
                positionMs = 151000L,
                dragPositionMs = null
            ),
            playbackState = AudioPlaybackState(
                currentSong = "Midnight City",
                artist = "M83",
                duration = 244000L,
                isPlaying = false,
                isShuffle = false
            ),
            onAction = {},
            onPlaybackAction = {}
        )
    }
}
