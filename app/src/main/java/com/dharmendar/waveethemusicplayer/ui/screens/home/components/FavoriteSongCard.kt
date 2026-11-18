package com.dharmendar.waveethemusicplayer.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.VinylBlack

@Composable
fun FavoriteSongCard(
    song: Audio,
//    song: SongUi,
    onSongClick: (Audio) -> Unit,
//    onSongClick: (SongUi) -> Unit,
    onFavoriteClick: (Audio) -> Unit,
//    onFavoriteClick: (SongUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(Dimens.favoriteArtworkSize + 16.dp)
            .clickable { onSongClick(song) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Overlapping Vinyl Disc + Artwork Card
        Box(
            modifier = Modifier
                .width(Dimens.favoriteArtworkSize + 16.dp)
                .height(Dimens.favoriteArtworkSize)
        ) {
            // Vinyl peek circle on the right edge
            Box(
                modifier = Modifier
                    .size(Dimens.favoriteArtworkSize - 8.dp)
                    .offset(x = 18.dp, y = 4.dp)
                    .clip(CircleShape)
                    .background(VinylBlack)
            )

            // Main Artwork
            WaveeArtworkPlaceholder(
                modifier = Modifier
                    .size(Dimens.favoriteArtworkSize)
                    .align(Alignment.CenterStart),
                artworkUri = song.artworkUri,
                cornerRadius = 14.dp,
                gradientColors = listOf(
                    Color(0xFF263259),
                    Color(0xFF4C274E)
                )
            )

            // Heart icon on top right of artwork
            Box(
                modifier = Modifier
                    .size(Dimens.minTouchTarget)
                    .align(Alignment.TopEnd)
                    .offset(x = (-12).dp)
                    .clickable { onFavoriteClick(song) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (song.isFavorite) Color.White else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceSm))

        // Title
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Artist
        Text(
            text = song.artist,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        // Plays Pill: ★ 118 plays
        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${song.playCount} plays",
//                    text = song.playCountFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
