package com.dharmendar.waveethemusicplayer.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_FOR_YOU
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.FavoriteSongCard
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.LastAddedCard
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.MostPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.RecentlyPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.SectionHeader
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    onNavigateToNowPlaying: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isNotificationPermissionGranted by remember { mutableStateOf(false) }
    var isStoragePermissionGranted by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isNotificationPermissionGranted = isGranted
    }

    val storageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isStoragePermissionGranted = isGranted
    }

    LaunchedEffect(isNotificationPermissionGranted) {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.TIRAMISU) return@LaunchedEffect

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(isStoragePermissionGranted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.READ_MEDIA_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            ) return@LaunchedEffect

            storageLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            if (
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) return@LaunchedEffect

            storageLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is HomeEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is HomeEvent.NavigateTo -> {
                    when (event.route) {
                        "favorites" -> onNavigateToFavorites()
                        "player" -> onNavigateToNowPlaying()
                        else -> Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onAction = { action ->
            if (action is HomeAction.OnSeeAllClick && action.sectionTitle.contains(
                    "Favour",
                    ignoreCase = true
                )
            ) {
                onNavigateToFavorites()
            } else {
                viewModel.onAction(action)
            }
        },
        onNavigateToCategory = onNavigateToCategory,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit = {},
    playbackViewModel: PlaybackViewModel
) {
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
                    onSearchClick = { onAction(HomeAction.OnSearchClick) },
                    onSettingsClick = { onAction(HomeAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = (uiState as? HomeUiState.Content)?.selectedCategoryIndex
                        ?: TAB_INDEX_FOR_YOU,
                    onCategorySelected = { index ->
                        onAction(HomeAction.OnCategoryTabClick(index))
                        onNavigateToCategory(index)
                    }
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
                        onClick = { onAction(HomeAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is HomeUiState.Loading -> {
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

            is HomeUiState.Empty -> {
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
                            text = stringResource(R.string.state_empty_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = stringResource(R.string.state_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is HomeUiState.Error -> {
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
                            onClick = { onAction(HomeAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is HomeUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                ) {
                    // SECTION 1: Last Added
                    item(key = "section_last_added_header") {
                        SectionHeader(
                            title = stringResource(R.string.section_last_added),
                            actionText = stringResource(R.string.action_see_all),
                            onActionClick = { onAction(HomeAction.OnSeeAllClick("Last Added")) }
                        )
                    }

                    item(key = "section_last_added_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.screenHorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)
                        ) {
                            itemsIndexed(
                                items = uiState.lastAdded,
                                key = { _, song -> song.id }
                            ) { index, song ->
                                LastAddedCard(
                                    song = song,
                                    onSongClick = {
                                        playbackViewModel.onAction(
                                            PlaybackAction.PlayFromList(
                                                uiState.lastAdded,
                                                index
                                            )
                                        )
                                    },
                                    onPlayClick = {
                                        playbackViewModel.onAction(
                                            PlaybackAction.PlayFromList(
                                                uiState.lastAdded,
                                                index
                                            )
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // SECTION 2: My Favourites
                    item(key = "section_favourites_header") {
                        SectionHeader(
                            title = stringResource(R.string.section_my_favourites),
                            actionText = stringResource(R.string.action_see_all),
                            onActionClick = { onAction(HomeAction.OnSeeAllClick("My Favourites")) }
                        )
                    }

                    item(key = "section_favourites_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.screenHorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)
                        ) {
                            itemsIndexed(
                                items = uiState.favorites,
                                key = { _, song -> song.id }
                            ) { index, song ->
                                FavoriteSongCard(
                                    song = song,
                                    onSongClick = {
                                        playbackViewModel.onAction(
                                            PlaybackAction.PlayFromList(
                                                uiState.favorites,
                                                index
                                            )
                                        )
                                    },
                                    onFavoriteClick = { onAction(HomeAction.OnFavoriteClick(it)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // SECTION 3: Most Played
                    item(key = "section_most_played_header") {
                        SectionHeader(
                            title = stringResource(R.string.section_most_played),
                            subtitleBadge = stringResource(R.string.filter_this_month)
                        )
                    }

                    // Horizontal scrollable columns (each column has 2 stacked items)
                    val mostPlayedColumns = uiState.mostPlayed.chunked(2)
                    item(key = "section_most_played_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = Dimens.screenHorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)
                        ) {
                            itemsIndexed(
                                items = mostPlayedColumns,
                                key = { colIndex, _ -> "most_played_col_$colIndex" }
                            ) { colIndex, columnSongs ->
                                Column(
                                    modifier = Modifier.width(300.dp),
                                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm)
                                ) {
                                    columnSongs.forEachIndexed { itemIndex, song ->
                                        val songIndex = colIndex * 2 + itemIndex
                                        val rankFormatted = "%02d".format(songIndex + 1)
                                        MostPlayedSongItem(
                                            rank = rankFormatted,
                                            song = song,
                                            onSongClick = {
                                                playbackViewModel.onAction(
                                                    PlaybackAction.PlayFromList(
                                                        uiState.mostPlayed,
                                                        songIndex
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "most_played_spacing") {
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // SECTION 4: Recently Played
                    item(key = "section_recently_played_header") {
                        SectionHeader(
                            title = stringResource(R.string.section_recently_played),
                            tagPillText = stringResource(R.string.filter_flac_24bit),
                            actionText = stringResource(R.string.action_filter),
                            onActionClick = { onAction(HomeAction.OnFilterClick) },
                            filterIconEnabled = true
                        )
                    }

                    itemsIndexed(
                        items = uiState.recentlyPlayed,
                        key = { _, song -> song.id }
                    ) { index, song ->
                        RecentlyPlayedSongItem(
                            song = song,
                            isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying),
                            onSongClick = {
                                playbackViewModel.onAction(
                                    PlaybackAction.PlayFromList(
                                        uiState.recentlyPlayed,
                                        index
                                    )
                                )
                            },
                            onOptionsClick = { onAction(HomeAction.OnSongOptionsClick(it)) },
                            modifier = Modifier.padding(
                                horizontal = Dimens.screenHorizontalPadding,
                                vertical = 2.dp
                            )
                        )
                    }
                }
            }
        }
    }
}
