package com.installeryz.core.database

/** DAO for backup history operations. */
interface BackupDao {
    fun insert(entry: BackupEntity): Long
    fun getAll(): List<BackupEntity>
    fun getById(backupId: String): BackupEntity?
    fun deleteById(backupId: String): Int
    fun deleteAll()
}

/** DAO for restore history operations. */
interface RestoreDao {
    fun insert(entry: RestoreEntity): Long
    fun getAll(): List<RestoreEntity>
    fun getByPackageName(packageName: String): List<RestoreEntity>
    fun deleteAll()
}

/** DAO for backup settings operations. */
interface BackupSettingsDao {
    fun insert(settings: BackupSettingsEntity): Long
    fun getSettings(): BackupSettingsEntity?
    fun updateSettings(settings: BackupSettingsEntity): Int
    fun deleteAll()
}
