package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsAction
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistDetailUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun PlaylistHeroHeader(
    playlist: PlaylistDetailUi,
    songs: List<Audio>,
    totalDurationFormatted: String,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onAddSongsClick: () -> Unit,
    onEditPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 2x2 Collage Artwork or Single Artwork Card (210dp x 210dp)
        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            val artworks = songs.mapNotNull { it.artworkUri }.distinct().take(4)

            if (artworks.size >= 4) {
                // 2x2 Artwork Collage
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f)) {
                        CollageImage(uri = artworks[0], modifier = Modifier.weight(1f))
                        CollageImage(uri = artworks[1], modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        CollageImage(uri = artworks[2], modifier = Modifier.weight(1f))
                        CollageImage(uri = artworks[3], modifier = Modifier.weight(1f))
                    }
                }
            } else if (playlist.artworkUri != null || artworks.isNotEmpty()) {
                val targetUri = playlist.artworkUri ?: artworks.firstOrNull()
                SubcomposeAsyncImage(
                    model = targetUri,
                    contentDescription = playlist.title,
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    },
                    error = {
                        PlaylistCollagePlaceholder(modifier = Modifier.fillMaxSize())
                    },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                PlaylistCollagePlaceholder(modifier = Modifier.fillMaxSize())
            }

            // Small bottom-right icon badge on collage
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(PillShape)
                    .background(Color(0x99000000))
                    .border(0.5.dp, Color(0x33FFFFFF), PillShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // Playlist Title: "Night Drive"
        Text(
            text = playlist.title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Subtitle line with "54 Songs • 1 hr 45 min • [Lossless FLAC]"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val stats = if (totalDurationFormatted.isNotBlank()) {
                "${songs.size} Songs • $totalDurationFormatted • "
            } else {
                "${songs.size} Songs • "
            }

            Text(
                text = stats,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Lossless FLAC badge
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(Color(0x26BBA4FF))
                    .border(0.5.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), PillShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.badge_lossless_flac),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // Action Buttons Row: Play (large), Shuffle, Add (+), Edit (pencil)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Play Button: Vibrant circular button (52dp)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.playButtonBackground)
                    .clickable(onClick = onPlayAllClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.action_play_all),
                    tint = colors.playButtonIcon,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceLg))

            // Shuffle Button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.cardBackground)
                    .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
                    .clickable(onClick = onShuffleClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = stringResource(R.string.action_shuffle),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            // Add to Playlist Button (+)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.cardBackground)
                    .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
                    .clickable(onClick = onAddSongsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.empty_playlist_title),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(Dimens.spaceMd))

            // Edit Button (pencil)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.cardBackground)
                    .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
                    .clickable(onClick = onEditPlaylistClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.title_edit_playlist),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PlaylistAudioTracksHeader(
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onSortClick: () -> Unit,
    onSortSelect:(SortOrder)-> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // "AUDIO TRACKS"
        Text(
            text = stringResource(R.string.section_audio_tracks),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // "Custom Order" button
        Column {
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .clickable(onClick = onSortClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = stringResource(R.string.sort_custom_order),
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = selectedSortOrder.toDisplayName(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.primaryContainer
                )
            }

            SortDropDown(
                showSortOrderDropDown = showSortDropDown,
                selectedSortOrder = selectedSortOrder,
                onDropDownClick = onSortClick,
                onSelectClick = { selectSortOrder ->
                    onSortClick()
                    onSortSelect(selectSortOrder)
                }
            )
        }
    }
}

@Composable
private fun CollageImage(
    uri: android.net.Uri,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = uri,
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF231E33))
            )
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF231E33))
            )
        }
    )
}

@Composable
private fun PlaylistCollagePlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF382352),
                        Color(0xFF201733),
                        Color(0xFF130E20)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(60.dp)
        )
    }
}
