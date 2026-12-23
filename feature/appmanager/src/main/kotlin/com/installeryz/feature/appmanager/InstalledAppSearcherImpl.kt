package com.installeryz.feature.appmanager

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.installeryz.core.domain.InstalledAppSearcher
import com.installeryz.core.domain.AppFilterCategory
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppSearcherImpl(private val context: Context) : InstalledAppSearcher {

    override suspend fun searchApps(query: String): Result<List<InstalledApp>> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                val queryLower = query.lowercase()
                val result = mutableListOf<InstalledApp>()

                for (appInfo in apps) {
                    try {
                        val label = appInfo.loadLabel(pm)?.toString() ?: appInfo.packageName
                        val packageName = appInfo.packageName

                        if (label.lowercase().contains(queryLower) ||
                            packageName.lowercase().contains(queryLower)) {
                            val packageInfo = pm.getPackageInfo(packageName, PackageManager.GET_META_DATA)
                            result.add(InstalledApp(
                                packageName = packageName,
                                versionCode = packageInfo.longVersionCode.toInt(),
                                versionName = packageInfo.versionName,
                                appName = label,
                                iconData = null,
                                isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                                installTimeMillis = appInfo.firstInstallTime,
                                updateTimeMillis = appInfo.lastUpdateTime,
                                isHidden = (appInfo.flags and ApplicationInfo.FLAG_HIDDEN) != 0,
                                permissions = packageInfo.requestedPermissions?.toList() ?: emptyList(),
                            ))
                        }
                    } catch (e: Exception) {
                        // Skip
                    }
                }

                Result.Success(result.sortedBy { it.appName ?: it.packageName })
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun filterApps(category: AppFilterCategory): Result<List<InstalledApp>> =
        withContext(Dispatchers.Default) {
            try {
                val pm = context.packageManager
                val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                val result = mutableListOf<InstalledApp>()

                for (appInfo in apps) {
                    try {
                        val include = when (category) {
                            AppFilterCategory.ALL -> true
                            AppFilterCategory.SYSTEM -> (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                            AppFilterCategory.USER -> (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0
                            AppFilterCategory.ENABLED -> appInfo.enabled
                            AppFilterCategory.DISABLED -> !appInfo.enabled
                            AppFilterCategory.UPDATES_AVAILABLE -> {
                                // Can't reliably determine updates without a repository
                                false
                            }
                        }

                        if (include) {
                            val packageInfo = pm.getPackageInfo(appInfo.packageName, PackageManager.GET_META_DATA)
                            result.add(InstalledApp(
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
                        }
                    } catch (e: Exception) {
                        // Skip
                    }
                }

                Result.Success(result.sortedBy { it.appName ?: it.packageName })
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
}
