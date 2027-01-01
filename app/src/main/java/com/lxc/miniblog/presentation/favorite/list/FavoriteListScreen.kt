package com.lxc.miniblog.presentation.favorite.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lxc.miniblog.model.Post
import com.lxc.miniblog.presentation.post.list.PostItem

@Composable
fun FavoriteListScreen(onPostClick: (Post) -> Unit) {
    val viewModel = viewModel<FavoriteListViewModel>(factory = FavoriteListViewModel.factory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> CircularProgressIndicator()
            state.favoritePosts.isEmpty() -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("还没有收藏文章", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("收藏的文章会显示在这里", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp)
            ) {
                items(state.favoritePosts, key = { it.id }) { post ->
                    PostItem(post = post, onPostClick = onPostClick)
                }
            }
        }
    }
}
