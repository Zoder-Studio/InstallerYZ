package com.installeryz.core.security

import com.installeryz.core.models.*

/** Contract: verify an APK signature against a certificate fingerprint. */
interface SignatureVerifier {
    suspend fun verifySignature(apkPath: String): Result<SignatureVerificationResult>
}

data class SignatureVerificationResult(
    val valid: Boolean,
    val certificateSha256: String?,
    val signer: String?,
    val error: String?,
)

/** Contract: analyze permissions declared in a package. */
interface PermissionAnalyzer {
    suspend fun analyzePermissions(apkPath: String): Result<PermissionAnalysis>
}

data class PermissionAnalysis(
    val permissions: List<String>,
    val dangerousPermissions: List<String>,
    val signaturePermissions: List<String>,
    val specialAppOps: List<String>,
)

/** Contract: archive inspection (ZIP traversal / bomb protection). */
interface ArchiveInspector {
    suspend fun inspectArchive(archivePath: String): Result<ArchiveInspectionResult>
}

data class ArchiveInspectionResult(
    val safe: Boolean,
    val entryCount: Int,
    val totalUncompressedSize: Long,
    val zipBombRisk: Boolean,
    val traversalRisk: Boolean,
    val errors: List<String>,
)

/** Contract: SDK and ABI compatibility check. */
interface CompatibilityChecker {
    suspend fun checkCompatibility(analysis: PackageAnalysis): Result<CompatibilityResult>
}

data class CompatibilityResult(
    val compatible: Boolean,
    val minSdkMet: Boolean,
    val abiSupported: Boolean,
    val reasons: List<String>,
)

/** Contract: produce an aggregated SecurityReport. */
interface ThreatAggregator {
    fun aggregate(findings: List<SecurityFinding>): SecurityReport
}
