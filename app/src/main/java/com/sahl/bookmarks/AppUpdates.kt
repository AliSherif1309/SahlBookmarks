package com.sahl.bookmarks

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Keeps update prompts, download progress, and install-permission return handling
 * bound to the current Activity (ported from SahlTasks AppUpdates.kt).
 */
class AppUpdates(private val activity: Activity) {
    private var resumed = false
    private var busy = false
    private var waitingForPermission = false
    private var lastOffer: Updater.Release? = null

    var statusMessage by mutableStateOf(activity.getString(R.string.update_check_prompt))
        private set
    var isChecking by mutableStateOf(false)
        private set
    var automaticEnabled by mutableStateOf(Updater.automatic(activity))
        private set
    var offerDialogRelease by mutableStateOf<Updater.Release?>(null)
        private set
    var downloadingRelease by mutableStateOf<Updater.Release?>(null)
        private set
    var downloadProgress by mutableIntStateOf(-1)
        private set
    var failedDownloadRelease by mutableStateOf<Updater.Release?>(null)
        private set

    fun onResume() {
        resumed = true
        if (waitingForPermission) {
            waitingForPermission = false
            if (activity.packageManager.canRequestPackageInstalls()) {
                if (!Updater.install(activity)) {
                    lastOffer?.let { Updater.openPage(activity, it) }
                }
            } else {
                lastOffer?.let { Updater.openPage(activity, it) }
            }
        }
    }

    fun onPause() {
        resumed = false
    }

    fun setAutomatic(enabled: Boolean) {
        Updater.setAutomatic(activity, enabled)
        automaticEnabled = enabled
    }

    fun check(manual: Boolean) {
        if (busy) return
        if (manual) {
            busy = true
            isChecking = true
            statusMessage = activity.getString(R.string.update_checking)
        }
        Updater.check(activity, manual) { result ->
            busy = false
            isChecking = false
            result.fold(
                onSuccess = { release ->
                    lastOffer = release
                    statusMessage = if (release == null) {
                        activity.getString(R.string.update_current)
                    } else {
                        activity.getString(R.string.update_available, release.tag)
                    }
                    if (release != null && resumed) {
                        offerDialogRelease = release
                    }
                },
                onFailure = {
                    if (manual) {
                        statusMessage = activity.getString(R.string.update_error)
                    }
                }
            )
        }
    }

    fun dismissOffer() {
        offerDialogRelease = null
    }

    fun startDownload(release: Updater.Release) {
        offerDialogRelease = null
        downloadingRelease = release
        downloadProgress = -1
        Updater.download(
            activity = activity,
            release = release,
            progress = { percent -> downloadProgress = percent },
            done = { success ->
                downloadingRelease = null
                if (!success) {
                    failedDownloadRelease = release
                } else {
                    waitingForPermission = !activity.packageManager.canRequestPackageInstalls()
                    if (!Updater.install(activity)) {
                        waitingForPermission = false
                        Updater.openPage(activity, release)
                    }
                }
            }
        )
    }

    fun dismissFailedDialog() {
        failedDownloadRelease = null
    }

    fun openReleasePage(release: Updater.Release) {
        failedDownloadRelease = null
        Updater.openPage(activity, release)
    }
}
