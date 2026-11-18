package com.dharmendar.waveethemusicplayer.ui.screens.home.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.theme.BadgeShape
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun RecentlyPlayedSongItem(
    modifier: Modifier = Modifier,
    song: Audio,
//    song: SongUi,
    isPlaying: Boolean = false,
    onSongClick: (Audio) -> Unit,
//    onSongClick: (SongUi) -> Unit,
    onOptionsClick: (Audio) -> Unit
//    onOptionsClick: (SongUi) -> Unit
) {
    val colors = WaveeTheme.customColors
//    val isPlaying = song.isPlaying

    val rootModifier = if (isPlaying) {
        modifier
            .fillMaxWidth()
            .height(Dimens.trackRowHeight)
            .clip(CardShape)
            .background(colors.activeTrackBackground)
            .border(Dimens.borderHairline, colors.cardBorder, CardShape)
            .clickable { onSongClick(song) }
            .padding(horizontal = Dimens.spaceMd, vertical = Dimens.spaceSm)
    } else {
        modifier
            .fillMaxWidth()
            .height(Dimens.trackRowHeight)
            .clip(CardShape)
            .clickable { onSongClick(song) }
            .padding(horizontal = Dimens.spaceMd, vertical = Dimens.spaceSm)
    }

    Row(
        modifier = rootModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Artwork or playing waveform indicator
        WaveeArtworkPlaceholder(
            modifier = Modifier.size(Dimens.trackArtworkSize),
            artworkUri = song.artworkUri,
            cornerRadius = 10.dp,
            showPlayingEqualizer = isPlaying,
            gradientColors = if (isPlaying) {
                listOf(Color(0xFF3B1E63), Color(0xFF1E1B2E))
            } else {
                listOf(Color(0xFF262736), Color(0xFF171722))
            }
        )

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        // Title and Artist • Album
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isPlaying) {
                    Spacer(modifier = Modifier.width(Dimens.spaceSm))
                    Box(
                        modifier = Modifier
                            .clip(BadgeShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.tag_playing),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                } else if (song.audioQuality != null) {
                    Spacer(modifier = Modifier.width(Dimens.spaceSm))
                    Box(
                        modifier = Modifier
                            .clip(BadgeShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = song.audioQuality,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${song.artist} • ${song.album}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Duration & relative time e.g. "4:04 \n Just now"
        Column(
            horizontalAlignment = Alignment.End
        ) {
            val totalSeconds = song.durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val durationFormatted = "%d:%02d".format(minutes, seconds)
            Text(
//                text = song.durationFormatted,
                text = durationFormatted,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (song.relativeTime != null) {
                Text(
                    text = song.relativeTime,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        // 3-dots more menu
        IconButton(
            onClick = { onOptionsClick(song) },
//            onClick = { onOptionsClick(song) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
