package com.installeryz.core.models

import kotlinx.serialization.Serializable

/** Type of backup operation. */
@Serializable
enum class BackupType {
    APK,           // APK package files only
    SPLIT_APK,     // APK with split packages
    METADATA,      // Application metadata only
    FULL           // APK + split APKs + metadata
}

/** Status of a backup operation. */
@Serializable
enum class BackupStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED,
    VERIFIED
}

/** Status of a restore operation. */
@Serializable
enum class RestoreStatus {
    PENDING,
    VERIFYING,
    RESTORING,
    COMPLETED,
    FAILED,
    CANCELLED,
    SKIPPED
}

/** Integrity verification result. */
@Serializable
enum class IntegrityStatus {
    NOT_VERIFIED,
    VERIFIED,
    CORRUPTED,
    INCOMPLETE
}

/** Encryption status. */
@Serializable
enum class EncryptionStatus {
    NONE,
    ENCRYPTED
}

/** A single application package entry in a backup. */
@Serializable
data class BackupPackage(
    val packageName: String,
    val appName: String?,
    val versionCode: Int,
    val versionName: String?,
    val isSystemApp: Boolean,
    val installTimeMillis: Long,
    val updateTimeMillis: Long,
    val baseApkPath: String?,
    val baseApkSha256: String?,
    val baseApkSize: Long,
    val splitApkPaths: List<String>,
    val splitApkSha256s: List<String>,
    val splitApkSizes: List<Long>,
    val signingCertificateSha256: String?,
    val permissions: List<String>,
    val supportedAbis: List<String>,
    val minSdk: Int?,
    val targetSdk: Int?,
)

/** Backup manifest for .iyzb format. */
@Serializable
data class BackupManifest(
    val formatVersion: Int = 1,
    val backupId: String,
    val creationTimestampMillis: Long,
    val backupType: String,
    val encryptionStatus: String = "NONE",
    val totalPackages: Int,
    val totalSizeBytes: Long,
    val packages: List<BackupPackage>,
    val deviceInfo: BackupDeviceInfo,
    val installeryzVersion: String?,
)

/** Device information stored in backup manifest. */
@Serializable
data class BackupDeviceInfo(
    val manufacturer: String?,
    val model: String?,
    val sdkInt: Int,
    val supportedAbis: List<String>,
)

/** A backup record. */
@Serializable
data class BackupEntry(
    val id: Int = 0,
    val backupId: String,
    val backupFileName: String,
    val backupType: String,
    val destinationUri: String?,
    val creationTimestampMillis: Long,
    val packageCount: Int,
    val totalSizeBytes: Long,
    val integrityStatus: String,
    val encryptionStatus: String,
    val status: String,
    val failureReason: String?,
    val appInventory: String?, // JSON list of package names
    val relatedRestoreId: String?,
)

/** A restore record. */
@Serializable
data class RestoreEntry(
    val id: Int = 0,
    val backupId: String,
    val packageName: String,
    val previousVersionCode: Int,
    val previousVersionName: String?,
    val restoredVersionCode: Int,
    val restoredVersionName: String?,
    val verificationResult: String,
    val installationResult: String,
    val timestampMillis: Long,
    val errorMessage: String?,
)

/** Backup settings. */
@Serializable
data class BackupSettings(
    val autoBackupEnabled: Boolean = false,
    val backupIntervalHours: Int = 24,
    val backupDestination: String? = null,
    val maxBackupCount: Int = 10,
    val autoCleanupEnabled: Boolean = false,
    val lastBackupMillis: Long? = null,
    val nextBackupMillis: Long? = null,
    val lastSuccessfulBackupMillis: Long? = null,
)

/** Result of a backup operation. */
@Serializable
data class BackupResult(
    val backupId: String,
    val status: BackupStatus,
    val packageCount: Int,
    val totalSizeBytes: Long,
    val integrityStatus: IntegrityStatus,
    val failureReason: String?,
    val destinationUri: String?,
)

/** Result of a restore operation. */
@Serializable
data class RestoreResult(
    val backupId: String,
    val packageName: String,
    val status: RestoreStatus,
    val previousVersionCode: Int,
    val previousVersionName: String?,
    val restoredVersionCode: Int,
    val restoredVersionName: String?,
    val verificationPassed: Boolean,
    val installationSucceeded: Boolean,
    val errorMessage: String?,
)

/** Checksum entry for backup archive. */
@Serializable
data class ChecksumEntry(
    val filePath: String,
    val sha256: String,
    val size: Long,
)

/** Backup integrity verification result. */
@Serializable
data class BackupIntegrityResult(
    val isValid: Boolean,
    val integrityStatus: IntegrityStatus,
    val verifiedChecksums: Int,
    val failedChecksums: Int,
    val missingFiles: List<String>,
    val errorMessage: String?,
)

/** Provider diagnostic information. */
@Serializable
data class ProviderDiagnostic(
    val providerId: String,
    val available: Boolean,
    val authorized: Boolean,
    val supportedCapabilities: Set<String>,
    val failureReason: String?,
)
