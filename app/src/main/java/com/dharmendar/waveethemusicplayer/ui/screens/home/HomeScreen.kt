package com.dharmendar.waveethemusicplayer.ui.screens.home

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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_FOR_YOU
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.FavoriteSongCard
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.LastAddedCard
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.MostPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.RecentlyPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.SectionHeader
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is HomeEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is HomeEvent.NavigateTo -> {
                    if (event.route == "favorites") {
                        onNavigateToFavorites()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onAction = { action ->
            if (action is HomeAction.OnSeeAllClick && action.sectionTitle.contains("Favour", ignoreCase = true)) {
                onNavigateToFavorites()
            } else {
                viewModel.onAction(action)
            }
        },
        onNavigateToCategory = onNavigateToCategory,
        modifier = modifier
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCategory: (Int) -> Unit = {}
) {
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
                    selectedCategoryIndex = (uiState as? HomeUiState.Content)?.selectedCategoryIndex ?: TAB_INDEX_FOR_YOU,
                    onCategorySelected = { index ->
                        onAction(HomeAction.OnCategoryTabClick(index))
                        onNavigateToCategory(index)
                    }
                )
            }
        },
        bottomBar = {
            if (uiState is HomeUiState.Content && uiState.currentlyPlayingSong != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = Dimens.screenHorizontalPadding, vertical = Dimens.spaceSm)
                ) {
                    MiniPlayer(
                        song = uiState.currentlyPlayingSong,
                        isPlaying = uiState.isPlaying,
                        progress = uiState.playbackProgress,
                        onPlayPauseClick = { onAction(HomeAction.OnMiniPlayerPlayPauseClick) },
                        onPreviousClick = { onAction(HomeAction.OnMiniPlayerPreviousClick) },
                        onNextClick = { onAction(HomeAction.OnMiniPlayerNextClick) },
                        onQueueClick = { onAction(HomeAction.OnMiniPlayerQueueClick) },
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
                            items(
                                items = uiState.lastAdded,
                                key = { it.id }
                            ) { song ->
                                LastAddedCard(
                                    song = song,
                                    onSongClick = { onAction(HomeAction.OnSongClick(it)) },
                                    onPlayClick = { onAction(HomeAction.OnPlaySongClick(it)) }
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
                            items(
                                items = uiState.favorites,
                                key = { it.id }
                            ) { song ->
                                FavoriteSongCard(
                                    song = song,
                                    onSongClick = { onAction(HomeAction.OnSongClick(it)) },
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

                    // 2x2 grid simulated as rows of 2 columns
                    val mostPlayedChunks = uiState.mostPlayed.chunked(2)
                    itemsIndexed(
                        items = mostPlayedChunks,
                        key = { index, _ -> "most_played_row_$index" }
                    ) { chunkIndex, chunk ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.screenHorizontalPadding, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)
                        ) {
                            chunk.forEachIndexed { itemIndex, song ->
                                val rankIndex = chunkIndex * 2 + itemIndex + 1
                                val rankFormatted = "%02d".format(rankIndex)
                                Box(modifier = Modifier.weight(1f)) {
                                    MostPlayedSongItem(
                                        rank = rankFormatted,
                                        song = song,
                                        onSongClick = { onAction(HomeAction.OnSongClick(it)) }
                                    )
                                }
                            }
                            if (chunk.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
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

                    items(
                        items = uiState.recentlyPlayed,
                        key = { it.id }
                    ) { song ->
                        RecentlyPlayedSongItem(
                            song = song,
                            onSongClick = { onAction(HomeAction.OnSongClick(it)) },
                            onOptionsClick = { onAction(HomeAction.OnSongOptionsClick(it)) },
                            modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
