package com.installeryz.core.database

import com.installeryz.core.models.*

/** Backup entry entity persisted in SQLite. */
data class BackupEntity(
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
    val appInventory: String?,
    val relatedRestoreId: String?,
)

/** Restore entry entity persisted in SQLite. */
data class RestoreEntity(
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

/** Backup settings entity persisted in SQLite. */
data class BackupSettingsEntity(
    val id: Int = 0,
    val autoBackupEnabled: Int,
    val backupIntervalHours: Int,
    val backupDestination: String?,
    val maxBackupCount: Int,
    val autoCleanupEnabled: Int,
    val lastBackupMillis: Long?,
    val nextBackupMillis: Long?,
    val lastSuccessfulBackupMillis: Long?,
)
