package com.dharmendar.waveethemusicplayer.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

/**
 * Persistent floating mini-player dock driven by [PlaybackViewModel].
 *
 * @param songTitle Title of currently playing audio.
 * @param songArtist Artist name of currently playing audio.
 * @param artworkUri Optional artwork URI.
 * @param isPlaying Playback state.
 * @param progress Playback progress in [0f..1f].
 */
@Composable
fun MiniPlayer(
    songTitle: String,
    songArtist: String,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
    artworkUri: Uri? = null,
    onClick: () -> Unit = {}
) {
    val colors = WaveeTheme.customColors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.miniPlayerBackground)
            .border(Dimens.borderHairline, colors.miniPlayerBorder, CardShape)
            .clickable(onClick = onClick)
    ) {
        // 2dp progress hairline at the top edge
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(Dimens.progressBarHeight)
                .background(colors.dotAccent)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spaceMd, vertical = Dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork / Vinyl Placeholder

            WaveeArtworkPlaceholder(
                modifier = Modifier.size(Dimens.miniPlayerArtworkSize),
                artworkUri = artworkUri,
                cornerRadius = 8.dp,
                gradientColors = listOf(Color(0xFF2E3142), Color(0xFF1B1C26))
            )

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            // Title & Artist
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = songTitle.ifEmpty { stringResource(R.string.app_name) },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = songArtist.ifEmpty { "Unknown Artist" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Previous button
            IconButton(onClick = onPreviousClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_previous),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Play/Pause circular button
            Box(
                modifier = Modifier
                    .size(Dimens.miniPlayerPlayButtonSize)
                    .clip(CircleShape)
                    .background(colors.playButtonBackground)
                    .clickable(onClick = onPlayPauseClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                    tint = colors.playButtonIcon,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Next button
            IconButton(onClick = onNextClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_next),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Queue button
            IconButton(onClick = onQueueClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.QueueMusic,
                    contentDescription = stringResource(R.string.cd_queue),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
