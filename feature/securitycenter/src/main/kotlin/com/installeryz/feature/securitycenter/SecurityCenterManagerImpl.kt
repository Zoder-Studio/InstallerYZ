package com.installeryz.feature.securitycenter

import android.content.Context
import com.installeryz.core.domain.MalwareIntelligenceProvider
import com.installeryz.core.domain.RiskAssessmentEngine
import com.installeryz.core.domain.SecurityAnalyzer
import com.installeryz.core.domain.SecurityCenterManager
import com.installeryz.core.domain.SecurityPolicyRepository
import com.installeryz.core.domain.SecuritySettingsRepository
import com.installeryz.core.domain.YaraRuleManager
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.MalwareIntelligenceResult
import com.installeryz.core.models.PackageAnalysis
import com.installeryz.core.models.RiskAssessment
import com.installeryz.core.models.RiskLevel
import com.installeryz.core.models.SecurityFinding
import com.installeryz.core.models.SecurityFindingSource
import com.installeryz.core.models.SecurityPolicy
import com.installeryz.core.models.SecurityPolicyAction
import com.installeryz.core.models.SecurityScan
import com.installeryz.core.models.SecurityScanResult
import com.installeryz.core.models.SecuritySettings
import com.installeryz.core.models.ThreatSeverity
import com.installeryz.core.models.YaraScanResult
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Security Center Manager implementation. */
class SecurityCenterManagerImpl(
    private val context: Context,
    private val securityAnalyzer: SecurityAnalyzer,
    private val riskAssessmentEngine: RiskAssessmentEngine,
    private val malwareIntelligenceProvider: MalwareIntelligenceProvider?,
    private val yaraRuleManager: YaraRuleManager?,
    private val securityPolicyRepository: SecurityPolicyRepository,
    private val securitySettingsRepository: SecuritySettingsRepository,
) : SecurityCenterManager {

    private val scans = mutableListOf<SecurityScan>()

    override suspend fun scanFile(
        filePath: String,
        packageName: String?,
    ): Result<SecurityScanResult> {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val file = java.io.File(filePath)

                if (!file.exists()) {
                    Error(IllegalStateException("File not found: $filePath"))
                } else {
                    val sha256 = computeFileSha256(file)
                    val fileSize = file.length()
                    val findings = mutableListOf<SecurityFinding>()
                    val providersUsed = mutableListOf<String>()

                    var malwareIntel: MalwareIntelligenceResult? = null
                    if (malwareIntelligenceProvider != null) {
                        val intelResult = malwareIntelligenceProvider.isAvailable()
                        if (intelResult is Success && intelResult.data) {
                            val lookupResult = malwareIntelligenceProvider.lookupHash(sha256)
                            if (lookupResult is Success) {
                                malwareIntel = lookupResult.data
                                providersUsed.add(malwareIntelligenceProvider.providerName)
                                if (lookupResult.data?.found == true) {
                                    findings.add(SecurityFinding(
                                        id = EntityId(java.util.UUID.randomUUID().toString()),
                                        source = SecurityFindingSource.MALWAREBAZAAR,
                                        severity = ThreatSeverity.HIGH,
                                        title = "Malware detected: ${lookupResult.data?.threatName ?: "Unknown"}",
                                        description = lookupResult.data?.threatType,
                                        ruleId = lookupResult.data?.signature,
                                        packageName = packageName,
                                        detectionTimestampMillis = now,
                                    ))
                                }
                            }
                        }
                    }

                    var yaraResult: YaraScanResult? = null
                    if (yaraRuleManager != null) {
                        val yaraAvailable = yaraRuleManager.isAvailable()
                        if (yaraAvailable is Success && yaraAvailable.data) {
                            val yaraScan = yaraRuleManager.scanFile(filePath)
                            if (yaraScan is Success) {
                                yaraResult = yaraScan.data
                                providersUsed.add("YARA_LOCAL")
                                if (yaraScan.data.matchedRules.isNotEmpty()) {
                                    findings.add(SecurityFinding(
                                        id = EntityId(java.util.UUID.randomUUID().toString()),
                                        source = SecurityFindingSource.YARA_LOCAL,
                                        severity = ThreatSeverity.MEDIUM,
                                        title = "YARA rule match: ${yaraScan.data.matchedRules.joinToString(",")}",
                                        description = "YARA rule matched during scan",
                                        ruleId = yaraScan.data.matchedRules.firstOrNull(),
                                        packageName = packageName,
                                        detectionTimestampMillis = now,
                                    ))
                                }
                            }
                        }
                    }

                    val riskAssessment = riskAssessmentEngine.assessRisk(
                        packageName = packageName,
                        findings = findings,
                        signatureValid = false,
                        signatureCertificateSha256 = null,
                        malwareIntelligence = malwareIntel,
                        yaraResults = yaraResult,
                        fileIntegrity = true,
                    )

                    val scan = SecurityScan(
                        scanId = java.util.UUID.randomUUID().toString(),
                        packageName = packageName,
                        filePath = filePath,
                        sha256 = sha256,
                        fileSize = fileSize,
                        riskLevel = riskAssessment.riskLevel,
                        riskScore = riskAssessment.riskScore,
                        findings = findings,
                        isBlocked = riskAssessment.riskLevel == RiskLevel.CRITICAL || riskAssessment.riskLevel == RiskLevel.HIGH,
                        requiresConfirmation = riskAssessment.riskLevel == RiskLevel.MEDIUM,
                        scanTimestampMillis = now,
                        scanDurationMillis = System.currentTimeMillis() - now,
                        providersUsed = providersUsed,
                        errorMessage = null,
                    )

                    scans.add(scan)

                    Success(
                        SecurityScanResult(
                            scan = scan,
                            packageAnalysis = null,
                            signatureValid = false,
                            signatureCertificateSha256 = null,
                            malwareIntelligence = malwareIntel,
                            yaraResults = yaraResult,
                            riskAssessment = riskAssessment,
                        )
                    )
                }
            } catch (e: Exception) {
                Error(e)
            }
        }
    }

    override suspend fun scanDownload(
        downloadId: String,
        filePath: String,
        packageName: String?,
    ): Result<SecurityScanResult> {
        return scanFile(filePath, packageName)
    }

    override suspend fun getScanHistory(): List<SecurityScan> {
        return scans.toList()
    }

    override suspend fun getScanHistoryForPackage(packageName: String): List<SecurityScan> {
        return scans.filter { it.packageName == packageName }
    }

    override suspend fun getSecuritySettings(): SecuritySettings {
        return securitySettingsRepository.getSettings()
    }

    override suspend fun saveSecuritySettings(settings: SecuritySettings) {
        securitySettingsRepository.saveSettings(settings)
    }

    override suspend fun getSecurityPolicy(): SecurityPolicy {
        return securityPolicyRepository.getPolicy()
    }

    override suspend fun saveSecurityPolicy(policy: SecurityPolicy) {
        securityPolicyRepository.savePolicy(policy)
    }

    override suspend fun isInstallationAllowed(
        packageName: String,
        scanResult: SecurityScanResult,
    ): Result<Boolean> {
        return withContext(Dispatchers.Default) {
            val policy = securityPolicyRepository.getPolicy()
            val action = when (scanResult.scan.riskLevel) {
                RiskLevel.CLEAN -> policy.clean
                RiskLevel.LOW -> policy.low
                RiskLevel.MEDIUM -> policy.medium
                RiskLevel.HIGH -> policy.high
                RiskLevel.CRITICAL -> policy.critical
                RiskLevel.UNKNOWN -> policy.unknown
                RiskLevel.SCAN_FAILED -> policy.scanFailed
            }

            val allowed = when (action) {
                SecurityPolicyAction.ALLOW -> true
                SecurityPolicyAction.WARN -> true
                SecurityPolicyAction.REQUIRE_CONFIRMATION -> true
                SecurityPolicyAction.BLOCK -> false
            }

            Success(allowed)
        }
    }

    override suspend fun recordSecurityEvent(
        packageName: String,
        eventType: String,
        riskLevel: RiskLevel,
        details: String?,
    ) {
        // Record security event - placeholder
    }

    private fun computeFileSha256(file: java.io.File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read: Int
            while (true) {
                read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return android.util.Base64.encodeToString(digest.digest(), android.util.Base64.NO_WRAP)
    }
}
