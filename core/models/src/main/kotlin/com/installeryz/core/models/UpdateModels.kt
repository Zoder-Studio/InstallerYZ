package com.installeryz.core.models

import kotlinx.serialization.Serializable

/** Result of comparing installed version vs available update version. */
@Serializable
enum class UpdateComparison {
    NEWER_AVAILABLE,
    UP_TO_DATE,
    DOWNGRADE,
    INCOMPARABLE,
    UNKNOWN
}

/** Severity/priority of an available update. */
@Serializable
enum class UpdatePriority {
    CRITICAL,    // Security fix or critical bug
    RECOMMENDED, // Feature update or improvement
    OPTIONAL,    // Minor update
    UNKNOWN
}

/** Status of an update candidate's compatibility verification. */
@Serializable
enum class UpdateVerificationStatus {
    PENDING,
    VERIFIED,
    INCOMPATIBLE,
    UNVERIFIED,
    BLOCKED
}

/** Status of an individual update operation within a batch. */
@Serializable
enum class UpdateOperationStatus {
    PENDING,
    DOWNLOADING,
    DOWNLOAD_COMPLETED,
    VERIFYING,
    VERIFIED,
    INSTALLING,
    INSTALLED,
    FAILED,
    CANCELLED,
    SKIPPED
}

/** Metadata describing an available update for an installed application. */
@Serializable
data class UpdateCandidate(
    val packageName: String,
    val appName: String?,
    val installedVersionCode: Int,
    val installedVersionName: String?,
    val latestVersionCode: Int,
    val latestVersionName: String?,
    val comparison: UpdateComparison,
    val priority: UpdatePriority,
    val downloadUrl: String?,
    val fileSize: Long?,
    val sha256: String?,
    val format: String?, // "apk", "xapk", "apks", "aab"
    val releaseNotes: String?,
    val minSdk: Int?,
    val supportedAbis: List<String>,
    val signingCertificateSha256: String?,
    val releaseTimestampMillis: Long?,
    val sourceId: String,
    val sourceName: String,
    val verificationStatus: UpdateVerificationStatus = UpdateVerificationStatus.PENDING,
    val verificationReasons: List<String> = emptyList(),
    val downloadId: String? = null,
)

/** Describes an update source that provides metadata about available updates. */
@Serializable
data class UpdateSource(
    val id: String,
    val name: String,
    val type: UpdateSourceType,
    val enabled: Boolean = true,
    val metadataUrl: String?,
    val localMetadataPath: String?,
    val lastCheckedMillis: Long? = null,
    val lastError: String?,
)

@Serializable
enum class UpdateSourceType {
    DIRECT_URL,      // Single direct metadata URL
    LOCAL_FILE,      // Local metadata file
    REPOSITORY,      // Configured repository
    FUTURE_RESERVED  // Reserved for future Repository Manager integration
}

/** Result of an update detection operation. */
@Serializable
data class UpdateDetectionResult(
    val candidates: List<UpdateCandidate>,
    val checkedAtMillis: Long,
    val sourcesChecked: List<String>,
    val errors: List<String> = emptyList(),
)

/** Result of verifying an update candidate. */
@Serializable
data class UpdateVerificationResult(
    val packageName: String,
    val verified: Boolean,
    val status: UpdateVerificationStatus,
    val reasons: List<String>,
)

/** Persisted update history entry. */
@Serializable
data class UpdateHistoryEntry(
    val id: Int = 0,
    val packageName: String,
    val appName: String?,
    val previousVersionCode: Int,
    val previousVersionName: String?,
    val newVersionCode: Int,
    val newVersionName: String?,
    val sourceId: String,
    val sourceName: String,
    val downloadStatus: String,
    val verificationStatus: String,
    val installationStatus: String,
    val timestampMillis: Long,
    val errorMessage: String?,
    val sha256: String?,
    val downloadTaskId: String?,
)

/** Status of an update operation. */
@Serializable
enum class UpdateInstallationStatus {
    PENDING,
    DOWNLOADING,
    DOWNLOADED,
    VERIFIED,
    INSTALLING,
    INSTALLED,
    FAILED,
    CANCELLED,
    SKIPPED
}

/** Update scheduling settings. */
@Serializable
data class UpdateSettings(
    val autoCheckEnabled: Boolean = false,
    val checkIntervalHours: Int = 24,
    val checkOnWifiOnly: Boolean = true,
    val batteryAware: Boolean = true,
    val lastCheckMillis: Long? = null,
    val nextCheckMillis: Long? = null,
    val lastSuccessfulCheckMillis: Long? = null,
)

/** Result of a batch update operation. */
@Serializable
data class BatchUpdateResult(
    val totalUpdates: Int,
    val successful: Int,
    val failed: Int,
    val skipped: Int,
    val cancelled: Int,
    val results: List<UpdateHistoryEntry>,
    val errors: List<String> = emptyList(),
)
