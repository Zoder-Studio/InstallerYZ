package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Assesses risk based on security findings, signature verification, and threat intelligence. */
class RiskAssessmentEngineImpl : RiskAssessmentEngine {

    override suspend fun assessRisk(
        packageName: String?,
        findings: List<SecurityFinding>,
        signatureValid: Boolean,
        signatureCertificateSha256: String?,
        malwareIntelligence: MalwareIntelligenceResult?,
        yaraResults: YaraScanResult?,
        fileIntegrity: Boolean,
    ): RiskAssessment {
        return withContext(Dispatchers.Default) {
            val reasons = mutableListOf<String>()
            val evidence = mutableListOf<String>()
            val sources = mutableListOf<String>()
            var score = 0

            // Check for critical malware findings
            val criticalFindings = findings.filter { it.severity == ThreatSeverity.CRITICAL }
            val highFindings = findings.filter { it.severity == ThreatSeverity.HIGH }
            val mediumFindings = findings.filter { it.severity == ThreatSeverity.MEDIUM }

            if (criticalFindings.isNotEmpty()) {
                score += criticalFindings.size * 30
                reasons.add("${criticalFindings.size} critical threat(s) detected")
                evidence.add("Critical: ${criticalFindings.map { it.title }.joinToString(", ")}")
            }

            if (highFindings.isNotEmpty()) {
                score += highFindings.size * 20
                reasons.add("${highFindings.size} high severity finding(s)")
                evidence.add("High: ${highFindings.map { it.title }.joinToString(", ")}")
            }

            if (mediumFindings.isNotEmpty()) {
                score += mediumFindings.size * 10
                reasons.add("${mediumFindings.size} medium severity finding(s)")
            }

            // Check malware intelligence
            if (malwareIntelligence?.found == true) {
                score += 40
                reasons.add("Malware detected: ${malwareIntelligence.threatName ?: "Unknown threat"}")
                evidence.add("MalwareBazaar: ${malwareIntelligence.threatName ?: "Unknown threat"}")
            }

            // Check YARA results
            if (yaraResults?.matchedRules?.isNotEmpty() == true) {
                score += yaraResults.matchedRules.size * 15
                reasons.add("YARA rule match: ${yaraResults.matchedRules.joinToString(", ")}")
                evidence.add("YARA: ${yaraResults.matchedRules.joinToString(", ")}")
            }

            // Check signature verification
            if (!signatureValid) {
                score += 40
                reasons.add("Invalid or missing signature")
                evidence.add("Signature verification failed")
            }

            // Check file integrity
            if (!fileIntegrity) {
                score += 30
                reasons.add("File integrity check failed")
                evidence.add("File integrity verification failed")
            }

            // Cap score at 100
            val finalScore = score.coerceAtMost(100)

            // Determine risk level using RiskLevel enum
            val riskLevel: RiskLevel = when {
                finalScore >= 80 -> RiskLevel.CRITICAL
                finalScore >= 60 -> RiskLevel.HIGH
                finalScore >= 40 -> RiskLevel.MEDIUM
                finalScore >= 20 -> RiskLevel.LOW
                finalScore > 0 -> RiskLevel.LOW
                else -> RiskLevel.CLEAN
            }

            RiskAssessment(
                riskLevel = riskLevel,
                riskScore = finalScore,
                reasons = reasons,
                evidence = evidence,
                sources = sources,
                canOverride = riskLevel != RiskLevel.CRITICAL,
            )
        }
    }
}