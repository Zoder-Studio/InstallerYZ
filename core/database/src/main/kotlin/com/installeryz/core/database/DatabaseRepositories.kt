package com.installeryz.core.database

import com.installeryz.core.domain.AppHistoryRepository
import com.installeryz.core.domain.BackupHistoryRepository
import com.installeryz.core.domain.BackupManager
import com.installeryz.core.domain.BackupSettingsRepository
import com.installeryz.core.domain.DownloadManager
import com.installeryz.core.domain.DownloadRepository
import com.installeryz.core.domain.DownloadTask
import com.installeryz.core.domain.InstallationHistoryRepository
import com.installeryz.core.domain.InstalledAppRepository
import com.installeryz.core.domain.ProviderSettingsRepository
import com.installeryz.core.domain.ProviderOperationHistoryRepository
import com.installeryz.core.domain.ProviderSettings
import com.installeryz.core.domain.ProviderOperationRecord
import com.installeryz.core.domain.ProviderSelectionMode
import com.installeryz.core.domain.ProviderFallbackPolicy
import com.installeryz.core.domain.ProviderConfirmationPolicy
import com.installeryz.core.domain.RestoreHistoryRepository
import com.installeryz.core.domain.SecurityPolicyRepository
import com.installeryz.core.domain.SecurityScanRepository
import com.installeryz.core.domain.SecuritySettingsRepository
import com.installeryz.core.models.SecurityPolicy
import com.installeryz.core.models.SecurityPolicyAction
import com.installeryz.core.models.SecuritySettings
import com.installeryz.core.domain.UpdateHistoryRepository
import com.installeryz.core.domain.UpdateSettingsRepository
import com.installeryz.core.domain.YaraRuleSetRepository
import com.installeryz.core.models.AppHistoryEvent
import com.installeryz.core.models.AppEventType
import com.installeryz.core.models.AppVersion
import com.installeryz.core.models.BackupEntry
import com.installeryz.core.models.BackupSettings
import com.installeryz.core.models.DownloadStatus
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.InstallationOutcome
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.RestoreEntry
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.core.models.SecurityReport
import com.installeryz.core.models.UpdateHistoryEntry
import com.installeryz.core.models.UpdateSettings
import com.installeryz.core.models.YaraRuleSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppRepositoryImpl(private val dao: InstalledAppDao) : InstalledAppRepository {
    override suspend fun getInstalledApps(): Result<List<InstalledApp>> =
        withContext(Dispatchers.Default) {
            Result.Success(dao.getAll().map { toDomain(it) })
        }

    override suspend fun getAppDetails(packageName: String): Result<InstalledApp> =
        withContext(Dispatchers.Default) {
            dao.getByPackageName(packageName)?.let { Result.Success(toDomain(it)) }
                ?: Result.Error(IllegalStateException("App not found: $packageName"))
        }

    private fun toDomain(e: InstalledAppEntity): InstalledApp =
        InstalledApp(
            packageName = e.packageName,
            versionCode = e.versionCode,
            versionName = e.versionName,
            appName = e.appName,
            iconData = null,
            isSystemApp = e.isSystemApp,
            installTimeMillis = e.installTimeMillis,
            updateTimeMillis = e.updateTimeMillis,
            isHidden = e.isHidden,
            permissions = emptyList(),
        )
}

class InstallationHistoryRepositoryImpl(private val dao: InstallationHistoryDao) : InstallationHistoryRepository {
    override suspend fun saveOutcome(outcome: InstallationOutcome) =
        dao.insert(InstallationHistoryEntity(
            packageName = outcome.packageName,
            providerId = outcome.providerId,
            succeeded = outcome.succeeded,
            cancelled = outcome.cancelled,
            errorMessage = outcome.errorMessage,
            completedAtMillis = outcome.completedAtMillis,
            sourceUri = outcome.source?.uri,
        ))

    override suspend fun getHistory(): List<InstallationOutcome> =
        dao.getAll().map { entity ->
            InstallationOutcome(
                source = PackageSource(
                    id = EntityId(entity.id.toString()),
                    uri = entity.sourceUri ?: "",
                    scheme = "file",
                    expectedHash = null,
                    sizeInBytes = null,
                ),
                providerId = entity.providerId,
                succeeded = entity.succeeded,
                cancelled = entity.cancelled,
                errorMessage = entity.errorMessage,
                completedAtMillis = entity.completedAtMillis,
                packageName = entity.packageName,
            )
        }
}

