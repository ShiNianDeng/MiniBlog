package com.lxc.miniblog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.lxc.miniblog.model.Post
import com.lxc.miniblog.presentation.post.detail.PostDetailScreen
import com.lxc.miniblog.presentation.post.list.PostListScreen
import com.lxc.miniblog.ui.theme.MiniBlogTheme
import kotlinx.serialization.Serializable


// 放在 MainActivity 类外面
@Serializable
object PostList

@Serializable
data class PostDetail(val postId: Int) // 类型按 Post 来定
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiniBlogTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = PostList) {
                        composable<PostList> {
                            PostListScreen(innerPadding, onPostClick = {
                                navController.navigate(PostDetail(postId = it.id))
                            })
                        }

                        composable<PostDetail> { entry ->
                            val postId = entry.toRoute<PostDetail>().postId
                            PostDetailScreen(postId,onBack = {navController.popBackStack()})
                        }
                    }
                }
            }
        }
    }
}

