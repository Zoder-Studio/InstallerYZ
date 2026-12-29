package com.installeryz.feature.backup

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.installeryz.core.domain.BackupEngine
import com.installeryz.core.domain.BackupManagerExtended
import com.installeryz.core.domain.BackupScheduler
import com.installeryz.core.domain.RestoreEngine
import com.installeryz.core.domain.BackupHistoryRepository
import com.installeryz.core.domain.RestoreHistoryRepository
import com.installeryz.core.domain.BackupSettingsRepository
import com.installeryz.core.models.*
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Format version for .iyzb backup archives. */
private const val BACKUP_FORMAT_VERSION = 1

/** Backup file extension. */
private const val BACKUP_EXTENSION = ".iyzb"

/** Main backup manager implementation. */
class BackupManagerImpl(
    private val context: Context,
    private val backupEngine: BackupEngine,
    private val restoreEngine: RestoreEngine,
    private val backupScheduler: BackupScheduler,
    private val backupHistoryRepository: BackupHistoryRepository,
    private val restoreHistoryRepository: RestoreHistoryRepository,
    private val backupSettingsRepository: BackupSettingsRepository,
) : BackupManagerExtended {

    override suspend fun createBackup(
        packageNames: List<String>,
        backupType: BackupType,
        destination: String?,
    ): Result<BackupResult> {
        return withContext(Dispatchers.IO) {
            try {
                val result = backupEngine.createBackup(packageNames, backupType, destination)
                when (result) {
                    is Result.Success -> {
                        val backupResult = result.data
                        val entry = BackupEntry(
                            backupId = backupResult.backupId,
                            backupFileName = destination ?: backupResult.backupId,
                            backupType = backupType.name,
                            destinationUri = destination,
                            creationTimestampMillis = System.currentTimeMillis(),
                            packageCount = backupResult.packageCount,
                            totalSizeBytes = backupResult.totalSizeBytes,
                            integrityStatus = backupResult.integrityStatus.name,
                            encryptionStatus = EncryptionStatus.NONE.name,
                            status = backupResult.status.name,
                            failureReason = backupResult.failureReason,
                            appInventory = packageNames.joinToString(","),
                            relatedRestoreId = null,
                        )
                        backupHistoryRepository.saveEntry(entry)
                        Result.Success(backupResult)
                    }
                    is Result.Error -> Result.Error(result.exception)
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun restoreFromBackup(
        backupId: String,
        packageNames: List<String>,
    ): Result<List<RestoreResult>> {
        return withContext(Dispatchers.IO) {
            try {
                val result = restoreEngine.restorePackages(backupId, packageNames)
                when (result) {
                    is Result.Success -> {
                        val restoreResults = result.data
                        for (restoreResult in restoreResults) {
                            val entry = RestoreEntry(
                                backupId = backupId,
                                packageName = restoreResult.packageName,
                                previousVersionCode = restoreResult.previousVersionCode,
                                previousVersionName = restoreResult.previousVersionName,
                                restoredVersionCode = restoreResult.restoredVersionCode,
                                restoredVersionName = restoreResult.restoredVersionName,
                                verificationResult = if (restoreResult.verificationPassed) "VERIFIED" else "FAILED",
                                installationResult = if (restoreResult.installationSucceeded) "INSTALLED" else "FAILED",
                                timestampMillis = System.currentTimeMillis(),
                                errorMessage = restoreResult.errorMessage,
                            )
                            restoreHistoryRepository.saveEntry(entry)
                        }
                        Result.Success(restoreResults)
                    }
                    is Result.Error -> Result.Error(result.exception)
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun verifyBackupIntegrity(backupId: String): Result<BackupIntegrityResult> {
        return withContext(Dispatchers.IO) {
            try {
                backupEngine.verifyBackup(backupId)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun getBackupHistory(): List<BackupEntry> {
        return backupHistoryRepository.getAllEntries()
    }

    override suspend fun getRestoreHistory(): List<RestoreEntry> {
        return restoreHistoryRepository.getAllEntries()
    }

    override suspend fun deleteBackup(backupId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                backupHistoryRepository.deleteEntry(backupId)
                Result.Success(true)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    suspend fun getBackupSettings(): BackupSettings {
        return backupSettingsRepository.getSettings()
    }

    suspend fun saveBackupSettings(settings: BackupSettings) {
        backupSettingsRepository.saveSettings(settings)
        backupScheduler.scheduleBackup(
            packageNames = emptyList(),
            intervalHours = settings.backupIntervalHours,
        )
    }
}

/** Backup engine implementation - creates .iyzb ZIP archives. */
class BackupEngineImpl(
    private val context: Context,
) : BackupEngine {

    override suspend fun createBackup(
        packageNames: List<String>,
        backupType: BackupType,
        destinationUri: String?,
    ): Result<BackupResult> {
        return withContext(Dispatchers.IO) {
            try {
                val backupId = UUID.randomUUID().toString()
                val now = System.currentTimeMillis()
                val tempDir = File(context.cacheDir, "backup_$backupId")
                tempDir.mkdirs()

                var totalSize = 0L
                var packageCount = 0
                val packages = mutableListOf<BackupPackage>()

                val pm = context.packageManager

                for (packageName in packageNames) {
                    try {
                        val appInfo = pm.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                        val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_META_DATA or PackageManager.GET_SIGNING_CERTIFICATES)

                        val appName = appInfo.loadLabel(pm)?.toString()
                        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                        val versionCode = pkgInfo.longVersionCode.toInt()
                        val versionName = pkgInfo.versionName

                        val sourceDir = appInfo.sourceDir
                        val apkFile = File(sourceDir)
                        val apkSha256 = if (apkFile.exists()) computeFileSha256(apkFile) else null
                        val apkSize = if (apkFile.exists()) apkFile.length() else 0L

                        val splitPaths = mutableListOf<String>()
                        val splitSha256s = mutableListOf<String>()
                        val splitSizes = mutableListOf<Long>()

                        val certSha256 = getSigningCertSha256(pm, packageName)

                        val permissions = pkgInfo.requestedPermissions?.toList() ?: emptyList()
                        val supportedAbisList = Build.SUPPORTED_ABIS.toList()

                        val backupPkg = BackupPackage(
                            packageName = packageName,
                            appName = appName,
                            versionCode = versionCode,
                            versionName = versionName,
                            isSystemApp = isSystem,
                            installTimeMillis = pkgInfo.firstInstallTime,
                            updateTimeMillis = pkgInfo.lastUpdateTime,
                            baseApkPath = sourceDir,
                            baseApkSha256 = apkSha256,
                            baseApkSize = apkSize,
                            splitApkPaths = splitPaths,
                            splitApkSha256s = splitSha256s,
                            splitApkSizes = splitSizes,
                            signingCertificateSha256 = certSha256,
                            permissions = permissions,
                            supportedAbis = supportedAbisList,
                            minSdk = pkgInfo.applicationInfo?.minSdkVersion?.let { it.toInt() },
                            targetSdk = pkgInfo.applicationInfo?.targetSdkVersion?.let { it.toInt() },
                        )

                        packages.add(backupPkg)
                        totalSize += apkSize
                        packageCount++
                    } catch (e: PackageManager.NameNotFoundException) {
                        // Skip apps that can't be found
                    }
                }

                val backupFileName = "backup_$backupId$BACKUP_EXTENSION"
                val backupFile = destinationUri?.let { File(it) } ?: File(context.cacheDir, backupFileName)

                if (backupFile.parentFile != null) {
                    backupFile.parentFile.mkdirs()
                }

                createIyzbArchive(backupFile, backupId, now, backupType, packages, context)

                val integrityResult = verifyBackupArchive(backupFile, packages)

                val result = BackupResult(
                    backupId = backupId,
                    status = if (integrityResult.isValid) BackupStatus.COMPLETED else BackupStatus.FAILED,
                    packageCount = packageCount,
                    totalSizeBytes = totalSize,
                    integrityStatus = integrityResult.integrityStatus,
                    failureReason = if (integrityResult.isValid) null else integrityResult.errorMessage,
                    destinationUri = backupFile.absolutePath,
                )

                deleteRecursively(tempDir)

                Result.Success(result)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun verifyBackup(backupId: String): Result<BackupIntegrityResult> {
        return withContext(Dispatchers.IO) {
            Result.Error(IllegalStateException("Backup file path lookup not implemented"))
        }
    }

    override suspend fun listBackups(): Result<List<BackupEntry>> {
        return Result.Error(IllegalStateException("Use BackupHistoryRepository instead"))
    }

    override suspend fun deleteBackup(backupId: String): Result<Boolean> {
        return Result.Error(IllegalStateException("Use BackupHistoryRepository instead"))
    }

    override suspend fun getBackup(backupId: String): Result<BackupEntry?> {
        return Result.Error(IllegalStateException("Use BackupHistoryRepository instead"))
    }

    private fun createIyzbArchive(
        outputFile: File,
        backupId: String,
        timestamp: Long,
        backupType: BackupType,
        packages: List<BackupPackage>,
        context: Context,
    ) {
        val zipOut = ZipOutputStream(FileOutputStream(outputFile))
        try {
            val manifest = BackupManifest(
                formatVersion = BACKUP_FORMAT_VERSION,
                backupId = backupId,
                creationTimestampMillis = timestamp,
                backupType = backupType.name,
                totalPackages = packages.size,
                totalSizeBytes = packages.sumOf { it.baseApkSize },
                packages = packages,
                deviceInfo = BackupDeviceInfo(
                    manufacturer = Build.MANUFACTURER,
                    model = Build.MODEL,
                    sdkInt = Build.VERSION.SDK_INT,
                    supportedAbis = Build.SUPPORTED_ABIS.toList(),
                ),
                installeryzVersion = "1.0.0",
            )

            val manifestJson = kotlinx.serialization.json.Json.encodeToString(BackupManifest.serializer(), manifest)
            val manifestEntry = ZipEntry("manifest.json")
            zipOut.putNextEntry(manifestEntry)
            zipOut.write(manifestJson.toByteArray())
            zipOut.closeEntry()

            for (pkg in packages) {
                pkg.baseApkPath?.let { apkPath ->
                    val apkFile = File(apkPath)
                    if (apkFile.exists()) {
                        val entryName = "packages/${pkg.packageName}/base.apk"
                        val entry = ZipEntry(entryName)
                        zipOut.putNextEntry(entry)
                        val input = FileInputStream(apkFile)
                        try {
                            input.buffer().use { buffered ->
                                val buffer = ByteArray(8192)
                                var read: Int
                                while (buffered.read(buffer).also { read = it } != -1) {
                                    zipOut.write(buffer, 0, read)
                                }
                            }
                        } finally {
                            input.close()
                        }
                        zipOut.closeEntry()
                    }
                }

                for (i in pkg.splitApkPaths.indices) {
                    val splitFile = File(pkg.splitApkPaths[i])
                    if (splitFile.exists()) {
                        val entryName = "packages/${pkg.packageName}/splits/split_$i.apk"
                        val entry = ZipEntry(entryName)
                        zipOut.putNextEntry(entry)
                        val input = FileInputStream(splitFile)
                        try {
                            input.buffer().use { buffered ->
                                val buffer = ByteArray(8192)
                                var read: Int
                                while (buffered.read(buffer).also { read = it } != -1) {
                                    zipOut.write(buffer, 0, read)
                                }
                            }
                        } finally {
                            input.close()
                        }
                        zipOut.closeEntry()
                    }
                }
            }

            val checksums = packages.flatMap { pkg ->
                listOf(
                    ChecksumEntry("packages/${pkg.packageName}/base.apk", pkg.baseApkSha256 ?: "", pkg.baseApkSize)
                ) + pkg.splitApkPaths.indices.map { i ->
                    ChecksumEntry("packages/${pkg.packageName}/splits/split_$i.apk", pkg.splitApkSha256s.getOrNull(i) ?: "", pkg.splitApkSizes.getOrNull(i) ?: 0)
                }
            }
            val checksumsText = checksums.joinToString("\n") { "${it.sha256}  ${it.filePath}  ${it.size}" }
            val checksumEntry = ZipEntry("checksums/sha256.txt")
            zipOut.putNextEntry(checksumEntry)
            zipOut.write(checksumsText.toByteArray())
            zipOut.closeEntry()

        } finally {
            zipOut.close()
        }
    }

    private fun verifyBackupArchive(
        backupFile: File,
        packages: List<BackupPackage>,
    ): BackupIntegrityResult {
        val missingFiles = mutableListOf<String>()
        var verifiedCount = 0
        var failedCount = 0

        if (!backupFile.exists()) {
            return BackupIntegrityResult(
                isValid = false,
                integrityStatus = IntegrityStatus.CORRUPTED,
                verifiedChecksums = 0,
                failedChecksums = 0,
                missingFiles = listOf("Backup file not found"),
                errorMessage = "Backup file not found",
            )
        }

        for (pkg in packages) {
            val apkFile = File(pkg.baseApkPath ?: "")
            if (!apkFile.exists()) {
                missingFiles.add(pkg.packageName)
                failedCount++
            } else {
                val actualSha256 = computeFileSha256(apkFile)
                if (actualSha256 == pkg.baseApkSha256) {
                    verifiedCount++
                } else {
                    failedCount++
                }
            }
        }

        val isValid = failedCount == 0 && missingFiles.isEmpty()
        return BackupIntegrityResult(
            isValid = isValid,
            integrityStatus = if (isValid) IntegrityStatus.VERIFIED else IntegrityStatus.CORRUPTED,
            verifiedChecksums = verifiedCount,
            failedChecksums = failedCount,
            missingFiles = missingFiles,
            errorMessage = if (isValid) null else "Integrity verification failed",
        )
    }

    private fun computeFileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read: Int
            while (true) {
                read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return Base64.encodeToString(digest.digest(), Base64.NO_WRAP)
    }

    private fun getSigningCertSha256(pm: PackageManager, packageName: String): String? {
        return try {
            val pkgInfo = pm.getPackageInfo(
                packageName,
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            )
            val certs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.signingInfo?.apkContentsSigners?.toList() ?: emptyList()
            } else {
                pkgInfo.signatures?.toList() ?: emptyList()
            }
            if (certs.isEmpty()) null else {
                val der = certs[0].toByteArray()
                val digest = MessageDigest.getInstance("SHA-256").digest(der)
                Base64.encodeToString(digest, Base64.NO_WRAP)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun deleteRecursively(dir: File) {
        if (dir.exists()) {
            val files = dir.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.isDirectory) {
                        deleteRecursively(file)
                    } else {
                        file.delete()
                    }
                }
            }
            dir.delete()
        }
    }
}

/** Restore engine implementation. */
class RestoreEngineImpl(
    private val context: Context,
) : RestoreEngine {

    override suspend fun inspectBackup(backupFilePath: String): Result<BackupManifest> {
        return withContext(Dispatchers.IO) {
            Result.Error(IllegalStateException("Backup archive inspection not fully implemented"))
        }
    }

    override suspend fun restorePackages(
        backupId: String,
        packageNames: List<String>,
    ): Result<List<RestoreResult>> {
        return withContext(Dispatchers.IO) {
            try {
                val results = mutableListOf<RestoreResult>()
                for (packageName in packageNames) {
                    results.add(RestoreResult(
                        backupId = backupId,
                        packageName = packageName,
                        status = RestoreStatus.SKIPPED,
                        previousVersionCode = 0,
                        previousVersionName = null,
                        restoredVersionCode = 0,
                        restoredVersionName = null,
                        verificationPassed = false,
                        installationSucceeded = false,
                        errorMessage = "Restore not fully implemented - requires APK extraction and installation flow",
                    ))
                }
                Result.Success(results)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun restoreAllPackages(backupId: String): Result<List<RestoreResult>> {
        return Result.Error(IllegalStateException("Not implemented"))
    }

    override suspend fun getRestoreHistory(): List<RestoreEntry> {
        return emptyList()
    }
}

/** Backup scheduler implementation. */
class BackupSchedulerImpl(
    private val context: Context,
) : BackupScheduler {

    override suspend fun scheduleBackup(
        packageNames: List<String>,
        intervalHours: Int,
    ): Unit {
        // WorkManager-based scheduling would be implemented here
    }

    override suspend fun cancelScheduledBackup(): Unit {
    }

    override suspend fun getBackupSettings(): BackupSettings {
        return BackupSettings()
    }

    override suspend fun saveBackupSettings(settings: BackupSettings) {
    }
}