class SecurityScanRepositoryImpl(private val dao: MalwareScanDao) : SecurityScanRepository {
    override suspend fun saveScan(report: SecurityReport) {}
    override suspend fun getScansForPackage(packageName: String): List<SecurityReport> = emptyList()
}

class YaraRuleSetRepositoryImpl(private val dao: YaraRuleSetDao) : YaraRuleSetRepository {
    override suspend fun saveRuleSet(ruleset: YaraRuleSet) {}
    override suspend fun getActiveRuleSet(): YaraRuleSet? = null
    override suspend fun getLastKnownGood(): YaraRuleSet? = null
    override suspend fun listRuleSets(): List<YaraRuleSet> = emptyList()
}

class AppHistoryEventRepositoryImpl(private val dao: AppHistoryEventDao) : AppHistoryRepository {
    override suspend fun saveAppEvent(event: com.installeryz.core.models.AppHistoryEvent) =
        withContext(Dispatchers.IO) {
            dao.insert(AppHistoryEventEntity(
                id = event.id,
                packageName = event.packageName,
                packageLabel = event.packageLabel,
                eventType = event.eventType.name,
                details = event.details,
                timestampMillis = event.timestampMillis,
            ))
        }

    override suspend fun getAppEvents(packageName: String?): List<AppHistoryEvent> =
        withContext(Dispatchers.IO) {
            val entities = if (packageName != null) {
                dao.getByPackageName(packageName)
            } else {
                dao.getAll()
            }
            entities.map { toDomain(it) }
        }

    override suspend fun getAllAppEvents(): List<AppHistoryEvent> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    private fun toDomain(e: AppHistoryEventEntity): AppHistoryEvent =
        AppHistoryEvent(
            id = e.id,
            packageName = e.packageName,
            packageLabel = e.packageLabel,
            eventType = AppEventType.valueOf(e.eventType),
            details = e.details,
            timestampMillis = e.timestampMillis,
        )
}

class DownloadRepositoryImpl(private val dao: DownloadDao) : DownloadRepository {
    override suspend fun insert(task: DownloadTask) =
        withContext(Dispatchers.IO) {
            dao.insert(DownloadTaskEntity(
                id = task.id,
                url = task.url,
                fileName = task.fileName,
                destination = task.destination,
                mimeType = task.mimeType,
                totalBytes = task.totalBytes,
                downloadedBytes = task.downloadedBytes,
                progressPercent = task.progressPercent,
                downloadSpeed = task.downloadSpeed,
                estimatedRemainingSeconds = task.estimatedRemainingSeconds,
                createdAtMillis = task.createdAtMillis,
                completedAtMillis = task.completedAtMillis,
                status = task.status.name,
                errorMessage = task.errorMessage,
                httpStatus = task.httpStatus,
                etag = task.etag,
                lastModified = task.lastModified,
                expectedSha256 = task.expectedSha256,
                actualSha256 = task.actualSha256,
                resumeOffset = task.resumeOffset,
                retryCount = task.retryCount,
                maxRetries = task.maxRetries,
            ))
        }

    override suspend fun update(task: DownloadTask) =
        withContext(Dispatchers.IO) {
            dao.update(DownloadTaskEntity(
                id = task.id,
                url = task.url,
                fileName = task.fileName,
                destination = task.destination,
                mimeType = task.mimeType,
                totalBytes = task.totalBytes,
                downloadedBytes = task.downloadedBytes,
                progressPercent = task.progressPercent,
                downloadSpeed = task.downloadSpeed,
                estimatedRemainingSeconds = task.estimatedRemainingSeconds,
                createdAtMillis = task.createdAtMillis,
                completedAtMillis = task.completedAtMillis,
                status = task.status.name,
                errorMessage = task.errorMessage,
                httpStatus = task.httpStatus,
                etag = task.etag,
                lastModified = task.lastModified,
                expectedSha256 = task.expectedSha256,
                actualSha256 = task.actualSha256,
                resumeOffset = task.resumeOffset,
                retryCount = task.retryCount,
                maxRetries = task.maxRetries,
            ))
        }

