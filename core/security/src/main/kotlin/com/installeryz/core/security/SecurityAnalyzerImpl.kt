package com.installeryz.core.security

import android.content.Context
import com.installeryz.core.domain.SecurityAnalyzer
import com.installeryz.core.models.PackageAnalysis
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.core.models.SecurityReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Performs security analysis on a package using available security contracts. */
class SecurityAnalyzerImpl(private val context: Context) : SecurityAnalyzer {

    override suspend fun analyze(analysis: PackageAnalysis): Result<SecurityReport> {
        return withContext(Dispatchers.IO) {
            try {
                // Aggregate security findings from available analyzers
                val findings = mutableListOf<com.installeryz.core.models.SecurityFinding>()

                // Archive integrity check
                val archiveResult = ArchiveInspectorImpl(context).inspectArchive(
                    analysis.source.uri ?: ""
                )
                when (archiveResult) {
                    is Result.Success -> {
                        if (!archiveResult.data.safe) {
                            findings.add(
                                com.installeryz.core.models.SecurityFinding(
                                    id = com.installeryz.core.models.EntityId(
                                        java.util.UUID.randomUUID().toString()
                                    ),
                                    source = com.installeryz.core.models.SecurityFindingSource.ARCHIVE,
                                    severity = com.installeryz.core.models.ThreatSeverity.HIGH,
                                    title = "Archive integrity issue",
                                    description = archiveResult.data.errors.joinToString(", "),
                                    packageName = analysis.packageName,
                                    detectionTimestampMillis = System.currentTimeMillis(),
                                    ruleId = null,
                                )
                            )
                        }
                    }
                    is Result.Error -> {
                        findings.add(
                            com.installeryz.core.models.SecurityFinding(
                                id = com.installeryz.core.models.EntityId(
                                    java.util.UUID.randomUUID().toString()
                                ),
                                source = com.installeryz.core.models.SecurityFindingSource.ARCHIVE,
                                severity = com.installeryz.core.models.ThreatSeverity.MEDIUM,
                                title = "Archive inspection failed",
                                description = archiveResult.exception.message ?: "Unknown error",
                                packageName = analysis.packageName,
                                detectionTimestampMillis = System.currentTimeMillis(),
                                ruleId = null,
                            )
                        )
                    }
                }

                // Signature verification
                val sigResult = SignatureVerifierImpl(context).verifySignature(
                    analysis.source.uri ?: ""
                )
                when (sigResult) {
                    is Result.Success -> {
                        if (!sigResult.data.valid) {
                            findings.add(
                                com.installeryz.core.models.SecurityFinding(
                                    id = com.installeryz.core.models.EntityId(
                                        java.util.UUID.randomUUID().toString()
                                    ),
                                    source = com.installeryz.core.models.SecurityFindingSource.SIGNATURE,
                                    severity = com.installeryz.core.models.ThreatSeverity.HIGH,
                                    title = "Invalid signature",
                                    description = sigResult.data.error ?: "Signature verification failed",
                                    packageName = analysis.packageName,
                                    detectionTimestampMillis = System.currentTimeMillis(),
                                    ruleId = null,
                                )
                            )
                        }
                    }
                    is Result.Error -> {
                        findings.add(
                            com.installeryz.core.models.SecurityFinding(
                                id = com.installeryz.core.models.EntityId(
                                    java.util.UUID.randomUUID().toString()
                                ),
                                source = com.installeryz.core.models.SecurityFindingSource.SIGNATURE,
                                severity = com.installeryz.core.models.ThreatSeverity.HIGH,
                                title = "Signature verification error",
                                description = sigResult.exception.message ?: "Unknown error",
                                packageName = analysis.packageName,
                                detectionTimestampMillis = System.currentTimeMillis(),
                                ruleId = null,
                            )
                        )
                    }
                }

                // Permission analysis
                val permResult = PermissionAnalyzerImpl(context).analyzePermissions(
                    analysis.source.uri ?: ""
                )
                when (permResult) {
                    is Result.Success -> {
                        val dangerousCount = permResult.data.dangerousPermissions.size
                        if (dangerousCount > 0) {
                            findings.add(
                                com.installeryz.core.models.SecurityFinding(
                                    id = com.installeryz.core.models.EntityId(
                                        java.util.UUID.randomUUID().toString()
                                    ),
                                    source = com.installeryz.core.models.SecurityFindingSource.PERMISSION,
                                    severity = com.installeryz.core.models.ThreatSeverity.MEDIUM,
                                    title = "Dangerous permissions requested",
                                    description = "${dangerousCount} dangerous permission(s) requested: ${permResult.data.dangerousPermissions.joinToString(", ")}",
                                    packageName = analysis.packageName,
                                    detectionTimestampMillis = System.currentTimeMillis(),
                                    ruleId = null,
                                )
                            )
                        }
                    }
                    is Result.Error -> {
                        findings.add(
                            com.installeryz.core.models.SecurityFinding(
                                id = com.installeryz.core.models.EntityId(
                                    java.util.UUID.randomUUID().toString()
                                ),
                                source = com.installeryz.core.models.SecurityFindingSource.PERMISSION,
                                severity = com.installeryz.core.models.ThreatSeverity.LOW,
                                title = "Permission analysis failed",
                                description = permResult.exception.message ?: "Unknown error",
                                packageName = analysis.packageName,
                                detectionTimestampMillis = System.currentTimeMillis(),
                                ruleId = null,
                            )
                        )
                    }
                }

                val report = com.installeryz.core.models.SecurityReport(
                    packageName = analysis.packageName,
                    sha256 = analysis.sha256,
                    findings = findings,
                    criticalFindings = findings.filter { it.severity == com.installeryz.core.models.ThreatSeverity.CRITICAL },
                    highFindings = findings.filter { it.severity == com.installeryz.core.models.ThreatSeverity.HIGH },
                    isBlocked = findings.any { it.severity == com.installeryz.core.models.ThreatSeverity.CRITICAL },
                    requiresConfirmation = findings.any { it.severity == com.installeryz.core.models.ThreatSeverity.HIGH },
                    generatedAtMillis = System.currentTimeMillis(),
                )

                Result.Success(report)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }
}