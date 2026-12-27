package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.coroutines.flow.Flow

/** Contract: an update source that provides metadata about available updates. */
interface UpdateSource {
    val id: String
    val name: String
    val type: UpdateSourceType
    val enabled: Boolean

    /**
     * Check for available updates across all packages tracked by this source.
     * Returns metadata for packages that have updates available.
     */
    suspend fun checkForUpdates(): Result<List<UpdateMetadata>>

    /**
     * Get metadata for a specific package from this source.
     */
    suspend fun getUpdateMetadata(packageName: String): Result<UpdateMetadata?>

    /**
     * Refresh metadata from the source (e.g., re-download from URL).
     */
    suspend fun refresh(): Result<Unit>
}

/** Metadata describing an available update from a source. */
data class UpdateMetadata(
    val packageName: String,
    val appName: String?,
    val latestVersionCode: Int,
    val latestVersionName: String?,
    val downloadUrl: String?,
    val fileSize: Long?,
    val sha256: String?,
    val format: String?,
    val releaseNotes: String?,
    val minSdk: Int?,
    val supportedAbis: List<String>,
    val signingCertificateSha256: String?,
    val releaseTimestampMillis: Long?,
    val sourceId: String,
    val sourceName: String,
    val priority: UpdatePriority = UpdatePriority.UNKNOWN,
)

/** Contract: detect available updates by comparing installed apps vs update sources. */
interface UpdateDetector {
    /**
     * Check all enabled sources for available updates and compare against installed apps.
     */
    suspend fun detectUpdates(): Result<UpdateDetectionResult>

    /**
     * Check for updates for a specific package.
     */
    suspend fun checkPackageUpdates(packageName: String): Result<List<UpdateCandidate>>
}

/** Contract: verify an update candidate before installation. */
interface UpdateVerifier {
    /**
     * Verify that an update candidate is safe and compatible to install.
     * Checks: package name match, version newer, signing cert, SDK/ABI compatibility,
     * download integrity, SHA-256.
     */
    suspend fun verifyUpdate(candidate: UpdateCandidate, apkPath: String): Result<UpdateVerificationResult>
}

/** Contract: manage the full update lifecycle. */
interface UpdateManager {
    /**
     * Check for available updates across all sources.
     */
    suspend fun checkForUpdates(): Result<UpdateDetectionResult>

    /**
     * Get all pending update candidates.
     */
    suspend fun getPendingUpdates(): Result<List<UpdateCandidate>>

    /**
     * Get updates filtered by status.
     */
    suspend fun getUpdatesByStatus(status: UpdateVerificationStatus): Result<List<UpdateCandidate>>

    /**
     * Start downloading and installing updates for selected packages.
     */
    suspend fun updateSelected(packageNames: List<String>): Result<BatchUpdateResult>

    /**
     * Update all compatible, verified packages.
     */
    suspend fun updateAllCompatible(): Result<BatchUpdateResult>

    /**
     * Cancel an in-progress update for a package.
     */
    suspend fun cancelUpdate(packageName: String): Result<Boolean>

    /**
     * Retry a failed update.
     */
    suspend fun retryUpdate(packageName: String): Result<BatchUpdateResult>

    /**
     * Get update history.
     */
    suspend fun getUpdateHistory(): List<UpdateHistoryEntry>

    /**
     * Get update history for a specific package.
     */
    suspend fun getUpdateHistoryForPackage(packageName: String): List<UpdateHistoryEntry>

    /**
     * Get update settings.
     */
    suspend fun getUpdateSettings(): UpdateSettings

    /**
     * Save update settings.
     */
    suspend fun saveUpdateSettings(settings: UpdateSettings)
}

/** Contract: persist and retrieve update history. */
interface UpdateHistoryRepository {
    suspend fun saveEntry(entry: UpdateHistoryEntry)
    suspend fun getAllEntries(): List<UpdateHistoryEntry>
    suspend fun getEntriesForPackage(packageName: String): List<UpdateHistoryEntry>
    suspend fun deleteAllEntries()
}

/** Contract: persist and retrieve update settings. */
interface UpdateSettingsRepository {
    suspend fun saveSettings(settings: UpdateSettings)
    suspend fun getSettings(): UpdateSettings
}

/** Smart update recommendation with explanation. */
data class SmartUpdateRecommendation(
    val packageName: String,
    val shouldUpdate: Boolean,
    val priority: UpdatePriority,
    val reasons: List<String>,
    val candidate: UpdateCandidate?,
)

/** Contract: provide smart update recommendations. */
interface SmartUpdateRecommender {
    suspend fun recommend(packageName: String): Result<SmartUpdateRecommendation>
    suspend fun recommendAll(): Result<List<SmartUpdateRecommendation>>
}
