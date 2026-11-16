package com.dharmendar.waveethemusicplayer.ui.screens.songs.components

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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.InnerCardShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun DeviceStorageCard(
    storageSizeText: String,
    itemCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val colors = WaveeTheme.customColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.cardBackground)
            .border(Dimens.borderHairline, colors.cardBorder, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.spaceMd, vertical = Dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Folder Icon in softly tinted rounded box
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(InnerCardShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = stringResource(R.string.cd_storage),
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceMd))

        // Title and Format indexing text
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.device_storage_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.device_storage_formats),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Storage size and item count on right
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = storageSizeText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.device_storage_items, itemCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
