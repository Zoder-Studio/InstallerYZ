package com.installeryz.core.database

/** DAO for update history operations. */
interface UpdateHistoryDao {
    fun insert(entry: UpdateHistoryEntity): Long
    fun getAll(): List<UpdateHistoryEntity>
    fun getByPackageName(packageName: String): List<UpdateHistoryEntity>
    fun deleteAll()
}

/** DAO for update settings operations. */
interface UpdateSettingsDao {
    fun insert(settings: UpdateSettingsEntity): Long
    fun getSettings(): UpdateSettingsEntity?
    fun updateSettings(settings: UpdateSettingsEntity): Int
    fun deleteAll()
}
