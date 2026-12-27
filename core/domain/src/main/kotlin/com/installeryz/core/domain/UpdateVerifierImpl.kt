package com.installeryz.core.domain

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Verifies update candidates for compatibility and authenticity. */
class UpdateVerifierImpl(
    private val context: Context,
    private val packageResolver: PackageResolver,
    private val securityAnalyzer: SecurityAnalyzer,
) : UpdateVerifier {

    override suspend fun verifyUpdate(candidate: UpdateCandidate, apkPath: String): Result<UpdateVerificationResult> =
        withContext(Dispatchers.IO) {
            val reasons = mutableListOf<String>()

            // 1. Verify package name matches
            val installedPackageName = context.packageManager
                .getInstalledApplications(0)
                .firstOrNull { it.packageName == candidate.packageName }
                ?.packageName

            if (installedPackageName != candidate.packageName) {
                reasons.add("Package name mismatch: installed=$installedPackageName, candidate=${candidate.packageName}")
                return@withContext Result.Success(
                    UpdateVerificationResult(
                        packageName = candidate.packageName,
                        verified = false,
                        status = UpdateVerificationStatus.INCOMPATIBLE,
                        reasons = reasons,
                    )
                )
            }

            // 2. Verify candidate version is newer (no downgrade)
            if (candidate.comparison == UpdateComparison.DOWNGRADE) {
                reasons.add("Downgrade not allowed: candidate version ${candidate.latestVersionCode} < installed ${candidate.installedVersionCode}")
                return@withContext Result.Success(
                    UpdateVerificationResult(
                        packageName = candidate.packageName,
                        verified = false,
                        status = UpdateVerificationStatus.INCOMPATIBLE,
                        reasons = reasons,
                    )
                )
            }

            if (candidate.comparison != UpdateComparison.NEWER_AVAILABLE) {
                reasons.add("No newer version available: installed=${candidate.installedVersionCode}, candidate=${candidate.latestVersionCode}")
                return@withContext Result.Success(
                    UpdateVerificationResult(
                        packageName = candidate.packageName,
                        verified = false,
                        status = UpdateVerificationStatus.UNVERIFIED,
                        reasons = reasons,
                    )
                )
            }

            // 3. Verify signing certificate
            val certMatch = verifySigningCertificate(candidate, reasons)

            // 4. Check Android SDK compatibility
            val sdkCompat = checkSdkCompatibility(candidate, reasons)

            // 5. Check ABI compatibility
            val abiCompat = checkAbiCompatibility(candidate, reasons)

            // 6. Verify download integrity (SHA-256 if available)
            val integrityOk = verifyDownloadIntegrity(apkPath, candidate, reasons)

            val allOk = certMatch && sdkCompat && abiCompat && integrityOk

            return@withContext Result.Success(
                UpdateVerificationResult(
                    packageName = candidate.packageName,
                    verified = allOk,
                    status = if (allOk) UpdateVerificationStatus.VERIFIED else UpdateVerificationStatus.UNVERIFIED,
                    reasons = reasons,
                )
            )
        }

    private fun verifySigningCertificate(candidate: UpdateCandidate, reasons: MutableList<String>): Boolean {
        val candidateCert = candidate.signingCertificateSha256
        if (candidateCert == null) {
            reasons.add("No signing certificate information available for update candidate")
            return false
        }

        // Get the installed app's signing certificate
        try {
            val pm = context.packageManager
            val packageInfo = pm.getPackageInfo(
                candidate.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            )

            val installedCerts = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners?.toList() ?: emptyList()
            } else {
                packageInfo.signatures?.toList() ?: emptyList()
            }

            if (installedCerts.isEmpty()) {
                reasons.add("Installed app has no signing certificate")
                return false
            }

            // Check if any installed cert matches the candidate cert
            val match = installedCerts.any { cert ->
                val certHash = computeCertSha256(cert)
                certHash == candidateCert
            }

            if (!match) {
                reasons.add("Signing certificate mismatch: update is signed by a different key")
                return false
            }

            return true
        } catch (e: PackageManager.NameNotFoundException) {
            reasons.add("Installed package not found: ${candidate.packageName}")
            return false
        }
    }

    private fun checkSdkCompatibility(candidate: UpdateCandidate, reasons: MutableList<String>): Boolean {
        val minSdk = candidate.minSdk
        if (minSdk == null) return true

        val currentSdk = android.os.Build.VERSION.SDK_INT
        if (currentSdk < minSdk) {
            reasons.add("Incompatible SDK: requires minSdk $minSdk, device is $currentSdk")
            return false
        }
        return true
    }

    private fun checkAbiCompatibility(candidate: UpdateCandidate, reasons: MutableList<String>): Boolean {
        val supportedAbis = candidate.supportedAbis
        if (supportedAbis.isEmpty()) return true

        val currentAbis = android.os.Build.SUPPORTED_ABIS.toList()
        val match = supportedAbis.any { currentAbis.contains(it) }

        if (!match) {
            reasons.add("Incompatible ABI: package requires $supportedAbis, device supports $currentAbis")
            return false
        }
        return true
    }

    private fun verifyDownloadIntegrity(apkPath: String, candidate: UpdateCandidate, reasons: MutableList<String>): Boolean {
        val expectedSha256 = candidate.sha256
        if (expectedSha256 == null) {
            reasons.add("No SHA-256 checksum available for integrity verification")
            return false
        }

        try {
            val file = java.io.File(apkPath)
            if (!file.exists()) {
                reasons.add("Downloaded file not found: $apkPath")
                return false
            }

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
            val actualHash = android.util.Base64.encodeToString(digest.digest(), android.util.Base64.NO_WRAP)

            if (actualHash != expectedSha256) {
                reasons.add("SHA-256 checksum mismatch: expected $expectedSha256, got $actualHash")
                return false
            }

            return true
        } catch (e: Exception) {
            reasons.add("Integrity verification failed: ${e.message}")
            return false
        }
    }

    private fun computeCertSha256(cert: android.content.pm.Signature): String {
        val der = cert.toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(der)
        return android.util.Base64.encodeToString(digest, android.util.Base64.NO_WRAP)
    }
}
