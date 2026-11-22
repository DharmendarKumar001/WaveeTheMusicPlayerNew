package com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import kotlin.math.roundToInt

@Composable
fun NowPlayingProgressScrubber(
    positionMs: Long,
    durationMs: Long,
    progress: Float,
    onSeekChange: (Long) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm)
    ) {
        // Track & Thumb Box
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        if (durationMs > 0 && size.width > 0) {
                            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                            onSeekChange((fraction * durationMs).toLong())
                            onSeekFinished()
                        }
                    }
                }
                .pointerInput(durationMs) {
                    detectDragGestures(
                        onDragEnd = { onSeekFinished() },
                        onDragCancel = { onSeekFinished() }
                    ) { change, _ ->
                        change.consume()
                        if (durationMs > 0 && size.width > 0) {
                            val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                            onSeekChange((fraction * durationMs).toLong())
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val totalWidthPx = constraints.maxWidth.toFloat()
            val thumbRadiusPx = with(density) { 7.dp.toPx() }
            val clampedProgress = progress.coerceIn(0f, 1f)

            // Background line track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(PillShape)
                    .background(Color(0x33FFFFFF))
            )

            // Active elapsed line track
            Box(
                modifier = Modifier
                    .fillMaxWidth(clampedProgress)
                    .height(4.dp)
                    .clip(PillShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )

            // Circular thumb indicator with lavender accent
            val thumbOffsetX = (clampedProgress * totalWidthPx - thumbRadiusPx).coerceIn(
                0f,
                (totalWidthPx - thumbRadiusPx * 2).coerceAtLeast(0f)
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetX.roundToInt(), 0) }
                    .size(14.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Time Row: Elapsed time on left, remaining time on right ("-1:33")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(positionMs),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
            Text(
                text = "-${formatDuration(remainingMs)}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
