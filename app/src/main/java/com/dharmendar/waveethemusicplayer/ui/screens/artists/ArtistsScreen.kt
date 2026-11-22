package com.dharmendar.waveethemusicplayer.ui.screens.artists

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.SortDropDown
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_ARTISTS
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.artists.components.ArtistCard
import com.dharmendar.waveethemusicplayer.ui.screens.artists.components.MissingArtistCard
import com.dharmendar.waveethemusicplayer.ui.screens.artists.model.ArtistUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.PillShape
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ArtistsScreen(
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit,
    onNavigateToArtistDetail: (String) -> Unit = {},
    viewModel: ArtistsViewModel,
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ArtistsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is ArtistsEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }

                is ArtistsEvent.NavigateToArtistDetail -> {
                    onNavigateToArtistDetail(event.artistId)
                }
            }
        }
    }

    ArtistsContent(
        uiState = uiState,
        selectedSortOrder = selectedSortOrder,
        showSortOrderDropDown = viewModel.showSortDropDown,
        onAction = viewModel::onAction,
        onNavigateToCategory = onNavigateToCategory,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun ArtistsContent(
    modifier: Modifier = Modifier,
    uiState: ArtistsUiState,
    showSortOrderDropDown: Boolean = false,
    selectedSortOrder: SortOrder,
    onAction: (ArtistsAction) -> Unit,
    onNavigateToCategory: (Int) -> Unit,
    playbackViewModel: PlaybackViewModel,
) {
    val colors = WaveeTheme.customColors
    val playbackState by playbackViewModel.playbackState.collectAsState()
    val playbackUi by playbackViewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                HomeTopBar(
                    onSearchClick = { onAction(ArtistsAction.OnSearchClick) },
                    onSettingsClick = { onAction(ArtistsAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = TAB_INDEX_ARTISTS,
                    onCategorySelected = onNavigateToCategory
                )
            }
        },
        bottomBar = {
            if (playbackState.currentSong != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = Dimens.screenHorizontalPadding,
                            vertical = Dimens.spaceSm
                        )
                ) {
                    MiniPlayer(
                        songTitle = playbackState.currentSong ?: "",
                        songArtist = playbackState.artist ?: "",
                        artworkUri = playbackState.currentSongThumbnail,
                        isPlaying = playbackState.isPlaying,
                        progress = playbackUi.progress,
                        onPlayPauseClick = { playbackViewModel.onAction(PlaybackAction.OnPlayPauseClick) },
                        onPreviousClick = { playbackViewModel.onAction(PlaybackAction.OnPreviousClick) },
                        onNextClick = { playbackViewModel.onAction(PlaybackAction.OnNextClick) },
                        onQueueClick = {
                            playbackViewModel.onAction(
                                PlaybackAction.ToggleQueueSheet(
                                    !playbackUi.isQueueSheetVisible
                                )
                            )
                        },
                        onClick = { onAction(ArtistsAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is ArtistsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }

            is ArtistsUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Artists Found",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = "Scan your device storage to index audio artists.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is ArtistsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.state_error_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        Button(
                            onClick = { onAction(ArtistsAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is ArtistsUiState.Content -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = Dimens.screenHorizontalPadding,
                        end = Dimens.screenHorizontalPadding,
                        bottom = Dimens.spaceXxl
                    ),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceLg)
                ) {
                    // Header row: "Artists" + "114 Artists on device" + "Name (A–Z) v"
                    item(
                        key = "artists_header",
                        span = { GridItemSpan(2) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.spaceSm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.title_artists),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.subtitle_artists,
                                        uiState.totalArtistCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Sort pill: "Name (A-Z)"
                            Row(
                                modifier = Modifier
                                    .height(32.dp)
                                    .clip(PillShape)
                                    .background(colors.cardBackground)
                                    .border(Dimens.borderHairline, colors.cardBorder, PillShape)
                                    .clickable {
                                        onAction(ArtistsAction.OnSortClick)
                                    }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                SortDropDown(
                                    selectedSortOrder = selectedSortOrder,
                                    showSortOrderDropDown = showSortOrderDropDown,
                                    onDropDownClick = {onAction(ArtistsAction.OnSortClick)},
                                    onSelectClick = {selectSort->
                                        onAction(ArtistsAction.OnSortSelect(selectSort))
                                    }
                                )
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = stringResource(R.string.cd_sort),
                                    tint = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedSortOrder.toDisplayName(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Artists 2-column cards
                    itemsIndexed(
                        items = uiState.artists,
                        key = { _, artist -> artist.id }
                    ) { index, artist ->
                        val gradients = listOf(
                            listOf(Color(0xFF2A293B), Color(0xFF191823)),
                            listOf(Color(0xFF381F4B), Color(0xFF1D1426)),
                            listOf(Color(0xFF1E2843), Color(0xFF121826)),
                            listOf(Color(0xFF3A2B1D), Color(0xFF1F1610)),
                            listOf(Color(0xFF2D1E2D), Color(0xFF181018)),
                            listOf(Color(0xFF1E2F35), Color(0xFF10191D)),
                            listOf(Color(0xFF232533), Color(0xFF161720)),
                            listOf(Color(0xFF33202E), Color(0xFF1B1118))
                        )
                        val chosenGradient = gradients[index % gradients.size]
                        val isGeneric = artist.name.contains("The xx", ignoreCase = true)

                        ArtistCard(
                            artist = artist,
                            onClick = { onAction(ArtistsAction.OnArtistClick(artist)) },
                            artworkGradient = chosenGradient,
                            showGenericAvatar = isGeneric
                        )
                    }

                    // Missing an artist? banner across 2 columns at the bottom
                    item(
                        key = "missing_artist_card",
                        span = { GridItemSpan(2) }
                    ) {
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        MissingArtistCard(
                            onRescanClick = { onAction(ArtistsAction.OnRescanClick) }
                        )
                    }
                }
            }
        }
    }
}

// ================= PREVIEWS =================

private val sampleArtists = listOf(
    ArtistUi(id = "a1", name = "Arctic Monkeys", trackCount = 28),
    ArtistUi(id = "a2", name = "Daft Punk", trackCount = 54),
    ArtistUi(id = "a3", name = "Gorillaz", trackCount = 32),
    ArtistUi(id = "a4", name = "Tame Impala", trackCount = 41),
    ArtistUi(id = "a5", name = "Massive Attack", trackCount = 37),
    ArtistUi(id = "a6", name = "Radiohead", trackCount = 64),
    ArtistUi(id = "a7", name = "The xx", trackCount = 19),
    ArtistUi(id = "a8", name = "Bonobo", trackCount = 52)
)

private val sampleArtistsContentState = ArtistsUiState.Content(
    artists = sampleArtists,
    totalArtistCount = 114,
    sortOrder = "Name (A–Z)"
)

//@Preview(name = "Artists Content - Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
//@Composable
//fun ArtistsContentDarkPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = true) {
//        ArtistsContent(
//            uiState = sampleArtistsContentState,
//            onAction = {},
//            onNavigateToCategory = {}
//        )
//    }
//}
//
//@Preview(name = "Artists Content - Light", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
//@Composable
//fun ArtistsContentLightPreview() {
//    WaveeTheMusicPlayerTheme(darkTheme = false) {
//        ArtistsContent(
//            uiState = sampleArtistsContentState,
//            onAction = {},
//            onNavigateToCategory = {}
//        )
//    }
//}
