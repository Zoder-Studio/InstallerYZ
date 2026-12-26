package com.installeryz.core.database

import com.installeryz.core.domain.AppHistoryRepository
import com.installeryz.core.domain.BackupManager
import com.installeryz.core.domain.DownloadManager
import com.installeryz.core.domain.DownloadRepository
import com.installeryz.core.domain.DownloadTask
import com.installeryz.core.domain.InstallationHistoryRepository
import com.installeryz.core.domain.InstalledAppRepository
import com.installeryz.core.domain.SecurityScanRepository
import com.installeryz.core.domain.YaraRuleSetRepository
import com.installeryz.core.models.AppHistoryEvent
import com.installeryz.core.models.AppEventType
import com.installeryz.core.models.AppVersion
import com.installeryz.core.models.DownloadStatus
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.InstalledApp
import com.installeryz.core.models.InstallationOutcome
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.core.models.SecurityReport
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