package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSongOptionsBottomSheet(
    song: Audio,
    isFavorite: Boolean = false,
    onDismissRequest: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayNextClick: (Audio) -> Unit,
    onAddToQueueClick: (Audio) -> Unit,
    onAddToOtherPlaylistClick: (Audio) -> Unit,
    onSongInfoClick: (Audio) -> Unit,
    onSetAsRingtoneClick: (Audio) -> Unit,
    onShareClick: (Audio) -> Unit,
    onRemoveFromPlaylistClick: (Audio) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = WaveeTheme.customColors

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        },
        containerColor = Color(0xFF1E1F27),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.screenHorizontalPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Song Header Card: Artwork, Title with checkmark, Subtitle, Badges, Heart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF262732))
                    .padding(Dimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Artwork thumbnail
                WaveeArtworkPlaceholder(
                    modifier = Modifier.size(54.dp),
                    artworkUri = song.artworkUri,
                    cornerRadius = 10.dp,
                    gradientColors = listOf(Color(0xFF2C1E40), Color(0xFF1B1526))
                )

                Spacer(modifier = Modifier.width(Dimens.spaceMd))

                // Title + Badges
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (song.album.isNotBlank()) "${song.artist} • ${song.album}" else song.artist,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Badges row: "24-bit FLAC", "Lossless"
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(Color(0x334B3588))
                                .border(0.5.dp, Color(0x33FFFFFF), PillShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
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

                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(Color(0x1AFFFFFF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Lossless",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 9.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Heart favorite button
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x1AFFFFFF))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimens.spaceLg))

            // Action List Items
            OptionItemRow(
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                title = stringResource(R.string.sheet_play_next),
                subtitle = stringResource(R.string.sheet_play_next_desc),
                onClick = { onPlayNextClick(song) }
            )

            OptionItemRow(
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                title = stringResource(R.string.sheet_add_to_queue),
                subtitle = stringResource(R.string.sheet_add_to_queue_desc),
                onClick = { onAddToQueueClick(song) }
            )

            OptionItemRow(
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                title = stringResource(R.string.sheet_add_to_other_playlist),
                subtitle = stringResource(R.string.sheet_add_to_other_playlist_desc),
                onClick = { onAddToOtherPlaylistClick(song) }
            )

            OptionItemRow(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.sheet_song_info),
                subtitle = stringResource(R.string.sheet_song_info_desc),
                onClick = { onSongInfoClick(song) }
            )

            OptionItemRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.sheet_set_ringtone),
                subtitle = stringResource(R.string.sheet_set_ringtone_desc),
                onClick = { onSetAsRingtoneClick(song) }
            )

            OptionItemRow(
                icon = Icons.Rounded.Share,
                title = stringResource(R.string.sheet_share),
                subtitle = stringResource(R.string.sheet_share_desc),
                onClick = { onShareClick(song) }
            )

            // Remove from this playlist (Red Error Tint)
            OptionItemRow(
                icon = Icons.Rounded.DeleteOutline,
                title = stringResource(R.string.sheet_remove_playlist),
                subtitle = stringResource(R.string.sheet_remove_playlist_desc),
                isDestructive = true,
                onClick = { onRemoveFromPlaylistClick(song) }
            )

            Spacer(modifier = Modifier.height(Dimens.spaceLg))
        }
    }
}

@Composable
private fun OptionItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.spaceSm, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isDestructive) Color(0x2EFF3B30) else Color(0x1AFFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = if (isDestructive) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
