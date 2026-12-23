package com.installeryz.feature.appmanager

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.installeryz.core.domain.AppLauncher
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppLauncherImpl(private val context: Context) : AppLauncher {

    override suspend fun launch(packageName: String): Result<Unit> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val intent = pm.getLaunchIntentForPackage(packageName)
                if (intent == null) {
                    return@withContext Result.Error(
                        IllegalStateException("No launchable activity found for $packageName")
                    )
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
}
