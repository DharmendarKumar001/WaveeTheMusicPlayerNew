package com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.unit.sp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun AddSongsTrackItem(
    song: Audio,
    isSelected: Boolean,
    isAlreadyAdded: Boolean,
    onToggleSelect: (Audio) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    val rowBackground = when {
        isSelected -> colors.activeTrackBackground
        isAlreadyAdded -> Color.Transparent
        else -> Color.Transparent
    }

    val alpha = if (isAlreadyAdded) 0.5f else 1f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.trackRowHeight)
            .clip(CardShape)
            .background(rowBackground)
            .clickable(enabled = !isAlreadyAdded) { onToggleSelect(song) }
            .padding(horizontal = Dimens.spaceMd, vertical = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Leading Artwork thumbnail
        WaveeArtworkPlaceholder(
            modifier = Modifier.size(Dimens.smallTrackArtworkSize),
            artworkUri = song.artworkUri,
            cornerRadius = 8.dp,
            gradientColors = listOf(Color(0xFF2C1E40), Color(0xFF1B1526))
        )

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        // Title and Subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            val totalSeconds = song.durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val durationFormatted = "%d:%02d".format(minutes, seconds)

            val subtitleText = if (song.artist.isNotBlank()) "${song.artist} • $durationFormatted" else durationFormatted

            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Trailing Checkbox or "ALREADY ADDED" badge
        when {
            isAlreadyAdded -> {
                Box(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(Color(0x26FFFFFF))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.already_added),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            isSelected -> {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = colors.playButtonIcon,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0x66FFFFFF), CircleShape)
                )
            }
        }
    }
}
