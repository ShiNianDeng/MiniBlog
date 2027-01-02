package com.lxc.miniblog.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.lxc.miniblog.presentation.favorite.list.FavoriteListScreen
import com.lxc.miniblog.presentation.post.detail.PostDetailScreen
import com.lxc.miniblog.presentation.post.list.PostListScreen
import kotlinx.serialization.Serializable

@Serializable object PostList
@Serializable object FavoriteList
@Serializable data class PostDetail(val postId: Int)

enum class MiniBlogTab(
    val route: Any,
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    POSTS(PostList, "文章广场", Icons.AutoMirrored.Filled.Article, Icons.AutoMirrored.Outlined.Article),
    FAVORITES(FavoriteList, "收藏列表", Icons.Filled.Bookmark, Icons.Outlined.Bookmark)
}

data class MiniBlogNavigationState(
    val currentTab: MiniBlogTab?,
    val showBars: Boolean
) {
    val title: String? get() = currentTab?.title

    companion object {
        fun from(destination: NavDestination?): MiniBlogNavigationState {
            val tab = when {
                destination?.hasRoute<PostList>() == true -> MiniBlogTab.POSTS
                destination?.hasRoute<FavoriteList>() == true -> MiniBlogTab.FAVORITES
                else -> null
            }
            return MiniBlogNavigationState(currentTab = tab, showBars = tab != null)
        }
    }
}

@Composable
fun MiniBlogApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val navigationState = MiniBlogNavigationState.from(backStackEntry?.destination)

    MiniBlogScaffold(
        title = navigationState.title,
        selectedTab = navigationState.currentTab,
        showBars = navigationState.showBars,
        onTabSelected = { tab ->
            navController.navigate(tab.route) {
                popUpTo<PostList> { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    ) { modifier ->
        NavHost(
            navController = navController,
            startDestination = PostList,
            modifier = modifier
        ) {
            composable<PostList> {
                PostListScreen { post -> navController.navigate(PostDetail(post.id)) }
            }
            composable<FavoriteList> {
                FavoriteListScreen { post -> navController.navigate(PostDetail(post.id)) }
            }
            composable<PostDetail> { entry ->
                PostDetailScreen(
                    postId = entry.toRoute<PostDetail>().postId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MiniBlogScaffold(
    title: String?,
    selectedTab: MiniBlogTab?,
    onTabSelected: (MiniBlogTab) -> Unit,
    modifier: Modifier = Modifier,
    showBars: Boolean = selectedTab != null,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (showBars && title != null) {
                CenterAlignedTopAppBar(
                    title = { Text(text = title, style = MaterialTheme.typography.titleLarge) }
                )
            }
        },
        bottomBar = {
            if (showBars) {
                NavigationBar {
                    MiniBlogTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { onTabSelected(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        content(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}
