package com.installeryz.core.database

import com.installeryz.core.models.*

/** Update history entity persisted in SQLite. */
data class UpdateHistoryEntity(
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

/** Update settings entity persisted in SQLite. */
data class UpdateSettingsEntity(
    val id: Int = 0,
    val autoCheckEnabled: Int,
    val checkIntervalHours: Int,
    val checkOnWifiOnly: Int,
    val batteryAware: Int,
    val lastCheckMillis: Long?,
    val nextCheckMillis: Long?,
    val lastSuccessfulCheckMillis: Long?,
)
