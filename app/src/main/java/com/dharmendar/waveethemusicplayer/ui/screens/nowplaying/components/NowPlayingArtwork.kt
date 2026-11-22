package com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun NowPlayingArtwork(
    artworkUri: Uri?,
    modifier: Modifier = Modifier,
) {
    val colors = WaveeTheme.customColors
    val cornerRadius = 24.dp
    val artworkShape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // Shadow & Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(elevation = 20.dp, shape = artworkShape, spotColor = Color(0x66000000))
                .clip(artworkShape)
                .background(Color(0xFF1E1F26))
                .border(Dimens.borderHairline, colors.cardBorder, artworkShape)
        ) {
            WaveeArtworkPlaceholder(
                artworkUri = artworkUri,
                cornerRadius = cornerRadius,
                modifier = Modifier.fillMaxSize(),
                gradientColors = listOf(Color(0xFF2C2245), Color(0xFF15161E), Color(0xFF1A1F30))
            )
        }
    }
}
