package com.dharmendar.waveethemusicplayer.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
fun LastAddedCard(
    song: Audio,
//    song: SongUi,
    onSongClick: (Audio) -> Unit,
//    onSongClick: (SongUi) -> Unit,
    onPlayClick: (Audio) -> Unit,
//    onPlayClick: (SongUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Box(
        modifier = modifier
            .width(Dimens.lastAddedCardWidth)
            .height(Dimens.lastAddedCardHeight)
            .clip(CardShape)
            .background(colors.cardBackground)
            .clickable { onSongClick(song) }
    ) {
        // Artwork Background
        WaveeArtworkPlaceholder(
            modifier = Modifier.fillMaxSize(),
            artworkUri = song.artworkUri,
            cornerRadius = 16.dp,
            gradientColors = listOf(
                Color(0xFF381A52),
                Color(0xFF1B1B2A),
                Color(0xFF121319)
            )
        )

        // Dark gradient scrim for legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Top tag badge: "ADDED TODAY"
//        if (song.addedBadge != null) {
//            Box(
//                modifier = Modifier
//                    .padding(Dimens.spaceMd)
//                    .clip(BadgeShape)
//                    .background(Color.Black.copy(alpha = 0.6f))
//                    .padding(horizontal = 8.dp, vertical = 4.dp)
//                    .align(Alignment.TopStart)
//            ) {
//                Text(
//                    text = song.addedBadge,
//                    style = MaterialTheme.typography.labelSmall.copy(
//                        fontWeight = FontWeight.Bold,
//                        letterSpacing = 0.8.sp
//                    ),
//                    color = Color.White.copy(alpha = 0.9f)
//                )
//            }
//        }

        // Circular Play Button floating on right
        Box(
            modifier = Modifier
                .padding(end = Dimens.spaceMd, bottom = 44.dp)
                .size(Dimens.heroPlayButtonSize)
                .clip(CircleShape)
                .background(colors.playButtonBackground)
                .clickable { onPlayClick(song) }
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

        // Song Title, Artist • Album, Quality Tag
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(Dimens.spaceMd)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${song.artist} • ${song.album}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (song.audioQuality != null) {
                    Spacer(modifier = Modifier.width(Dimens.spaceSm))
                    Text(
                        text = song.audioQuality,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
