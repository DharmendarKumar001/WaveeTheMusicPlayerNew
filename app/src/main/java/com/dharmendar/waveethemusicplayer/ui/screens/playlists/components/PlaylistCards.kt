package com.dharmendar.waveethemusicplayer.ui.screens.playlists.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi
import com.dharmendar.waveethemusicplayer.ui.theme.BadgeShape
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun CreatePlaylistCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(CardShape)
            .background(colors.cardBackground)
            .border(Dimens.borderHairline, colors.cardBorder, CardShape)
            .clickable(onClick = { onClick() }),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Plus inside a subtle circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_create_playlist),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(Dimens.spaceMd))

            Text(
                text = stringResource(R.string.action_create_new),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(R.string.label_tap_to_start_mix),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PlaylistItemCard(
    playlist: PlaylistUi,
    onPlaylistClick: (PlaylistUi) -> Unit,
    onPlayClick: (PlaylistUi) -> Unit,
    onOptionsClick: (PlaylistUi) -> Unit,
    modifier: Modifier = Modifier,
    artworkGradient: List<Color> = listOf(Color(0xFF2E243F), Color(0xFF1E1929))
) {
    val colors = WaveeTheme.customColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPlaylistClick(playlist) }
    ) {
        // Square Artwork Card with play button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CardShape)
        ) {
            WaveeArtworkPlaceholder(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 16.dp,
                gradientColors = artworkGradient
            )

            // Optional Quality Tag (e.g. FLAC) on top left
//            if (playlist.qualityTag != null) {
//                Box(
//                    modifier = Modifier
//                        .padding(Dimens.spaceSm)
//                        .clip(BadgeShape)
//                        .background(Color.Black.copy(alpha = 0.6f))
//                        .padding(horizontal = 6.dp, vertical = 2.dp)
//                        .align(Alignment.TopStart)
//                ) {
//                    Text(
//                        text = playlist.qualityTag,
//                        style = MaterialTheme.typography.labelSmall.copy(
//                            fontWeight = FontWeight.Bold,
//                            fontSize = 9.sp
//                        ),
//                        color = Color.White
//                    )
//                }
//            }

            // Floating Play Pill Button on bottom right
            Box(
                modifier = Modifier
                    .padding(Dimens.spaceSm)
                    .size(Dimens.heroPlayButtonSize)
                    .clip(CircleShape)
                    .background(colors.playButtonBackground)
                    .clickable { onPlayClick(playlist) }
                    .align(Alignment.BottomEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play),
                    tint = colors.playButtonIcon,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        // Title and 3-dots row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = { onOptionsClick(playlist) },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Subtitle e.g. "112 tracks"
//        Text(
//            text = playlist.trackCountFormatted,
//            style = MaterialTheme.typography.bodySmall,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            maxLines = 1,
//            overflow = TextOverflow.Ellipsis
//        )
    }
}
