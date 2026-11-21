package com.dharmendar.waveethemusicplayer.ui.screens.addsongs

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsAlphabetIndex
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsBottomBar
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsEmptyDeviceView
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsFilterChips
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsSearchBar
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.DestinationPlaylistCard
import com.dharmendar.waveethemusicplayer.ui.screens.addsongs.components.AddSongsTrackItem
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistDetailUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSongsBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddSongsViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AddSongsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is AddSongsEvent.SongsAdded -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is AddSongsEvent.Dismiss -> {
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxSize()
    ) {
        AddSongsContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AddSongsContent(
    uiState: AddSongsUiState,
    onAction: (AddSongsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (uiState) {
            is AddSongsUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }

            is AddSongsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is AddSongsUiState.Content -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top Bar
                    AddSongsTopBar(
                        onDismissClick = { onAction(AddSongsAction.OnDismiss) },
                        onProfileClick = { onAction(AddSongsAction.OnProfileClick) }
                    )

                    if (uiState.isEmptyDevice) {
                        // Empty device state (Screen 5)
                        AddSongsEmptyDeviceView(
                            onRescanClick = { onAction(AddSongsAction.OnScanAudioClick) },
                            onSelectFolderClick = { onAction(AddSongsAction.OnSelectStorageFolderClick) }
                        )
                    } else {
                        // Selection header or Destination playlist card
                        if (uiState.selectedCount > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.screenHorizontalPadding, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${uiState.selectedCount} selected • ${stringResource(R.string.tap_to_toggle)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                TextButton(
                                    onClick = { onAction(AddSongsAction.OnClearSelection) },
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.clear_all),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    )
                                }
                            }
                        } else {
                            DestinationPlaylistCard(playlist = uiState.playlist)
                            Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        }

                        // Search Bar
                        AddSongsSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = { onAction(AddSongsAction.OnSearchQueryChange(it)) },
                            onClearClick = { onAction(AddSongsAction.OnClearSearch) }
                        )

                        // Filter Chips
                        AddSongsFilterChips(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelect = { onAction(AddSongsAction.OnFilterSelect(it)) }
                        )

                        // Content List with optional alphabet rail
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (uiState.filteredSongs.isEmpty()) {
                                // No search results card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Dimens.spaceXxl),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFF1E1F26))
                                            .padding(Dimens.spaceLg)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.no_songs_found_for_query,
                                                uiState.searchQuery
                                            ),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                                        Text(
                                            text = stringResource(R.string.no_songs_found_query_desc),
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = Dimens.spaceSm,
                                        end = 28.dp, // room for alphabet index
                                        bottom = 90.dp // room for floating bottom bar
                                    )
                                ) {
                                    if (uiState.searchQuery.isNotBlank()) {
                                        item(key = "search_header") {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = Dimens.spaceSm, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.matches_in_library,
                                                        uiState.filteredSongs.size
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        letterSpacing = 0.5.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.search_query_prefix,
                                                        uiState.searchQuery
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                )
                                            }
                                        }
                                    }

                                    items(
                                        items = uiState.filteredSongs,
                                        key = { it.id }
                                    ) { song ->
                                        AddSongsTrackItem(
                                            song = song,
                                            isSelected = uiState.selectedSongIds.contains(song.id),
                                            isAlreadyAdded = uiState.existingSongIds.contains(song.id),
                                            onToggleSelect = { onAction(AddSongsAction.OnToggleSongSelection(it)) }
                                        )
                                    }
                                }

                                // Alphabet index rail on the right
                                if (uiState.searchQuery.isBlank()) {
                                    AddSongsAlphabetIndex(
                                        onLetterClick = { letter ->
                                            val index = uiState.filteredSongs.indexOfFirst {
                                                it.title.startsWith(letter, ignoreCase = true)
                                            }
                                            if (index >= 0) {
                                                scope.launch {
                                                    listState.animateScrollToItem(index)
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .padding(end = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Bottom Bar when songs are selected
                AddSongsBottomBar(
                    selectedCount = uiState.selectedCount,
                    selectedDurationFormatted = uiState.selectedDurationFormatted,
                    onClearClick = { onAction(AddSongsAction.OnClearSelection) },
                    onAddClick = { onAction(AddSongsAction.OnAddSelectedSongs) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }
    }
}

private val samplePlaylistDetailUi = PlaylistDetailUi(
    id = "1",
    title = "Road Trip Mix",
    trackCount = 34,
    trackCountFormatted = "34 tracks",
    artworkUri = null
)

private val sampleAllSongs = listOf(
    Audio(id = 1L, uri = android.net.Uri.EMPTY, title = "After Dark", artist = "Mr.Kitty", album = "Time", durationMs = 259000L),
    Audio(id = 100L, uri = android.net.Uri.EMPTY, title = "Instant Crush", artist = "Daft Punk ft. Julian Casablancas", album = "RAM", durationMs = 337000L),
    Audio(id = 3L, uri = android.net.Uri.EMPTY, title = "Midnight City", artist = "M83", album = "Hurry Up, We're Dreaming", durationMs = 244000L),
    Audio(id = 4L, uri = android.net.Uri.EMPTY, title = "Resonance", artist = "HOME", album = "Odyssey", durationMs = 212000L),
    Audio(id = 5L, uri = android.net.Uri.EMPTY, title = "Solar Sailer", artist = "Daft Punk", album = "TRON: Legacy", durationMs = 162000L),
    Audio(id = 6L, uri = android.net.Uri.EMPTY, title = "Starálfur", artist = "Sigur Rós", album = "Ágætis byrjun", durationMs = 407000L)
)

@Preview(showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun AddSongsContentPreview() {
    WaveeTheMusicPlayerTheme {
        AddSongsContent(
            uiState = AddSongsUiState.Content(
                playlist = samplePlaylistDetailUi,
                allSongs = sampleAllSongs,
                filteredSongs = sampleAllSongs,
                existingSongIds = setOf(100L),
                selectedSongIds = setOf(5L, 6L),
                selectedFilter = AddSongsFilter.ALL_TRACKS,
                searchQuery = "",
                isEmptyDevice = false
            ),
            onAction = {}
        )
    }
}