    override suspend fun delete(downloadId: String) =
        withContext(Dispatchers.IO) {
            dao.delete(downloadId)
        }

    override suspend fun getById(downloadId: String): DownloadTask? =
        withContext(Dispatchers.IO) {
            dao.getById(downloadId)?.let { toDomain(it) }
        }

    override suspend fun getAll(): List<DownloadTask> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    override suspend fun getByStatus(status: DownloadStatus): List<DownloadTask> =
        withContext(Dispatchers.IO) {
            dao.getByStatus(status.name).map { toDomain(it) }
        }

    override suspend fun deleteAll() =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
        }

    private fun toDomain(e: DownloadTaskEntity): DownloadTask =
        DownloadTask(
            id = e.id,
            url = e.url,
            fileName = e.fileName,
            destination = e.destination,
            mimeType = e.mimeType,
            totalBytes = e.totalBytes,
            downloadedBytes = e.downloadedBytes,
            progressPercent = e.progressPercent,
            downloadSpeed = e.downloadSpeed,
            estimatedRemainingSeconds = e.estimatedRemainingSeconds,
            createdAtMillis = e.createdAtMillis,
            completedAtMillis = e.completedAtMillis,
            status = DownloadStatus.valueOf(e.status),
            errorMessage = e.errorMessage,
            httpStatus = e.httpStatus,
            etag = e.etag,
            lastModified = e.lastModified,
            expectedSha256 = e.expectedSha256,
            actualSha256 = e.actualSha256,
            resumeOffset = e.resumeOffset,
            retryCount = e.retryCount,
            maxRetries = e.maxRetries,
        )
}
class UpdateHistoryRepositoryImpl(private val dao: UpdateHistoryDao) : UpdateHistoryRepository {
    override suspend fun saveEntry(entry: UpdateHistoryEntry) =
        withContext(Dispatchers.IO) {
            dao.insert(UpdateHistoryEntity(
                packageName = entry.packageName,
                appName = entry.appName,
                previousVersionCode = entry.previousVersionCode,
                previousVersionName = entry.previousVersionName,
                newVersionCode = entry.newVersionCode,
                newVersionName = entry.newVersionName,
                sourceId = entry.sourceId,
                sourceName = entry.sourceName,
                downloadStatus = entry.downloadStatus,
                verificationStatus = entry.verificationStatus,
                installationStatus = entry.installationStatus,
                timestampMillis = entry.timestampMillis,
                errorMessage = entry.errorMessage,
                sha256 = entry.sha256,
                downloadTaskId = entry.downloadTaskId,
            ))
            Unit
        }

    override suspend fun getAllEntries(): List<UpdateHistoryEntry> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    override suspend fun getEntriesForPackage(packageName: String): List<UpdateHistoryEntry> =
        withContext(Dispatchers.IO) {
            dao.getByPackageName(packageName).map { toDomain(it) }
        }

    override suspend fun deleteAllEntries() =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
        }

    private fun toDomain(e: UpdateHistoryEntity): UpdateHistoryEntry =
        UpdateHistoryEntry(
            id = e.id,
            packageName = e.packageName,
            appName = e.appName,
            previousVersionCode = e.previousVersionCode,
            previousVersionName = e.previousVersionName,
            newVersionCode = e.newVersionCode,
            newVersionName = e.newVersionName,
            sourceId = e.sourceId,
            sourceName = e.sourceName,
            downloadStatus = e.downloadStatus,
            verificationStatus = e.verificationStatus,
            installationStatus = e.installationStatus,
            timestampMillis = e.timestampMillis,
            errorMessage = e.errorMessage,
            sha256 = e.sha256,
            downloadTaskId = e.downloadTaskId,
        )
}

class UpdateSettingsRepositoryImpl(private val dao: UpdateSettingsDao) : UpdateSettingsRepository {
    override suspend fun saveSettings(settings: UpdateSettings) =
        withContext(Dispatchers.IO) {
            dao.insert(UpdateSettingsEntity(
                autoCheckEnabled = if (settings.autoCheckEnabled) 1 else 0,
                checkIntervalHours = settings.checkIntervalHours,
                checkOnWifiOnly = if (settings.checkOnWifiOnly) 1 else 0,
                batteryAware = if (settings.batteryAware) 1 else 0,
                lastCheckMillis = settings.lastCheckMillis,
                nextCheckMillis = settings.nextCheckMillis,
                lastSuccessfulCheckMillis = settings.lastSuccessfulCheckMillis,
            ))
            Unit
        }

