package com.sahl.bookmarks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.sahl.bookmarks.ui.BookmarksScreen
import com.sahl.bookmarks.ui.BookmarksViewModel
import com.sahl.bookmarks.ui.theme.SahlBookmarksTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BookmarksViewModel by viewModels {
        BookmarksViewModel.Factory((application as SahlBookmarksApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF091E18.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF091E18.toInt())
        )
        setContent {
            SahlBookmarksTheme {
                BookmarksScreen(viewModel = viewModel)
            }
        }
    }
}
