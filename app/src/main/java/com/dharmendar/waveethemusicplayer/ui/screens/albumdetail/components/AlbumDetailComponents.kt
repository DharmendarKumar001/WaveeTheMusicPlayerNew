package com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.components.WaveeArtworkPlaceholder
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsAction
import com.dharmendar.waveethemusicplayer.ui.theme.CardShape
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme

@Composable
fun AlbumDetailTopBar(
    onBackClick: () -> Unit,
    onMoreOptionsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.topBarHeight)
            .padding(horizontal = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(Dimens.minTouchTarget)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceXs))

        Text(
            text = stringResource(R.string.title_album_details),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onMoreOptionsClick,
            modifier = Modifier.size(Dimens.minTouchTarget)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_more_options),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        // Circular profile avatar
        Box(
            modifier = Modifier
                .padding(end = Dimens.spaceSm)
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = stringResource(R.string.cd_profile),
                tint = Color(0xFF15161C),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AlbumHeroHeader(
    album: AlbumUi,
    songsCount: Int,
    totalDurationFormatted: String,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Centered Artwork Card (230dp x 230dp)
        Box(
            modifier = Modifier
                .size(230.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, RoundedCornerShape(20.dp))
        ) {
            if (album.artworkUri != null) {
                SubcomposeAsyncImage(
                    model = album.artworkUri,
                    contentDescription = album.title,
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
                        WaveeArtworkPlaceholder(
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = 20.dp,
                            gradientColors = listOf(Color(0xFF2C1E40), Color(0xFF1B1526))
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                WaveeArtworkPlaceholder(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 20.dp,
                    gradientColors = listOf(Color(0xFF2C1E40), Color(0xFF1B1526))
                )
            }

            // Top bar overlay inside card: subtle expand icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Bottom gradient overlay with album title, artist, and FLAC LOSSLESS badge
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x99000000),
                                Color(0xF2090A0F)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = album.artist,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // FLAC LOSSLESS badge
                    Row(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(Color(0x66000000))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.badge_lossless),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        // Large Album Title: "Hurry Up, We're Dreaming"
        Text(
            text = album.title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Artist Name: "M83"
        Text(
            text = album.artist,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
            color = MaterialTheme.colorScheme.primaryContainer,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Metadata line: "2011 • Electronic / Synthpop • 22 tracks, 1 hr 13 min"
        val genre = "Electronic / Synthpop"
        val metaText = if (album.year.isNotBlank() && album.year != "Local") {
            "${album.year} • $genre • $songsCount tracks, $totalDurationFormatted"
        } else {
            "$genre • $songsCount tracks, $totalDurationFormatted"
        }

        Text(
            text = metaText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AlbumActionButtonsBar(
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    isFavorite: Boolean,
    onToggleFavoriteClick: () -> Unit,
    isSavedToLibrary: Boolean,
    onToggleLibraryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Play All (Primary filled pill button)
        Row(
            modifier = Modifier
                .weight(1.3f)
                .height(44.dp)
                .clip(PillShape)
                .background(colors.playButtonBackground)
                .clickable(onClick = onPlayAllClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = colors.playButtonIcon,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_play_all),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.playButtonIcon
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Shuffle (Card surface pill button)
        Row(
            modifier = Modifier
                .weight(1.3f)
                .height(44.dp)
                .clip(PillShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                .clickable(onClick = onShuffleClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_shuffle),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Favorite Heart Button
        IconButton(
            onClick = onToggleFavoriteClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_favorite),
                tint = if (isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Library Checkmark Button
        IconButton(
            onClick = onToggleLibraryClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = stringResource(R.string.cd_library_check),
                tint = if (isSavedToLibrary) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AlbumTracksHeader(
    songsCount: Int,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onSortSelect:(SortOrder)-> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaveeTheme.customColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.section_tracks),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(Dimens.spaceSm))

        // Badge: "22 Songs"
        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(colors.cardBackground)
                .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$songsCount Songs",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Album Order sort button
        Column {
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .clickable(onClick = onSortClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                    contentDescription = stringResource(R.string.cd_sort),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = selectedSortOrder.toDisplayName(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SortDropDown(
                showSortOrderDropDown = showSortDropDown,
                selectedSortOrder = selectedSortOrder,
                onDropDownClick = onSortClick
                ,
                onSelectClick = { selectSort ->
                    onSortClick()
                    onSortSelect(selectSort)
                }
            )
        }
    }
}

@Composable
fun AlbumTrackItem(
    trackNumber: Int,
    song: Audio,
    onSongClick: (Audio) -> Unit,
    onOptionsClick: (Audio) -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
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
            .padding(end = Dimens.spaceSm)
    } else {
        modifier
            .fillMaxWidth()
            .height(Dimens.trackRowHeight)
            .clip(CardShape)
            .clickable { onSongClick(song) }
            .padding(horizontal = Dimens.spaceMd)
    }

    Row(
        modifier = rootModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Active indicator vertical bar on the very left
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(0.6f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            Spacer(modifier = Modifier.width(Dimens.spaceMd))
        }

        // Track number (e.g. "01") or equalizer icon when playing
        Box(
            modifier = Modifier.width(28.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (isPlaying) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "%02d".format(trackNumber),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(Dimens.spaceXs))

        // Title and Artist
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                // "NOW" badge if currently playing
                if (isPlaying) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.badge_now),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp
                            ),
                            color = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Duration (e.g. "5:22")
        val totalSeconds = song.durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val durationFormatted = "%d:%02d".format(minutes, seconds)

        Text(
            text = durationFormatted,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isPlaying) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 3-dots more menu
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
