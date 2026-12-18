package com.sahl.bookmarks

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppPrefs
import com.sahl.bookmarks.ui.BookmarksScreen
import com.sahl.bookmarks.ui.BookmarksViewModel
import com.sahl.bookmarks.ui.theme.SahlBookmarksTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BookmarksViewModel by viewModels {
        BookmarksViewModel.Factory((application as SahlBookmarksApp).repository)
    }

    private lateinit var appUpdates: AppUpdates

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppPrefs.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appUpdates = AppUpdates(this)
        Updater.clean(this)

        val initialAppearance = AppPrefs.getAppearance(this)
        val initialLanguage = AppPrefs.getLanguage(this)
        val barColor = if (initialAppearance == AppAppearance.DEEP_EMERALD) {
            0xFF05120E.toInt()
        } else {
            0xFF091E18.toInt()
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(barColor),
            navigationBarStyle = SystemBarStyle.dark(barColor)
        )

        setContent {
            var appearance by remember { mutableStateOf(initialAppearance) }
            SahlBookmarksTheme(deepEmerald = appearance == AppAppearance.DEEP_EMERALD) {
                BookmarksScreen(
                    viewModel = viewModel,
                    appUpdates = appUpdates,
                    currentLanguage = initialLanguage,
                    currentAppearance = appearance,
                    onSelectLanguage = { lang ->
                        AppPrefs.setLanguage(this, lang)
                        recreate()
                    },
                    onSelectAppearance = { next ->
                        AppPrefs.setAppearance(this, next)
                        appearance = next
                    },
                    onOpenRepo = { Updater.openRepo(this) }
                )
            }
        }

        appUpdates.check(manual = false)
    }

    override fun onResume() {
        super.onResume()
        appUpdates.onResume()
    }

    override fun onPause() {
        appUpdates.onPause()
        super.onPause()
    }
}
