package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.coroutines.flow.Flow

/** Contract: Security Center manager - coordinates all security operations. */
interface SecurityCenterManager {

    /** Scan a file for security threats. */
    suspend fun scanFile(
        filePath: String,
        packageName: String?,
    ): Result<SecurityScanResult>

    /** Scan a download before installation. */
    suspend fun scanDownload(
        downloadId: String,
        filePath: String,
        packageName: String?,
    ): Result<SecurityScanResult>

    /** Get security scan history. */
    suspend fun getScanHistory(): List<SecurityScan>

    /** Get scan history for a specific package. */
    suspend fun getScanHistoryForPackage(packageName: String): List<SecurityScan>

    /** Get security settings. */
    suspend fun getSecuritySettings(): SecuritySettings

    /** Save security settings. */
    suspend fun saveSecuritySettings(settings: SecuritySettings)

    /** Get security policy. */
    suspend fun getSecurityPolicy(): SecurityPolicy

    /** Save security policy. */
    suspend fun saveSecurityPolicy(policy: SecurityPolicy)

    /** Check if a package is allowed to be installed based on security policy. */
    suspend fun isInstallationAllowed(
        packageName: String,
        scanResult: SecurityScanResult,
    ): Result<Boolean>

    /** Record a security event. */
    suspend fun recordSecurityEvent(
        packageName: String,
        eventType: String,
        riskLevel: RiskLevel,
        details: String?,
    )
}

/** Contract: Risk assessment engine - determines risk level from findings. */
interface RiskAssessmentEngine {

    /** Assess risk based on scan findings, signature verification, and intelligence. */
    suspend fun assessRisk(
        packageName: String?,
        findings: List<SecurityFinding>,
        signatureValid: Boolean,
        signatureCertificateSha256: String?,
        malwareIntelligence: MalwareIntelligenceResult?,
        yaraResults: YaraScanResult?,
        fileIntegrity: Boolean,
    ): RiskAssessment
}

/** Contract: Malware intelligence provider. */
interface MalwareIntelligenceProvider {

    val providerName: String
    val isEnabled: Boolean

    /** Look up a file hash in the intelligence database. */
    suspend fun lookupHash(sha256: String): Result<MalwareIntelligenceResult>

    /** Check if the provider is available. */
    suspend fun isAvailable(): Result<Boolean>
}

/** Contract: YARA rule management. */
interface YaraRuleManager {

    /** Load YARA rules from a source. */
    suspend fun loadRules(sourceUrl: String?): Result<YaraRuleUpdate>

    /** Scan a file with YARA rules. */
    suspend fun scanFile(filePath: String): Result<YaraScanResult>

    /** Get active ruleset. */
    suspend fun getActiveRuleset(): YaraRuleSet?

    /** Check if YARA is available. */
    suspend fun isAvailable(): Result<Boolean>
}

/** Contract: Security policy persistence. */
interface SecurityPolicyRepository {
    suspend fun savePolicy(policy: SecurityPolicy)
    suspend fun getPolicy(): SecurityPolicy
}

/** Contract: Security settings persistence. */
interface SecuritySettingsRepository {
    suspend fun saveSettings(settings: SecuritySettings)
    suspend fun getSettings(): SecuritySettings
}
