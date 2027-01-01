package com.lxc.miniblog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.lxc.miniblog.presentation.favorite.list.FavoriteListScreen
import com.lxc.miniblog.presentation.post.detail.PostDetailScreen
import com.lxc.miniblog.presentation.post.list.PostListScreen
import com.lxc.miniblog.ui.theme.MiniBlogTheme
import kotlinx.serialization.Serializable

@Serializable object PostList
@Serializable object FavoriteList
@Serializable data class PostDetail(val postId: Int)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiniBlogTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val destination = backStackEntry?.destination
                val isPostList = destination?.hasRoute<PostList>() == true
                val isFavoriteList = destination?.hasRoute<FavoriteList>() == true
                val showScaffoldBars = isPostList || isFavoriteList

                Scaffold(
                    topBar = {
                        if (showScaffoldBars) {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = if (isPostList) "文章广场" else "收藏列表",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (showScaffoldBars) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = isPostList,
                                    onClick = {
                                        navController.navigate(PostList) {
                                            popUpTo<PostList> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (isPostList) Icons.AutoMirrored.Filled.Article else Icons.AutoMirrored.Outlined.Article,
                                            contentDescription = "文章广场"
                                        )
                                    },
                                    label = { Text("文章广场") }
                                )
                                NavigationBarItem(
                                    selected = isFavoriteList,
                                    onClick = {
                                        navController.navigate(FavoriteList) {
                                            popUpTo<PostList> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (isFavoriteList) Icons.Filled.Bookmark else Icons.Outlined.Bookmark,
                                            contentDescription = "收藏列表"
                                        )
                                    },
                                    label = { Text("收藏列表") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = PostList,
                        modifier = Modifier
                            .padding(innerPadding)
                            // 告诉子页面这部分系统栏间距已经处理过，避免详情页重复留白
                            .consumeWindowInsets(innerPadding)
                    ) {
                        composable<PostList> {
                            PostListScreen { post ->
                                navController.navigate(PostDetail(post.id))
                            }
                        }
                        composable<FavoriteList> {
                            FavoriteListScreen { post ->
                                navController.navigate(PostDetail(post.id))
                            }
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
        }
    }
}