    override suspend fun getSettings(): UpdateSettings =
        withContext(Dispatchers.IO) {
            dao.getSettings()?.let { toDomain(it) }
                ?: UpdateSettings()
        }

    private fun toDomain(e: UpdateSettingsEntity): UpdateSettings =
        UpdateSettings(
            autoCheckEnabled = e.autoCheckEnabled != 0,
            checkIntervalHours = e.checkIntervalHours,
            checkOnWifiOnly = e.checkOnWifiOnly != 0,
            batteryAware = e.batteryAware != 0,
            lastCheckMillis = e.lastCheckMillis,
            nextCheckMillis = e.nextCheckMillis,
            lastSuccessfulCheckMillis = e.lastSuccessfulCheckMillis,
        )
}


class BackupHistoryRepositoryImpl(private val dao: BackupDao) : BackupHistoryRepository {
    override suspend fun saveEntry(entry: BackupEntry) =
        withContext(Dispatchers.IO) {
            dao.insert(BackupEntity(
                backupId = entry.backupId,
                backupFileName = entry.backupFileName,
                backupType = entry.backupType,
                destinationUri = entry.destinationUri,
                creationTimestampMillis = entry.creationTimestampMillis,
                packageCount = entry.packageCount,
                totalSizeBytes = entry.totalSizeBytes,
                integrityStatus = entry.integrityStatus,
                encryptionStatus = entry.encryptionStatus,
                status = entry.status,
                failureReason = entry.failureReason,
                appInventory = entry.appInventory,
                relatedRestoreId = entry.relatedRestoreId,
            ))
            Unit
        }

    override suspend fun getAllEntries(): List<BackupEntry> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    override suspend fun getEntry(backupId: String): BackupEntry? =
        withContext(Dispatchers.IO) {
            dao.getById(backupId)?.let { toDomain(it) }
        }

    override suspend fun deleteEntry(backupId: String) =
        withContext(Dispatchers.IO) {
            dao.deleteById(backupId)
            Unit
        }

    override suspend fun deleteAllEntries() =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
            Unit
        }

    private fun toDomain(e: BackupEntity): BackupEntry =
        BackupEntry(
            id = e.id,
            backupId = e.backupId,
            backupFileName = e.backupFileName,
            backupType = e.backupType,
            destinationUri = e.destinationUri,
            creationTimestampMillis = e.creationTimestampMillis,
            packageCount = e.packageCount,
            totalSizeBytes = e.totalSizeBytes,
            integrityStatus = e.integrityStatus,
            encryptionStatus = e.encryptionStatus,
            status = e.status,
            failureReason = e.failureReason,
            appInventory = e.appInventory,
            relatedRestoreId = e.relatedRestoreId,
        )
}

class RestoreHistoryRepositoryImpl(private val dao: RestoreDao) : RestoreHistoryRepository {
    override suspend fun saveEntry(entry: RestoreEntry) =
        withContext(Dispatchers.IO) {
            dao.insert(RestoreEntity(
                backupId = entry.backupId,
                packageName = entry.packageName,
                previousVersionCode = entry.previousVersionCode,
                previousVersionName = entry.previousVersionName,
                restoredVersionCode = entry.restoredVersionCode,
                restoredVersionName = entry.restoredVersionName,
                verificationResult = entry.verificationResult,
                installationResult = entry.installationResult,
                timestampMillis = entry.timestampMillis,
                errorMessage = entry.errorMessage,
            ))
            Unit
        }

    override suspend fun getAllEntries(): List<RestoreEntry> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    override suspend fun getEntriesForPackage(packageName: String): List<RestoreEntry> =
        withContext(Dispatchers.IO) {
            dao.getByPackageName(packageName).map { toDomain(it) }
        }

