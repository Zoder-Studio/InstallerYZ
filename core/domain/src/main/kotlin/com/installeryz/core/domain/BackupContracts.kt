package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.coroutines.flow.Flow

/** Contract: backup engine - creates .iyzb archives from installed applications. */
interface BackupEngine {
    /**
     * Create a backup of selected applications.
     * Returns the backup ID and result.
     */
    suspend fun createBackup(
        packageNames: List<String>,
        backupType: BackupType,
        destinationUri: String?,
    ): Result<BackupResult>

    /**
     * Verify the integrity of a backup archive.
     */
    suspend fun verifyBackup(backupId: String): Result<BackupIntegrityResult>

    /**
     * List all available backups.
     */
    suspend fun listBackups(): Result<List<BackupEntry>>

    /**
     * Delete a backup by ID.
     */
    suspend fun deleteBackup(backupId: String): Result<Boolean>

    /**
     * Get backup details by ID.
     */
    suspend fun getBackup(backupId: String): Result<BackupEntry?>
}

/** Contract: restore engine - restores applications from .iyzb archives. */
interface RestoreEngine {
    /**
     * Inspect a backup archive before restoration.
     * Returns package information and compatibility status.
     */
    suspend fun inspectBackup(backupFilePath: String): Result<BackupManifest>

    /**
     * Restore selected packages from a backup.
     */
    suspend fun restorePackages(
        backupId: String,
        packageNames: List<String>,
    ): Result<List<RestoreResult>>

    /**
     * Restore all packages from a backup.
     */
    suspend fun restoreAllPackages(backupId: String): Result<List<RestoreResult>>

    /**
     * Get restore history.
     */
    suspend fun getRestoreHistory(): List<RestoreEntry>
}

/** Contract: backup scheduling - WorkManager-based scheduled backups. */
interface BackupScheduler {
    suspend fun scheduleBackup(
        packageNames: List<String>,
        intervalHours: Int,
    ): Unit

    suspend fun cancelScheduledBackup(): Unit

    suspend fun getBackupSettings(): BackupSettings

    suspend fun saveBackupSettings(settings: BackupSettings)
}

/** Repository contract: backup history persistence. */
interface BackupHistoryRepository {
    suspend fun saveEntry(entry: BackupEntry)
    suspend fun getAllEntries(): List<BackupEntry>
    suspend fun getEntry(backupId: String): BackupEntry?
    suspend fun deleteEntry(backupId: String)
    suspend fun deleteAllEntries()
}

/** Repository contract: restore history persistence. */
interface RestoreHistoryRepository {
    suspend fun saveEntry(entry: RestoreEntry)
    suspend fun getAllEntries(): List<RestoreEntry>
    suspend fun getEntriesForPackage(packageName: String): List<RestoreEntry>
    suspend fun deleteAllEntries()
}

/** Repository contract: backup settings persistence. */
interface BackupSettingsRepository {
    suspend fun saveSettings(settings: BackupSettings)
    suspend fun getSettings(): BackupSettings
}

/** Extended backup manager contract (builds on existing BackupManager in DomainContracts). */
interface BackupManagerExtended {
    suspend fun createBackup(
        packageNames: List<String>,
        backupType: BackupType,
        destination: String?,
    ): Result<BackupResult>

    suspend fun restoreFromBackup(
        backupId: String,
        packageNames: List<String>,
    ): Result<List<RestoreResult>>

    suspend fun verifyBackupIntegrity(backupId: String): Result<BackupIntegrityResult>

    suspend fun getBackupHistory(): List<BackupEntry>

    suspend fun getRestoreHistory(): List<RestoreEntry>

    suspend fun deleteBackup(backupId: String): Result<Boolean>
}
