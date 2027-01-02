package com.lxc.miniblog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lxc.miniblog.ui.navigation.MiniBlogApp
import com.lxc.miniblog.ui.navigation.MiniBlogScaffold
import com.lxc.miniblog.ui.navigation.MiniBlogTab
import com.lxc.miniblog.ui.theme.MiniBlogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiniBlogTheme {
                MiniBlogApp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MiniBlogPreview() {
    MiniBlogTheme {
        MiniBlogScaffold(
            title = "文章广场",
            selectedTab = MiniBlogTab.POSTS,
            onTabSelected = {},
            content = {}
        )
    }
}