    override suspend fun deleteAllEntries() =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
            Unit
        }

    private fun toDomain(e: RestoreEntity): RestoreEntry =
        RestoreEntry(
            id = e.id,
            backupId = e.backupId,
            packageName = e.packageName,
            previousVersionCode = e.previousVersionCode,
            previousVersionName = e.previousVersionName,
            restoredVersionCode = e.restoredVersionCode,
            restoredVersionName = e.restoredVersionName,
            verificationResult = e.verificationResult,
            installationResult = e.installationResult,
            timestampMillis = e.timestampMillis,
            errorMessage = e.errorMessage,
        )
}

class BackupSettingsRepositoryImpl(private val dao: BackupSettingsDao) : BackupSettingsRepository {
    override suspend fun saveSettings(settings: BackupSettings) =
        withContext(Dispatchers.IO) {
            dao.insert(BackupSettingsEntity(
                autoBackupEnabled = if (settings.autoBackupEnabled) 1 else 0,
                backupIntervalHours = settings.backupIntervalHours,
                backupDestination = settings.backupDestination,
                maxBackupCount = settings.maxBackupCount,
                autoCleanupEnabled = if (settings.autoCleanupEnabled) 1 else 0,
                lastBackupMillis = settings.lastBackupMillis,
                nextBackupMillis = settings.nextBackupMillis,
                lastSuccessfulBackupMillis = settings.lastSuccessfulBackupMillis,
            ))
            Unit
        }

    override suspend fun getSettings(): BackupSettings =
        withContext(Dispatchers.IO) {
            dao.getSettings()?.let { toDomain(it) }
                ?: BackupSettings()
        }

    private fun toDomain(e: BackupSettingsEntity): BackupSettings =
        BackupSettings(
            autoBackupEnabled = e.autoBackupEnabled != 0,
            backupIntervalHours = e.backupIntervalHours,
            backupDestination = e.backupDestination,
            maxBackupCount = e.maxBackupCount,
            autoCleanupEnabled = e.autoCleanupEnabled != 0,
            lastBackupMillis = e.lastBackupMillis,
            nextBackupMillis = e.nextBackupMillis,
            lastSuccessfulBackupMillis = e.lastSuccessfulBackupMillis,
        )
}

class ProviderSettingsRepositoryImpl(private val dao: ProviderSettingsDao) : ProviderSettingsRepository {
    override suspend fun saveSettings(settings: ProviderSettings) =
        withContext(Dispatchers.IO) {
            dao.insert(ProviderSettingsEntity(
                selectionMode = settings.selectionMode.name,
                defaultProviderId = settings.defaultProviderId,
                fallbackPolicy = settings.fallbackPolicy.name,
                confirmationPolicy = settings.confirmationPolicy.name,
            ))
            Unit
        }

    override suspend fun getSettings(): ProviderSettings =
        withContext(Dispatchers.IO) {
            dao.getSettings()?.let { toDomain(it) }
                ?: ProviderSettings()
        }

    private fun toDomain(e: ProviderSettingsEntity): ProviderSettings =
        ProviderSettings(
            selectionMode = ProviderSelectionMode.valueOf(e.selectionMode),
            defaultProviderId = e.defaultProviderId,
            providerPriorities = emptyList(), // Loaded separately via ProviderPriorityDao
            fallbackPolicy = ProviderFallbackPolicy.valueOf(e.fallbackPolicy),
            confirmationPolicy = ProviderConfirmationPolicy.valueOf(e.confirmationPolicy),
        )
}

class ProviderOperationHistoryRepositoryImpl(private val dao: ProviderOperationDao) : ProviderOperationHistoryRepository {
    override suspend fun saveRecord(record: ProviderOperationRecord) =
        withContext(Dispatchers.IO) {
            dao.insert(ProviderOperationEntity(
                operationId = record.id,
                providerId = record.providerId,
                packageName = record.packageName,
                operationType = record.operationType,
                timestampMillis = record.timestampMillis,
                result = record.result,
                failureReason = record.failureReason,
                wasFallback = if (record.wasFallback) 1 else 0,
                userSelected = if (record.userSelected) 1 else 0,
            ))
            Unit
        }

