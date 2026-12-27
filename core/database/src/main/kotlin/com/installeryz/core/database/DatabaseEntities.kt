package com.installeryz.core.database

import com.installeryz.core.models.*

/** Installed application entity persisted in SQLite. */
data class InstalledAppEntity(
    val packageName: String,
    val versionCode: Int,
    val versionName: String?,
    val appName: String?,
    val isSystemApp: Boolean,
    val installTimeMillis: Long,
    val updateTimeMillis: Long,
    val isHidden: Boolean = false,
)

/** Installation history entity persisted in SQLite. */
data class InstallationHistoryEntity(
    val id: Int = 0,
    val packageName: String?,
    val providerId: String,
    val succeeded: Boolean,
    val cancelled: Boolean,
    val errorMessage: String?,
    val completedAtMillis: Long,
    val sourceUri: String?,
)

/** Malware scan entity persisted in SQLite. */
data class MalwareScanEntity(
    val id: Int = 0,
    val packageName: String?,
    val sha256Hash: String?,
    val scanTimestampMillis: Long,
    val isBlocked: Boolean,
    val requiresConfirmation: Boolean,
    val criticalCount: Int,
    val highCount: Int,
    val mediumCount: Int,
    val lowCount: Int,
    val infoCount: Int,
    val reportJson: String,
)

/** Malware detection entity persisted in SQLite. */
data class MalwareDetectionEntity(
    val id: Int = 0,
    val scanId: Int,
    val source: String,
    val severity: String,
    val title: String,
    val description: String?,
    val ruleId: String?,
    val detectionTimestampMillis: Long,
)

/** YARA ruleset entity persisted in SQLite. */
data class YaraRuleSetEntity(
    val id: String,
    val name: String,
    val version: String,
    val sha256Algorithm: String,
    val sha256Value: String,
    val compiledChecksum: String?,
    val isLastKnownGood: Boolean = false,
    val isActive: Boolean = false,
    val createdAtMillis: Long,
    val sourceUrl: String?,
)

/** Threat intelligence cache entity persisted in SQLite. */
data class ThreatIntelligenceCacheEntity(
    val id: Int = 0,
    val hashAlgorithm: String,
    val hashValue: String,
    val provider: String,
    val responseJson: String,
    val cachedAtMillis: Long,
    val expiresAtMillis: Long,
)

/** Application history event entity persisted in SQLite. */
data class AppHistoryEventEntity(
    val id: Int = 0,
    val packageName: String,
    val packageLabel: String?,
    val eventType: String,
    val details: String?,
    val timestampMillis: Long,
)

/** Download task entity persisted in SQLite. */
data class DownloadTaskEntity(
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
    val status: String,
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

/** Provider priority entity persisted in SQLite. */
data class ProviderPriorityEntity(
    val id: Int = 0,
    val providerId: String,
    val priority: Int,
    val enabled: Int,
)

/** Provider settings entity persisted in SQLite. */
data class ProviderSettingsEntity(
    val id: Int = 0,
    val selectionMode: String,
    val defaultProviderId: String?,
    val fallbackPolicy: String,
    val confirmationPolicy: String,
)

/** Provider operation history entity persisted in SQLite. */
data class ProviderOperationEntity(
    val id: Int = 0,
    val operationId: String,
    val providerId: String,
    val packageName: String,
    val operationType: String,
    val timestampMillis: Long,
    val result: String,
    val failureReason: String?,
    val wasFallback: Int,
    val userSelected: Int,
)

/** Security scan entity persisted in SQLite. */
data class SecurityScanEntity(
    val id: Int = 0,
    val scanId: String,
    val packageName: String?,
    val filePath: String?,
    val sha256: String?,
    val fileSize: Long,
    val riskLevel: String,
    val riskScore: Int,
    val isBlocked: Int,
    val requiresConfirmation: Int,
    val scanTimestampMillis: Long,
    val scanDurationMillis: Long,
    val providersUsed: String,
    val errorMessage: String?,
    val findingsJson: String,
)

/** Security policy entity persisted in SQLite. */
data class SecurityPolicyEntity(
    val id: Int = 0,
    val clean: String,
    val low: String,
    val medium: String,
    val high: String,
    val critical: String,
    val unknown: String,
    val scanFailed: String,
)

/** Security settings entity persisted in SQLite. */
data class SecuritySettingsEntity(
    val id: Int = 0,
    val malwareBazaarEnabled: Int,
    val yaraLocalEnabled: Int,
    val yaraifyEnabled: Int,
    val yaraifyApiKey: String?,
    val autoScanDownloads: Int,
    val autoScanUpdates: Int,
    val autoScanBackups: Int,
    val scanOnInstall: Int,
    val securityPolicyJson: String,
    val ruleUpdateIntervalHours: Int,
    val lastRuleUpdateMillis: Long?,
)
