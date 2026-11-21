package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components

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
import androidx.compose.material.icons.rounded.GraphicEq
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
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun PlaylistTrackItem(
    song: Audio,
    isPlaying: Boolean = false,
    isNew: Boolean = false,
    onSongClick: (Audio) -> Unit,
    onOptionsClick: (Audio) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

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
        // Leading Artwork (48dp x 48dp)
        Box(
            modifier = Modifier.size(Dimens.trackArtworkSize),
            contentAlignment = Alignment.Center
        ) {
            WaveeArtworkPlaceholder(
                modifier = Modifier.size(Dimens.trackArtworkSize),
                artworkUri = song.artworkUri,
                cornerRadius = 10.dp,
                gradientColors = listOf(Color(0xFF2C1E40), Color(0xFF1B1526))
            )

            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .size(Dimens.trackArtworkSize)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                        .background(Color(0x80000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = stringResource(R.string.cd_equalizer),
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        // Title and Subtitle line
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (isNew) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(Color(0xFF6B38D4))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.badge_new),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Duration & Artist: "M83 • 4:04"
                val totalSeconds = song.durationMs / 1000
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                val durationFormatted = "%d:%02d".format(minutes, seconds)

                val artistText = if (song.artist.isNotBlank()) "${song.artist} • $durationFormatted" else durationFormatted

                Text(
                    text = artistText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Quality Tag: "FLAC 24-bit" or "FLAC"
                Box(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(Color(0x334B3588))
                        .border(0.5.dp, Color(0x33FFFFFF), PillShape)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = stringResource(R.string.badge_flac_24bit),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        }

        // 3-dots more menu button
        IconButton(
            onClick = { onOptionsClick(song) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
