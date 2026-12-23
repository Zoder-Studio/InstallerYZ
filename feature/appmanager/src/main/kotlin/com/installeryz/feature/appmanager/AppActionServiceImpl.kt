package com.installeryz.feature.appmanager

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.installeryz.core.domain.AppActionService
import com.installeryz.core.domain.AppLauncher
import com.installeryz.core.domain.ApkExporter
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppActionServiceImpl(
    private val context: Context,
    private val appLauncher: AppLauncher,
    private val apkExporter: ApkExporter,
) : AppActionService {

    override suspend fun launchApp(packageName: String): Result<Unit> =
        appLauncher.launch(packageName)

    override suspend fun uninstallApp(packageName: String): Result<Boolean> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val intent = Intent(Intent.ACTION_DELETE)
                intent.data = android.net.Uri.parse("package:$packageName")
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Result.Success(true)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun exportApk(packageName: String): Result<String> =
        apkExporter.export(packageName)
}
