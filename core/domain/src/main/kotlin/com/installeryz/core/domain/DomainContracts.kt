package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.serialization.Serializable

/** Use case contract: resolve a package source into an analyzed package. */
interface PackageResolver {
    suspend fun resolve(source: PackageSource): Result<PackageAnalysis>
}

/** Use case contract: perform security analysis on a package. */
interface SecurityAnalyzer {
    suspend fun analyze(analysis: PackageAnalysis): Result<SecurityReport>
}

/** Use case contract: install a package through the hybrid engine. */
interface Installer {
    suspend fun install(source: PackageSource): Result<InstallationOutcome>
    suspend fun uninstall(packageName: String): Result<Boolean>
}

/** Use case contract: uninstall an installed app. */
interface AppUninstaller {
    suspend fun uninstall(packageName: String): Result<Boolean>
}

/** Use case contract: query installed applications. */
interface InstalledAppRepository {
    suspend fun getInstalledApps(): Result<List<InstalledApp>>
    suspend fun getAppDetails(packageName: String): Result<InstalledApp>
}

/** Use case contract: launch an installed app. */
interface AppLauncher {
    suspend fun launch(packageName: String): Result<Unit>
}

/** Use case contract: export APK for an installed app. */
interface ApkExporter {
    suspend fun export(packageName: String): Result<String> // returns output path
}

/** Use case contract: download a URL to a destination. */
interface Downloader {
    suspend fun download(url: String, destination: String): Result<DownloadRecord>
}

/** Use case contract: list backup sets. */
interface BackupManager {
    suspend fun listBackups(): Result<List<String>>
    suspend fun createBackup(packageNames: List<String>): Result<String>
    suspend fun restoreBackup(backupId: String): Result<Boolean>
}

/** Use case contract: manage launcher visibility. */
interface VisibilityManager {
    suspend fun isLauncherVisible(): Result<LauncherVisibility>
    suspend fun setLauncherVisible(visible: Boolean): Result<LauncherVisibility>
}

/** Repository contract: persist/retrieve security scans. */
interface SecurityScanRepository {
    suspend fun saveScan(report: SecurityReport)
    suspend fun getScansForPackage(packageName: String): List<SecurityReport>
}

/** Repository contract: persist/retrieve YARA rulesets. */
interface YaraRuleSetRepository {
    suspend fun saveRuleSet(ruleset: YaraRuleSet)
    suspend fun getActiveRuleSet(): YaraRuleSet?
    suspend fun getLastKnownGood(): YaraRuleSet?
    suspend fun listRuleSets(): List<YaraRuleSet>
}

/** Repository contract: persist installation history. */
interface InstallationHistoryRepository {
    suspend fun saveOutcome(outcome: InstallationOutcome)
    suspend fun getHistory(): List<InstallationOutcome>
}

/** Use case contract: search installed applications by name or package name. */
interface InstalledAppSearcher {
    suspend fun searchApps(query: String): Result<List<InstalledApp>>
    suspend fun filterApps(category: AppFilterCategory): Result<List<InstalledApp>>
}

/** App filter categories. */
enum class AppFilterCategory {
    ALL, SYSTEM, USER, ENABLED, DISABLED, UPDATES_AVAILABLE
}

/** Use case contract: application actions (launch, uninstall, export). */
interface AppActionService {
    suspend fun launchApp(packageName: String): Result<Unit>
    suspend fun uninstallApp(packageName: String): Result<Boolean>
    suspend fun exportApk(packageName: String): Result<String> // returns output URI/path
}

/** Repository contract: application history events. */
interface AppHistoryRepository {
    suspend fun saveAppEvent(event: com.installeryz.core.models.AppHistoryEvent)
    suspend fun getAppEvents(packageName: String?): List<com.installeryz.core.models.AppHistoryEvent>
    suspend fun getAllAppEvents(): List<com.installeryz.core.models.AppHistoryEvent>
}

/** Use case contract: download manager - orchestrate download tasks. */
interface DownloadManager {
    suspend fun addDownload(url: String, fileName: String, destination: String, expectedSha256: String?): Result<DownloadTask>
    suspend fun getDownload(downloadId: String): Result<DownloadTask>
    suspend fun getAllDownloads(): Result<List<DownloadTask>>
    suspend fun pauseDownload(downloadId: String): Result<Unit>
    suspend fun resumeDownload(downloadId: String): Result<Unit>
    suspend fun cancelDownload(downloadId: String): Result<Unit>
    suspend fun retryDownload(downloadId: String): Result<Unit>
    suspend fun removeDownload(downloadId: String): Result<Unit>
    suspend fun getDownloadsByStatus(status: DownloadStatus): Result<List<DownloadTask>>
}

/** Use case contract: download scheduler - WorkManager-based scheduling. */
interface DownloadScheduler {
    suspend fun scheduleDownload(downloadId: String)
    suspend fun cancelScheduledDownload(downloadId: String)
    suspend fun resumeAllPendingDownloads()
}

/** Repository contract: download persistence. */
interface DownloadRepository {
    suspend fun insert(task: DownloadTask)
    suspend fun update(task: DownloadTask)
    suspend fun delete(downloadId: String)
    suspend fun getById(downloadId: String): DownloadTask?
    suspend fun getAll(): List<DownloadTask>
    suspend fun getByStatus(status: DownloadStatus): List<DownloadTask>
    suspend fun deleteAll()
}

/** Download task - persisted download state. */
@Serializable
data class DownloadTask(
    val id: String,
    val url: String,
    val fileName: String,
    val destination: String,
    val mimeType: String?,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val progressPercent: Int,
    val downloadSpeed: Long?,
    val estimatedRemainingSeconds: Long?,
    val createdAtMillis: Long,
    val completedAtMillis: Long?,
    val status: DownloadStatus,
    val errorMessage: String?,
    val httpStatus: Int?,
    val etag: String?,
    val lastModified: String?,
    val expectedSha256: String?,
    val actualSha256: String?,
    val resumeOffset: Long,
    val retryCount: Int,
    val maxRetries: Int,
)

/** Download task creation parameters. */
data class DownloadRequest(
    val url: String,
    val fileName: String,
    val destination: String,
    val expectedSha256: String?,
)