    override suspend fun getAllRecords(): List<ProviderOperationRecord> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { toDomain(it) }
        }

    override suspend fun getRecordsForProvider(providerId: String): List<ProviderOperationRecord> =
        withContext(Dispatchers.IO) {
            dao.getByProviderId(providerId).map { toDomain(it) }
        }

    override suspend fun getRecordsForPackage(packageName: String): List<ProviderOperationRecord> =
        withContext(Dispatchers.IO) {
            dao.getByPackageName(packageName).map { toDomain(it) }
        }

    override suspend fun deleteAllRecords() =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
            Unit
        }

    private fun toDomain(e: ProviderOperationEntity): ProviderOperationRecord =
        ProviderOperationRecord(
            id = e.operationId,
            providerId = e.providerId,
            packageName = e.packageName,
            operationType = e.operationType,
            timestampMillis = e.timestampMillis,
            result = e.result,
            failureReason = e.failureReason,
            wasFallback = e.wasFallback != 0,
            userSelected = e.userSelected != 0,
        )
}

class SecurityPolicyRepositoryImpl(private val dao: SecurityPolicyDao) : SecurityPolicyRepository {
    override suspend fun savePolicy(policy: SecurityPolicy) =
        withContext(Dispatchers.IO) {
            dao.insert(SecurityPolicyEntity(
                clean = policy.clean.name,
                low = policy.low.name,
                medium = policy.medium.name,
                high = policy.high.name,
                critical = policy.critical.name,
                unknown = policy.unknown.name,
                scanFailed = policy.scanFailed.name,
            ))
            Unit
        }

    override suspend fun getPolicy(): SecurityPolicy =
        withContext(Dispatchers.IO) {
            dao.getPolicy()?.let { toDomain(it) }
                ?: SecurityPolicy()
        }

    private fun toDomain(e: SecurityPolicyEntity): SecurityPolicy =
        SecurityPolicy(
            clean = SecurityPolicyAction.valueOf(e.clean),
            low = SecurityPolicyAction.valueOf(e.low),
            medium = SecurityPolicyAction.valueOf(e.medium),
            high = SecurityPolicyAction.valueOf(e.high),
            critical = SecurityPolicyAction.valueOf(e.critical),
            unknown = SecurityPolicyAction.valueOf(e.unknown),
            scanFailed = SecurityPolicyAction.valueOf(e.scanFailed),
        )
}

class SecuritySettingsRepositoryImpl(private val dao: SecuritySettingsDao) : SecuritySettingsRepository {
    override suspend fun saveSettings(settings: SecuritySettings) =
        withContext(Dispatchers.IO) {
            dao.insert(SecuritySettingsEntity(
                malwareBazaarEnabled = if (settings.malwareBazaarEnabled) 1 else 0,
                yaraLocalEnabled = if (settings.yaraLocalEnabled) 1 else 0,
                yaraifyEnabled = if (settings.yaraifyEnabled) 1 else 0,
                yaraifyApiKey = settings.yaraifyApiKey,
                autoScanDownloads = if (settings.autoScanDownloads) 1 else 0,
                autoScanUpdates = if (settings.autoScanUpdates) 1 else 0,
                autoScanBackups = if (settings.autoScanBackups) 1 else 0,
                scanOnInstall = if (settings.scanOnInstall) 1 else 0,
                securityPolicyJson = "", // Would be JSON serialized
                ruleUpdateIntervalHours = settings.ruleUpdateIntervalHours,
                lastRuleUpdateMillis = settings.lastRuleUpdateMillis,
            ))
            Unit
        }

    override suspend fun getSettings(): SecuritySettings =
        withContext(Dispatchers.IO) {
            dao.getSettings()?.let { toDomain(it) }
                ?: SecuritySettings()
        }

    private fun toDomain(e: SecuritySettingsEntity): SecuritySettings =
        SecuritySettings(
            malwareBazaarEnabled = e.malwareBazaarEnabled != 0,
            yaraLocalEnabled = e.yaraLocalEnabled != 0,
            yaraifyEnabled = e.yaraifyEnabled != 0,
            yaraifyApiKey = e.yaraifyApiKey,
            autoScanDownloads = e.autoScanDownloads != 0,
            autoScanUpdates = e.autoScanUpdates != 0,
            autoScanBackups = e.autoScanBackups != 0,
            scanOnInstall = e.scanOnInstall != 0,
            securityPolicy = SecurityPolicy(),
            ruleUpdateIntervalHours = e.ruleUpdateIntervalHours,
            lastRuleUpdateMillis = e.lastRuleUpdateMillis,
        )
}
