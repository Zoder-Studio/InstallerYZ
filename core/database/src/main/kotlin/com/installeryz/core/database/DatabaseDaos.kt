package com.installeryz.core.database

import com.installeryz.core.models.*

/** Installed application DAO. */
interface InstalledAppDao {
    fun insert(app: InstalledAppEntity)
    fun insertAll(apps: List<InstalledAppEntity>)
    fun deleteAll()
    fun getAll(): List<InstalledAppEntity>
    fun getByPackageName(packageName: String): InstalledAppEntity?
    fun setHidden(packageName: String, hidden: Boolean)
    fun updateVersion(packageName: String, code: Int, name: String?, time: Long)
}

/** Installation history DAO. */
interface InstallationHistoryDao {
    fun insert(outcome: InstallationHistoryEntity)
    fun getAll(): List<InstallationHistoryEntity>
    fun deleteAll()
}

/** Malware scan DAO. */
interface MalwareScanDao {
    fun insert(scan: MalwareScanEntity): Long
    fun insertAll(detections: List<MalwareDetectionEntity>)
    fun getScansForPackage(packageName: String): List<MalwareScanEntity>
    fun getRecent(limit: Int): List<MalwareScanEntity>
    fun getDetectionsForScan(scanId: Int): List<MalwareDetectionEntity>
    fun saveScanWithDetections(scan: MalwareScanEntity, detections: List<MalwareDetectionEntity>)
}

/** YARA ruleset DAO. */
interface YaraRuleSetDao {
    fun insert(ruleset: YaraRuleSetEntity)
    fun getActive(): YaraRuleSetEntity?
    fun getLastKnownGood(): YaraRuleSetEntity?
    fun getAll(): List<YaraRuleSetEntity>
    fun deactivateAll()
    fun activate(id: String)
}

/** Threat intelligence DAO. */
interface ThreatIntelligenceDao {
    fun insert(cache: ThreatIntelligenceCacheEntity)
    fun getValid(algo: String, hash: String, now: Long): ThreatIntelligenceCacheEntity?
    fun deleteExpired(now: Long)
    fun deleteAll()
}

/** Application history event DAO. */
interface AppHistoryEventDao {
    fun insert(event: AppHistoryEventEntity)
    fun getAll(): List<AppHistoryEventEntity>
    fun getByPackageName(packageName: String): List<AppHistoryEventEntity>
    fun deleteAll()
}

/** Download task DAO. */
interface DownloadDao {
    fun insert(task: DownloadTaskEntity)
    fun update(task: DownloadTaskEntity)
    fun delete(downloadId: String)
    fun getById(downloadId: String): DownloadTaskEntity?
    fun getAll(): List<DownloadTaskEntity>
    fun getByStatus(status: String): List<DownloadTaskEntity>
    fun deleteAll()
}

/** DAO for provider priority operations. */
interface ProviderPriorityDao {
    fun insert(priority: ProviderPriorityEntity): Long
    fun getAll(): List<ProviderPriorityEntity>
    fun deleteAll()
    fun update(priority: ProviderPriorityEntity): Int
}

/** DAO for provider settings operations. */
interface ProviderSettingsDao {
    fun insert(settings: ProviderSettingsEntity): Long
    fun getSettings(): ProviderSettingsEntity?
    fun updateSettings(settings: ProviderSettingsEntity): Int
    fun deleteAll()
}

/** DAO for provider operation history operations. */
interface ProviderOperationDao {
    fun insert(record: ProviderOperationEntity): Long
    fun getAll(): List<ProviderOperationEntity>
    fun getByProviderId(providerId: String): List<ProviderOperationEntity>
    fun getByPackageName(packageName: String): List<ProviderOperationEntity>
    fun deleteAll()
}

/** DAO for security scan operations. */
interface SecurityScanDao {
    fun insert(scan: SecurityScanEntity): Long
    fun getAll(): List<SecurityScanEntity>
    fun getByPackageName(packageName: String): List<SecurityScanEntity>
    fun deleteAll()
}

/** DAO for security policy operations. */
interface SecurityPolicyDao {
    fun insert(policy: SecurityPolicyEntity): Long
    fun getPolicy(): SecurityPolicyEntity?
    fun updatePolicy(policy: SecurityPolicyEntity): Int
    fun deleteAll()
}

/** DAO for security settings operations. */
interface SecuritySettingsDao {
    fun insert(settings: SecuritySettingsEntity): Long
    fun getSettings(): SecuritySettingsEntity?
    fun updateSettings(settings: SecuritySettingsEntity): Int
    fun deleteAll()
}
