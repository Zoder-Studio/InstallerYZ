package com.installeryz.core.models

import kotlinx.serialization.Serializable

/**
 * Platform-independent result type. Used across domain, data, and feature layers
 * without leaking Android-specific types.
 */
@Serializable
sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
}

/** Generic identifier for any entity in the system. */
@Serializable
data class EntityId(val value: String)

/** A cryptographic hash digest with algorithm prefix (e.g. sha256:...). */
@Serializable
data class HashDigest(val algorithm: String, val value: String) {
    fun toHexString(): String = "$algorithm:$value"
}

/** Version information for an APK or app bundle. */
@Serializable
data class AppVersion(
    val code: Int,
    val name: String?,
    val minSdk: Int?,
    val targetSdk: Int?,
)

/** Operating-system compatibility constraints for a package. */
@Serializable
data class OsCompatibility(
    val minSdk: Int,
    val maxSdk: Int?,
    val supportedAbis: List<String>,
)

/** A package source location and its integrity metadata. */
@Serializable
data class PackageSource(
    val id: EntityId,
    val uri: String,
    val scheme: String, // "file", "content", "http", "https"
    val expectedHash: HashDigest?,
    val sizeInBytes: Long?,
)

/** Analysis result for a package (from archive inspection / signature verification). */
@Serializable
data class PackageAnalysis(
    val source: PackageSource,
    val format: PackageFormat,
    val sizeInBytes: Long,
    val sha256: HashDigest,
    val signatureValid: Boolean,
    val signingCertificateSha256: String?,
    val packageName: String?,
    val version: AppVersion?,
    val osCompatibility: OsCompatibility?,
    val splitApks: List<PackageSource>,
    val permissions: List<String>,
    val isDebuggable: Boolean,
    val analysisTimestampMillis: Long,
)

@Serializable
enum class PackageFormat {
    APK, XAPK, APKS, AAB, UNKNOWN
}

/** Threat severity levels used by the security engine. */
@Serializable
enum class ThreatSeverity {
    INFO, LOW, MEDIUM, HIGH, CRITICAL
}

/** A single security finding. */
@Serializable
data class SecurityFinding(
    val id: EntityId,
    val source: SecurityFindingSource,
    val severity: ThreatSeverity,
    val title: String,
    val description: String?,
    val ruleId: String?,
    val packageName: String?,
    val detectionTimestampMillis: Long,
)

@Serializable
enum class SecurityFindingSource {
    MALWAREBAZAAR, YARA_LOCAL, YARAIFY_CLOUD, SIGNATURE, PERMISSION, ARCHIVE, INTEGRITY
}

/** Aggregated security report for a package. */
@Serializable
data class SecurityReport(
    val packageName: String?,
    val sha256: HashDigest?,
    val findings: List<SecurityFinding>,
    val criticalFindings: List<SecurityFinding>,
    val highFindings: List<SecurityFinding>,
    val isBlocked: Boolean,
    val requiresConfirmation: Boolean,
    val generatedAtMillis: Long,
)

/** MalwareBazaar lookup response. */
@Serializable
data class MalwareBazaarResponse(
    val queryStatus: String, // "ok", "not_found", "error"
    val data: List<MalwareBazaarEntry>?,
    val errorMessage: String?,
)

@Serializable
data class MalwareBazaarEntry(
    val sha256Hash: String,
    val fileName: String?,
    val malwareType: String?,
    val signature: String?,
    val firstSeen: String?,
)

/** YARA ruleset metadata. */
@Serializable
data class YaraRuleSet(
    val id: EntityId,
    val name: String,
    val version: String,
    val sha256: HashDigest,
    val compiledChecksum: String?,
    val isLastKnownGood: Boolean,
    val isActive: Boolean,
    val createdAtMillis: Long,
    val sourceUrl: String?,
)

/** A single YARA scan result. */
@Serializable
data class YaraScanResult(
    val rulesetId: EntityId,
    val matchedRules: List<String>,
    val scanDurationMillis: Long,
    val timedOut: Boolean,
    val cancelled: Boolean,
)

/** Provider availability and capability metadata. */
@Serializable
data class ProviderInfo(
    val id: String,
    val name: String,
    val type: ProviderType,
    val available: Boolean,
    val authorized: Boolean,
    val supportedCapabilities: Set<ProviderCapability>,
    val lastError: String?,
)

@Serializable
enum class ProviderType {
    NATIVE, ADB, SHIZUKU, DHIZUKU
}

@Serializable
enum class ProviderCapability {
    SILENT_INSTALL, UNINSTALL, UPDATE, SPLIT_APK_INSTALL, BACKGROUND_INSTALL
}

/** Installation operation outcome. */
@Serializable
data class InstallationOutcome(
    val source: PackageSource,
    val providerId: String,
    val succeeded: Boolean,
    val cancelled: Boolean,
    val errorMessage: String?,
    val completedAtMillis: Long,
    val packageName: String?,
)

/** Installed application metadata. */
@Serializable
data class InstalledApp(
    val packageName: String,
    val versionCode: Int,
    val versionName: String?,
    val appName: String?,
    val iconData: ByteArray?,
    val isSystemApp: Boolean,
    val installTimeMillis: Long,
    val updateTimeMillis: Long,
    val isHidden: Boolean,
    val permissions: List<String>,
)

/** A download record. */
@Serializable
data class DownloadRecord(
    val id: EntityId,
    val url: String,
    val fileName: String,
    val destination: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val sha256: HashDigest?,
    val status: DownloadStatus,
    val createdAtMillis: Long,
    val completedAtMillis: Long?,
    val errorMessage: String?,
)

@Serializable
enum class DownloadStatus {
    PENDING, RUNNING, PAUSED, COMPLETED, FAILED, CANCELLED, VERIFYING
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

/** Application visibility state. */
@Serializable
data class LauncherVisibility(
    val visible: Boolean,
    val canRestore: Boolean,
    val lastChangedAtMillis: Long?,
)

/** Application filter categories for search and filtering. */
@Serializable
enum class AppFilterCategory {
    ALL, SYSTEM, USER, ENABLED, DISABLED, UPDATES_AVAILABLE
}

/** Application history event type. */
@Serializable
enum class AppEventType {
    INSTALL, UPDATE, UNINSTALL, BACKUP, EXPORT, LAUNCH, OTHER
}

/** Application history event persisted in database. */
@Serializable
data class AppHistoryEvent(
    val id: Int = 0,
    val packageName: String,
    val packageLabel: String?,
    val eventType: AppEventType,
    val details: String?,
    val timestampMillis: Long,
)
