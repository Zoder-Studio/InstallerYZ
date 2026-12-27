package com.installeryz.core.models

import kotlinx.serialization.Serializable

/** Risk classification levels for security assessment. */
@Serializable
enum class RiskLevel {
    CLEAN,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
    UNKNOWN,
    SCAN_FAILED,
}

/** Security policy action for a given risk level. */
@Serializable
enum class SecurityPolicyAction {
    ALLOW,
    WARN,
    REQUIRE_CONFIRMATION,
    BLOCK,
}

/** A single security scan result for a file/package. */
@Serializable
data class SecurityScan(
    val scanId: String,
    val packageName: String?,
    val filePath: String?,
    val sha256: String?,
    val fileSize: Long,
    val riskLevel: RiskLevel,
    val riskScore: Int, // 0-100
    val findings: List<SecurityFinding>,
    val isBlocked: Boolean,
    val requiresConfirmation: Boolean,
    val scanTimestampMillis: Long,
    val scanDurationMillis: Long,
    val providersUsed: List<String>,
    val errorMessage: String?,
)

/** Detailed scan result with evidence for UI display. */
@Serializable
data class SecurityScanResult(
    val scan: SecurityScan,
    val packageAnalysis: PackageAnalysis?,
    val signatureValid: Boolean,
    val signatureCertificateSha256: String?,
    val malwareIntelligence: MalwareIntelligenceResult?,
    val yaraResults: YaraScanResult?,
    val riskAssessment: RiskAssessment,
)

/** Result from malware intelligence provider (MalwareBazaar, YARAify). */
@Serializable
data class MalwareIntelligenceResult(
    val provider: String,
    val found: Boolean,
    val threatName: String?,
    val threatType: String?,
    val firstSeen: String?,
    val signature: String?,
    val confidence: Double?,
    val error: String?,
)

/** Risk assessment with reasoning and evidence. */
@Serializable
data class RiskAssessment(
    val riskLevel: RiskLevel,
    val riskScore: Int,
    val reasons: List<String>,
    val evidence: List<String>,
    val sources: List<String>,
    val canOverride: Boolean,
)

/** Security policy configuration for risk level actions. */
@Serializable
data class SecurityPolicy(
    val clean: SecurityPolicyAction = SecurityPolicyAction.ALLOW,
    val low: SecurityPolicyAction = SecurityPolicyAction.WARN,
    val medium: SecurityPolicyAction = SecurityPolicyAction.REQUIRE_CONFIRMATION,
    val high: SecurityPolicyAction = SecurityPolicyAction.BLOCK,
    val critical: SecurityPolicyAction = SecurityPolicyAction.BLOCK,
    val unknown: SecurityPolicyAction = SecurityPolicyAction.REQUIRE_CONFIRMATION,
    val scanFailed: SecurityPolicyAction = SecurityPolicyAction.BLOCK,
)

/** Security settings persisted by the user. */
@Serializable
data class SecuritySettings(
    val malwareBazaarEnabled: Boolean = true,
    val yaraLocalEnabled: Boolean = true,
    val yaraifyEnabled: Boolean = false,
    val yaraifyApiKey: String? = null,
    val autoScanDownloads: Boolean = true,
    val autoScanUpdates: Boolean = true,
    val autoScanBackups: Boolean = true,
    val scanOnInstall: Boolean = true,
    val securityPolicy: SecurityPolicy = SecurityPolicy(),
    val ruleUpdateIntervalHours: Int = 24,
    val lastRuleUpdateMillis: Long? = null,
)

/** Threat intelligence cache entry. */
@Serializable
data class ThreatIntelligenceEntry(
    val hashAlgorithm: String,
    val hashValue: String,
    val provider: String,
    val responseJson: String,
    val cachedAtMillis: Long,
    val expiresAtMillis: Long,
)

/** YARA rule update metadata. */
@Serializable
data class YaraRuleUpdate(
    val rulesetId: String,
    val name: String,
    val version: String,
    val sourceUrl: String?,
    val compiledChecksum: String?,
    val isLastKnownGood: Boolean = false,
    val isActive: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
