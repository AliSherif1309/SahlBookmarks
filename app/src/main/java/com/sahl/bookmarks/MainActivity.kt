package com.sahl.bookmarks

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.sahl.bookmarks.data.AppAppearance
import com.sahl.bookmarks.data.AppPrefs
import com.sahl.bookmarks.ui.BookmarksScreen
import com.sahl.bookmarks.ui.BookmarksViewModel
import com.sahl.bookmarks.ui.theme.SahlBookmarksTheme
import com.sahl.bookmarks.util.SahlPrayerState
import com.sahl.bookmarks.util.SahlPrayerStateClient
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: BookmarksViewModel by viewModels {
        BookmarksViewModel.Factory((application as SahlBookmarksApp).repository)
    }

    private lateinit var appUpdates: AppUpdates
    private val prayerState = mutableStateOf(SahlPrayerState())
    private val focusPulse = mutableIntStateOf(0)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppPrefs.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appUpdates = AppUpdates(this)
        Updater.clean(this)

        val app = application as SahlBookmarksApp
        val starterCategoryName = getString(R.string.starter_category_benefits)
        app.applicationScope.launch {
            app.repository.seedStarterCategoryIfNeeded(
                tagName = starterCategoryName,
                alreadySeeded = AppPrefs.isStarterTagSeeded(app),
                markSeeded = { AppPrefs.setStarterTagSeeded(app, true) }
            )
        }
        refreshPrayerState()

        val initialAppearance = AppPrefs.getAppearance(this)
        val initialLanguage = AppPrefs.getLanguage(this)
        val initialGentleRemembrance = AppPrefs.isGentleRemembranceEnabled(this)
        val initialCompactCards = AppPrefs.isCompactCards(this)
        val barColor = if (initialAppearance == AppAppearance.DEEP_EMERALD) {
            0xFF0A0F0E.toInt()
        } else {
            0xFF0F1715.toInt()
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(barColor),
            navigationBarStyle = SystemBarStyle.dark(barColor)
        )

        setContent {
            var appearance by remember { mutableStateOf(initialAppearance) }
            var gentleRemembranceEnabled by remember { mutableStateOf(initialGentleRemembrance) }
            var compactCards by remember { mutableStateOf(initialCompactCards) }
            val currentPrayerState by prayerState
            val currentFocusPulse by focusPulse
            SahlBookmarksTheme(deepEmerald = appearance == AppAppearance.DEEP_EMERALD) {
                BookmarksScreen(
                    viewModel = viewModel,
                    appUpdates = appUpdates,
                    currentLanguage = initialLanguage,
                    currentAppearance = appearance,
                    compactCards = compactCards,
                    focusPulse = currentFocusPulse,
                    gentleRemembranceEnabled = gentleRemembranceEnabled,
                    adhanGentleRemembranceEnabled = currentPrayerState.gentleRemembranceEnabled,
                    onToggleCompactCards = { enabled ->
                        AppPrefs.setCompactCards(this, enabled)
                        compactCards = enabled
                    },
                    onToggleGentleRemembrance = { enabled ->
                        AppPrefs.setGentleRemembranceEnabled(this, enabled)
                        gentleRemembranceEnabled = enabled
                    },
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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            focusPulse.intValue += 1
        }
    }

    override fun onResume() {
        super.onResume()
        appUpdates.onResume()
        refreshPrayerState()
    }

    private fun refreshPrayerState() {
        lifecycleScope.launch {
            prayerState.value = SahlPrayerStateClient.read(this@MainActivity)
        }
    }

    override fun onPause() {
        appUpdates.onPause()
        super.onPause()
    }
}
