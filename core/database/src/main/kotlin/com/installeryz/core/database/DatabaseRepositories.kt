package com.installeryz.core.database

import com.installeryz.core.domain.*
import com.installeryz.core.models.*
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
    override suspend fun saveAppEvent(event: AppHistoryEvent) =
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
