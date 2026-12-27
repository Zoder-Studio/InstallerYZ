package com.installeryz.feature.updates

import android.content.Context
import com.installeryz.core.domain.UpdateManager
import com.installeryz.core.models.UpdateSettings
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

/** Update check worker - performs update checks on schedule. */
class UpdateCheckWorker(
    private val context: Context,
    private val updateManager: UpdateManager,
) {
    fun runCheck(): Boolean {
        return runBlocking {
            try {
                updateManager.checkForUpdates()
                val settings = updateManager.getUpdateSettings()
                val now = System.currentTimeMillis()
                val updatedSettings = settings.copy(
                    lastCheckMillis = now,
                    lastSuccessfulCheckMillis = now,
                )
                updateManager.saveUpdateSettings(updatedSettings)
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}

/** Manages update scheduling. */
class UpdateScheduler(
    private val context: Context,
    private val updateManager: UpdateManager,
) {

    private val worker = UpdateCheckWorker(context, updateManager)

    fun schedulePeriodicCheck(settings: UpdateSettings) {
        if (!settings.autoCheckEnabled) return
        // Periodic scheduling would use WorkManager in production.
        // For now, the worker is available for on-demand checks.
    }

    fun cancelPeriodicCheck() {
        // No periodic work to cancel in this simplified implementation.
    }

    fun scheduleManualCheck() {
        worker.runCheck()
    }

    fun getLastCheckInfo(): UpdateSettings {
        return runBlocking {
            updateManager.getUpdateSettings()
        }
    }

    fun runCheckNow(): Boolean {
        return worker.runCheck()
    }
}
