package com.installeryz.feature.appmanager

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.installeryz.core.domain.InstalledAppRepository
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppRepositoryImpl(private val context: Context) : InstalledAppRepository {

    override suspend fun getInstalledApps(): Result<List<InstalledApp>> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                val result = mutableListOf<InstalledApp>()

                for (appInfo in apps) {
                    try {
                        val packageInfo = pm.getPackageInfo(appInfo.packageName, PackageManager.GET_META_DATA)
                        result.add(InstalledApp(
                            packageName = appInfo.packageName,
                            versionCode = packageInfo.longVersionCode.toInt(),
                            versionName = packageInfo.versionName,
                            appName = appInfo.loadLabel(pm)?.toString(),
                            iconData = null, // Icons loaded separately via UI
                            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                            installTimeMillis = appInfo.firstInstallTime,
                            updateTimeMillis = appInfo.lastUpdateTime,
                            isHidden = (appInfo.flags and ApplicationInfo.FLAG_HIDDEN) != 0,
                            permissions = packageInfo.requestedPermissions?.toList() ?: emptyList(),
                        ))
                    } catch (e: Exception) {
                        // Skip apps that can't be fully read
                    }
                }

                Result.Success(result.sortedBy { it.appName ?: it.packageName })
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun getAppDetails(packageName: String): Result<InstalledApp> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val appInfo = pm.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                val packageInfo = pm.getPackageInfo(packageName, PackageManager.GET_META_DATA)

                Result.Success(InstalledApp(
                    packageName = appInfo.packageName,
                    versionCode = packageInfo.longVersionCode.toInt(),
                    versionName = packageInfo.versionName,
                    appName = appInfo.loadLabel(pm)?.toString(),
                    iconData = null,
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    installTimeMillis = appInfo.firstInstallTime,
                    updateTimeMillis = appInfo.lastUpdateTime,
                    isHidden = (appInfo.flags and ApplicationInfo.FLAG_HIDDEN) != 0,
                    permissions = packageInfo.requestedPermissions?.toList() ?: emptyList(),
                ))
            } catch (e: PackageManager.NameNotFoundException) {
                Result.Error(IllegalStateException("App not found: $packageName"))
            }
        }
}
