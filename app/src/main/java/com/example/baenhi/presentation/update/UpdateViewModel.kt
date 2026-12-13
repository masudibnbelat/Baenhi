package com.example.baenhi.presentation.update

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.baenhi.data.update.UpdateManager
import com.example.baenhi.data.update.UpdateManager.UpdateState
import kotlinx.coroutines.flow.StateFlow

/**
 * Exposes the process-wide [UpdateManager] state to Compose and forwards user actions.
 * The background work itself lives in [UpdateManager] so it also runs without any UI.
 */
class UpdateViewModel(application: Application) : AndroidViewModel(application) {

    val state: StateFlow<UpdateState> = UpdateManager.state

    private val context get() = getApplication<Application>()

    /** Called once when the app opens: checks GitHub and schedules background checks. */
    fun onAppOpened() {
        UpdateManager.scheduleBackgroundChecks(context)
        UpdateManager.checkForUpdates(context)
    }

    fun checkNow() = UpdateManager.checkForUpdates(context, force = true)

    fun isAutoUpdateEnabled(): Boolean = UpdateManager.isAutoUpdateEnabled(context)

    fun setAutoUpdateEnabled(enabled: Boolean) = UpdateManager.setAutoUpdateEnabled(context, enabled)

    fun lastCheckMs(): Long = UpdateManager.lastCheckMs(context)

    /** Settings row tap when an update is already downloaded: open the modal. */
    fun openPrompt() = UpdateManager.requestPrompt(context)

    fun dismiss() {
        // Only mark as dismissed when the user actually saw a ready release.
        if (UpdateManager.state.value.release != null) {
            UpdateManager.dismissPrompt(context)
        }
    }

    fun install() {
        if (!UpdateManager.installNow(context)) {
            UpdateManager.openInstallPermissionSettings(context)
        }
    }

    fun openUpdateSettings() = UpdateManager.openInstallPermissionSettings(context)

    fun openReleasePage() = UpdateManager.openReleasePage(context)

    fun retry() = UpdateManager.checkForUpdates(context, force = true)

    fun installedVersion(): String = UpdateManager.state.value.installedVersion

    /** True when the modal should be visible now. */
    fun shouldShowPrompt(): Boolean {
        val s = UpdateManager.state.value
        val dismissed = UpdateManager.dismissedTag(context)
        return s.release != null &&
            (s.phase == UpdateManager.Phase.Ready) &&
            s.release.tag != dismissed
    }
}
