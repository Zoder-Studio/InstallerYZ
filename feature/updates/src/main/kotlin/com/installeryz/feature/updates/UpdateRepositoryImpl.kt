package com.installeryz.feature.updates

import android.content.Context
import com.installeryz.core.domain.*
import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Concrete implementation of UpdateManager wired with existing infrastructure. */
class UpdateRepositoryImpl(
    private val context: Context,
    private val updateDetector: UpdateDetector,
    private val updateVerifier: UpdateVerifier,
    private val smartRecommender: SmartUpdateRecommender,
    private val downloadManager: DownloadManager,
    private val installer: Installer,
    private val updateHistoryRepository: UpdateHistoryRepository,
    private val updateSettingsRepository: UpdateSettingsRepository,
    private val updateScheduler: UpdateScheduler,
) : UpdateManager {

    override suspend fun checkForUpdates(): Result<UpdateDetectionResult> {
        return updateDetector.detectUpdates()
    }

    override suspend fun getPendingUpdates(): Result<List<UpdateCandidate>> {
        return withContext(Dispatchers.Default) {
            val result = updateDetector.detectUpdates()
            when (result) {
                is Result.Success -> {
                    val pending = result.data.candidates.filter { it.comparison == UpdateComparison.NEWER_AVAILABLE }
                    Result.Success(pending)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        }
    }

    override suspend fun getUpdatesByStatus(status: UpdateVerificationStatus): Result<List<UpdateCandidate>> {
        return withContext(Dispatchers.Default) {
            val result = updateDetector.detectUpdates()
            when (result) {
                is Result.Success -> {
                    val filtered = result.data.candidates.filter { it.verificationStatus == status }
                    Result.Success(filtered)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        }
    }

    override suspend fun updateSelected(packageNames: List<String>): Result<BatchUpdateResult> {
        return withContext(Dispatchers.Default) {
            val results = mutableListOf<UpdateHistoryEntry>()
            var successful = 0
            var failed = 0
            var skipped = 0

            for (packageName in packageNames) {
                val result = performSingleUpdate(packageName)
                when (result) {
                    is Result.Success -> {
                        successful++
                        results += result.data
                    }
                    is Result.Error -> {
                        failed++
                    }
                }
            }

            Result.Success(
                BatchUpdateResult(
                    totalUpdates = packageNames.size,
                    successful = successful,
                    failed = failed,
                    skipped = skipped,
                    cancelled = 0,
                    results = results,
                )
            )
        }
    }

    override suspend fun updateAllCompatible(): Result<BatchUpdateResult> {
        return withContext(Dispatchers.Default) {
            val result = getPendingUpdates()
            when (result) {
                is Result.Success -> {
                    val compatible = result.data.filter {
                        it.comparison == UpdateComparison.NEWER_AVAILABLE &&
                            it.verificationStatus == UpdateVerificationStatus.VERIFIED
                    }
                    val packageNames = compatible.map { it.packageName }
                    updateSelected(packageNames)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        }
    }

    override suspend fun cancelUpdate(packageName: String): Result<Boolean> {
        val result = downloadManager.removeDownload(packageName)
        return when (result) {
            is Result.Success -> Result.Success(true)
            is Result.Error -> Result.Error(result.exception)
        }
    }

    override suspend fun retryUpdate(packageName: String): Result<BatchUpdateResult> {
        return updateSelected(listOf(packageName))
    }

    override suspend fun getUpdateHistory(): List<UpdateHistoryEntry> {
        return updateHistoryRepository.getAllEntries()
    }

    override suspend fun getUpdateHistoryForPackage(packageName: String): List<UpdateHistoryEntry> {
        return updateHistoryRepository.getEntriesForPackage(packageName)
    }

    override suspend fun getUpdateSettings(): UpdateSettings {
        return updateSettingsRepository.getSettings()
    }

    override suspend fun saveUpdateSettings(settings: UpdateSettings) {
        updateSettingsRepository.saveSettings(settings)
        updateScheduler.schedulePeriodicCheck(settings)
    }

    private suspend fun performSingleUpdate(packageName: String): Result<UpdateHistoryEntry> {
        val now = System.currentTimeMillis()

        val checkResult = updateDetector.checkPackageUpdates(packageName)
        val candidate = when (checkResult) {
            is Result.Success -> checkResult.data.firstOrNull { it.packageName == packageName }
            is Result.Error -> null
        }

        if (candidate == null || candidate.downloadUrl == null) {
            return Result.Error(IllegalStateException("No update available for $packageName"))
        }

        val entry = UpdateHistoryEntry(
            packageName = packageName,
            appName = candidate.appName,
            previousVersionCode = candidate.installedVersionCode,
            previousVersionName = candidate.installedVersionName,
            newVersionCode = candidate.latestVersionCode,
            newVersionName = candidate.latestVersionName,
            sourceId = candidate.sourceId,
            sourceName = candidate.sourceName,
            downloadStatus = UpdateInstallationStatus.DOWNLOADING.name,
            verificationStatus = candidate.verificationStatus.name,
            installationStatus = UpdateInstallationStatus.PENDING.name,
            timestampMillis = now,
            errorMessage = null,
            sha256 = candidate.sha256,
            downloadTaskId = null,
        )
        updateHistoryRepository.saveEntry(entry)

        val destDir = context.cacheDir
        val fileName = "${packageName}_${candidate.latestVersionCode}.apk"
        val destination = "${destDir.absolutePath}/$fileName"

        val downloadResult = downloadManager.addDownload(
            url = candidate.downloadUrl!!,
            fileName = fileName,
            destination = destination,
            expectedSha256 = candidate.sha256,
        )

        when (downloadResult) {
            is Result.Error -> {
                val failedEntry = entry.copy(
                    downloadStatus = UpdateInstallationStatus.FAILED.name,
                    errorMessage = downloadResult.exception.message,
                )
                updateHistoryRepository.saveEntry(failedEntry)
                return Result.Error(downloadResult.exception)
            }
            is Result.Success -> {
                val downloadTask = downloadResult.data
                val verifiedEntry = entry.copy(
                    downloadStatus = UpdateInstallationStatus.DOWNLOADED.name,
                    downloadTaskId = downloadTask.id,
                )
                updateHistoryRepository.saveEntry(verifiedEntry)

                val verifyResult = updateVerifier.verifyUpdate(candidate, destination)
                when (verifyResult) {
                    is Result.Success -> {
                        val verification = verifyResult.data
                        if (!verification.verified) {
                            val blockedEntry = entry.copy(
                                downloadStatus = UpdateInstallationStatus.FAILED.name,
                                verificationStatus = verification.status.name,
                                installationStatus = UpdateInstallationStatus.FAILED.name,
                                errorMessage = verification.reasons.joinToString(", "),
                            )
                            updateHistoryRepository.saveEntry(blockedEntry)
                            return Result.Error(IllegalStateException("Verification failed: ${verification.reasons.joinToString(", ")}"))
                        }
                    }
                    is Result.Error -> {
                        val failedEntry = entry.copy(
                            downloadStatus = UpdateInstallationStatus.FAILED.name,
                            installationStatus = UpdateInstallationStatus.FAILED.name,
                            errorMessage = verifyResult.exception.message,
                        )
                        updateHistoryRepository.saveEntry(failedEntry)
                        return Result.Error(verifyResult.exception)
                    }
                }

                val source = com.installeryz.core.models.PackageSource(
                    id = com.installeryz.core.models.EntityId(downloadTask.id),
                    uri = destination,
                    scheme = "file",
                    expectedHash = candidate.sha256?.let { com.installeryz.core.models.HashDigest("SHA-256", it) },
                    sizeInBytes = candidate.fileSize,
                )

                val installResult = installer.install(source)
                when (installResult) {
                    is Result.Success -> {
                        val outcome = installResult.data
                        val installedEntry = entry.copy(
                            downloadStatus = UpdateInstallationStatus.INSTALLED.name,
                            verificationStatus = UpdateVerificationStatus.VERIFIED.name,
                            installationStatus = if (outcome.succeeded) UpdateInstallationStatus.INSTALLED.name else UpdateInstallationStatus.FAILED.name,
                            errorMessage = outcome.errorMessage,
                        )
                        updateHistoryRepository.saveEntry(installedEntry)

                        if (outcome.succeeded) {
                            return Result.Success(installedEntry)
                        } else {
                            return Result.Error(IllegalStateException(outcome.errorMessage ?: "Installation failed"))
                        }
                    }
                    is Result.Error -> {
                        val failedEntry = entry.copy(
                            downloadStatus = UpdateInstallationStatus.FAILED.name,
                            verificationStatus = UpdateVerificationStatus.VERIFIED.name,
                            installationStatus = UpdateInstallationStatus.FAILED.name,
                            errorMessage = installResult.exception.message,
                        )
                        updateHistoryRepository.saveEntry(failedEntry)
                        return Result.Error(installResult.exception)
                    }
                }
            }
        }

        return Result.Error(IllegalStateException("Unexpected update result"))
    }
}

/** Provides configured update sources. */
class UpdateSourceProvider(private val context: Context) {
    fun getEnabledSources(): List<com.installeryz.core.domain.UpdateSource> {
        val sources = mutableListOf<com.installeryz.core.domain.UpdateSource>()

        sources.add(
            com.installeryz.core.domain.LocalFileUpdateSource(
                context = context,
                id = "local",
                name = "Local Metadata",
                filePath = "${context.filesDir.absolutePath}/update-metadata.json",
            )
        )

        sources.add(
            com.installeryz.core.domain.RemoteUpdateSource(
                context = context,
                id = "remote",
                name = "Remote Metadata",
                metadataUrl = "",
            )
        )

        return sources.filter { it.enabled }
    }
}
