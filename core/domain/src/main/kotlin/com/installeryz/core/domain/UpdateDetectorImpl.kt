package com.installeryz.core.domain

import android.content.Context
import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Detects available updates by comparing installed apps against update sources. */
class UpdateDetectorImpl(
    private val context: Context,
    private val installedAppRepository: InstalledAppRepository,
    private val updateSources: List<UpdateSource>,
) : UpdateDetector {

    override suspend fun detectUpdates(): Result<UpdateDetectionResult> =
        withContext(Dispatchers.Default) {
            try {
                val now = System.currentTimeMillis()
                val errors = mutableListOf<String>()
                val checkedSources = mutableListOf<String>()
                val allMetadata = mutableListOf<UpdateMetadata>()

                for (source in updateSources.filter { it.enabled }) {
                    checkedSources.add(source.id)
                    val result = source.checkForUpdates()
                    when (result) {
                        is Result.Success -> allMetadata += result.data
                        is Result.Error -> errors.add("${source.id}: ${result.exception.message}")
                    }
                }

                val installedResult = installedAppRepository.getInstalledApps()
                val installedApps = when (installedResult) {
                    is Result.Success -> installedResult.data
                    is Result.Error -> emptyList()
                }

                val installedMap = installedApps.associateBy { it.packageName }
                val candidates = mutableListOf<UpdateCandidate>()
                val seenPackages = mutableSetOf<String>()

                for (metadata in allMetadata) {
                    if (seenPackages.contains(metadata.packageName)) continue
                    seenPackages.add(metadata.packageName)

                    val installedApp = installedMap[metadata.packageName]
                    val comparison = if (installedApp != null) {
                        compareVersions(installedApp.versionCode, metadata.latestVersionCode)
                    } else {
                        UpdateComparison.UNKNOWN
                    }

                    val priority = determinePriority(comparison, metadata)

                    candidates.add(UpdateCandidate(
                        packageName = metadata.packageName,
                        appName = metadata.appName ?: installedApp?.appName,
                        installedVersionCode = installedApp?.versionCode ?: 0,
                        installedVersionName = installedApp?.versionName,
                        latestVersionCode = metadata.latestVersionCode,
                        latestVersionName = metadata.latestVersionName,
                        comparison = comparison,
                        priority = priority,
                        downloadUrl = metadata.downloadUrl,
                        fileSize = metadata.fileSize,
                        sha256 = metadata.sha256,
                        format = metadata.format,
                        releaseNotes = metadata.releaseNotes,
                        minSdk = metadata.minSdk,
                        supportedAbis = metadata.supportedAbis,
                        signingCertificateSha256 = metadata.signingCertificateSha256,
                        releaseTimestampMillis = metadata.releaseTimestampMillis,
                        sourceId = metadata.sourceId,
                        sourceName = metadata.sourceName,
                    ))
                }

                for (app in installedApps) {
                    if (!seenPackages.contains(app.packageName)) {
                        candidates.add(UpdateCandidate(
                            packageName = app.packageName,
                            appName = app.appName,
                            installedVersionCode = app.versionCode,
                            installedVersionName = app.versionName,
                            latestVersionCode = app.versionCode,
                            latestVersionName = app.versionName,
                            comparison = UpdateComparison.UP_TO_DATE,
                            priority = UpdatePriority.UNKNOWN,
                            downloadUrl = null,
                            fileSize = null,
                            sha256 = null,
                            format = null,
                            releaseNotes = null,
                            minSdk = null,
                            supportedAbis = emptyList(),
                            signingCertificateSha256 = null,
                            releaseTimestampMillis = null,
                            sourceId = "installed",
                            sourceName = "Installed",
                        ))
                    }
                }

                Result.Success(
                    UpdateDetectionResult(
                        candidates = candidates,
                        checkedAtMillis = now,
                        sourcesChecked = checkedSources,
                        errors = errors,
                    )
                )
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    override suspend fun checkPackageUpdates(packageName: String): Result<List<UpdateCandidate>> =
        withContext(Dispatchers.Default) {
            try {
                val detectionResult = detectUpdates()
                when (detectionResult) {
                    is Result.Success -> {
                        val filtered = detectionResult.data.candidates.filter { it.packageName == packageName }
                        Result.Success(filtered)
                    }
                    is Result.Error -> Result.Error(detectionResult.exception)
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }

    private fun compareVersions(installedCode: Int, availableCode: Int): UpdateComparison {
        return when {
            availableCode > installedCode -> UpdateComparison.NEWER_AVAILABLE
            availableCode == installedCode -> UpdateComparison.UP_TO_DATE
            availableCode < installedCode -> UpdateComparison.DOWNGRADE
            else -> UpdateComparison.INCOMPARABLE
        }
    }

    private fun determinePriority(comparison: UpdateComparison, metadata: UpdateMetadata): UpdatePriority {
        return when (comparison) {
            UpdateComparison.NEWER_AVAILABLE -> metadata.priority
            else -> UpdatePriority.UNKNOWN
        }
    }
}
