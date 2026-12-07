package com.ztube.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ztube.data.extractor.VideoItem
import com.ztube.ui.components.EmptyState
import com.ztube.ui.components.ErrorState
import com.ztube.ui.components.LoadingRow
import com.ztube.ui.components.LocalIsTv
import com.ztube.ui.components.ShortCard
import com.ztube.ui.components.VideoCard
import com.ztube.ui.components.VideoGridCells
import com.ztube.ui.components.VideoListSkeleton
import com.ztube.ui.components.ZTubeTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (String) -> Unit,
    onShortClick: (List<VideoItem>, Int) -> Unit,
    onChannelClick: (String) -> Unit,
    onOpenSearch: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tv = LocalIsTv.current

    Column(Modifier.fillMaxSize()) {
        ZTubeTopBar {
            if (tv && state.hasSubscriptions) {
                IconButton(onClick = viewModel::refresh, enabled = !state.refreshing) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                }
            }
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Filled.Search, contentDescription = "Search")
            }
        }
        if (!state.hasSubscriptions) {
            EmptyState(
                icon = Icons.Filled.Subscriptions,
                title = "Your feed is empty",
                subtitle = "Subscribe to channels to build your feed",
                action = {
                    Button(onClick = onOpenSearch) { Text("Find videos") }
                },
            )
            return@Column
        }
        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            val error = state.error
            when {
                state.videos.isEmpty() && error == null -> Column(Modifier.padding(top = 8.dp)) { VideoListSkeleton() }
                state.videos.isEmpty() && error != null -> ErrorState(error, onRetry = viewModel::refresh)
                else -> LazyVerticalGrid(
                    columns = VideoGridCells,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (state.shorts.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column {
                                Text(
                                    "Shorts",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 10.dp),
                                ) {
                                    itemsIndexed(state.shorts, key = { _, short -> short.url }) { index, short ->
                                        ShortCard(
                                            short,
                                            onClick = { onShortClick(state.shorts, index) },
                                            modifier = Modifier.width(if (tv) 150.dp else 110.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(state.videos, key = { it.url }) { video ->
                        VideoCard(
                            video,
                            onClick = { onVideoClick(video.url) },
                            onUploaderClick = { onChannelClick(video.uploaderUrl) },
                        )
                    }
                    if (state.loading) item(span = { GridItemSpan(maxLineSpan) }) { LoadingRow() }
                }
            }
        }
    }
}
