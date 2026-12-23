package com.installeryz.core.security

import com.installeryz.core.models.*
import org.junit.Test
import org.junit.Assert.*

class SecurityContractsTest {

    @Test
    fun testSignatureVerificationResultValid() {
        val result = SignatureVerificationResult(
            valid = true,
            certificateSha256 = "abc123",
            signer = "Test Signer",
            error = null
        )
        assertTrue(result.valid)
        assertEquals("abc123", result.certificateSha256)
        assertEquals("Test Signer", result.signer)
        assertNull(result.error)
    }

    @Test
    fun testSignatureVerificationResultInvalid() {
        val result = SignatureVerificationResult(
            valid = false,
            certificateSha256 = null,
            signer = null,
            error = "Signature does not match"
        )
        assertFalse(result.valid)
        assertNull(result.certificateSha256)
        assertNotNull(result.error)
    }

    @Test
    fun testPermissionAnalysis() {
        val analysis = PermissionAnalysis(
            permissions = listOf("android.permission.INTERNET", "android.permission.CAMERA"),
            dangerousPermissions = listOf("android.permission.CAMERA"),
            signaturePermissions = emptyList(),
            specialAppOps = emptyList()
        )
        assertEquals(2, analysis.permissions.size)
        assertEquals(1, analysis.dangerousPermissions.size)
    }

    @Test
    fun testArchiveInspectionResultSafe() {
        val result = ArchiveInspectionResult(
            safe = true,
            entryCount = 10,
            totalUncompressedSize = 1000,
            zipBombRisk = false,
            traversalRisk = false,
            errors = emptyList()
        )
        assertTrue(result.safe)
        assertFalse(result.zipBombRisk)
        assertFalse(result.traversalRisk)
    }

    @Test
    fun testArchiveInspectionResultUnsafe() {
        val result = ArchiveInspectionResult(
            safe = false,
            entryCount = 1000,
            totalUncompressedSize = 100000000,
            zipBombRisk = true,
            traversalRisk = true,
            errors = listOf("Path traversal detected", "Zip bomb risk")
        )
        assertFalse(result.safe)
        assertTrue(result.zipBombRisk)
        assertTrue(result.traversalRisk)
        assertEquals(2, result.errors.size)
    }

    @Test
    fun testCompatibilityResultCompatible() {
        val result = CompatibilityResult(
            compatible = true,
            minSdkMet = true,
            abiSupported = true,
            reasons = emptyList()
        )
        assertTrue(result.compatible)
        assertTrue(result.minSdkMet)
        assertTrue(result.abiSupported)
    }

    @Test
    fun testCompatibilityResultIncompatible() {
        val result = CompatibilityResult(
            compatible = false,
            minSdkMet = false,
            abiSupported = false,
            reasons = listOf("minSdk 28 required, found 21", "abi armeabi-v7a not supported")
        )
        assertFalse(result.compatible)
        assertFalse(result.minSdkMet)
        assertFalse(result.abiSupported)
        assertEquals(2, result.reasons.size)
    }

    @Test
    fun testThreatAggregatorCriticalBlocks() {
        val aggregator = ThreatAggregatorImpl()
        val findings = listOf(
            SecurityFinding(
                id = EntityId("f1"),
                source = SecurityFindingSource.YARA_LOCAL,
                severity = ThreatSeverity.CRITICAL,
                title = "Malware detected",
                description = "Known malware",
                ruleId = "malware-rule",
                packageName = "com.test.malware",
                detectionTimestampMillis = System.currentTimeMillis()
            )
        )
        val report = aggregator.aggregate(findings)
        assertTrue(report.isBlocked)
        assertEquals(1, report.criticalFindings.size)
        assertEquals(0, report.highFindings.size)
    }

    @Test
    fun testThreatAggregatorHighRequiresConfirmation() {
        val aggregator = ThreatAggregatorImpl()
        val findings = listOf(
            SecurityFinding(
                id = EntityId("f1"),
                source = SecurityFindingSource.YARA_LOCAL,
                severity = ThreatSeverity.HIGH,
                title = "Suspicious permission",
                description = "Dangerous permission requested",
                ruleId = "perm-rule",
                packageName = "com.test.app",
                detectionTimestampMillis = System.currentTimeMillis()
            )
        )
        val report = aggregator.aggregate(findings)
        assertFalse(report.isBlocked)
        assertTrue(report.requiresConfirmation)
        assertEquals(1, report.highFindings.size)
    }

    @Test
    fun testThreatAggregatorNoFindings() {
        val aggregator = ThreatAggregatorImpl()
        val report = aggregator.aggregate(emptyList())
        assertFalse(report.isBlocked)
        assertFalse(report.requiresConfirmation)
        assertEquals(0, report.findings.size)
    }

    @Test
    fun testMalwareBazaarResponse() {
        val response = MalwareBazaarResponse(
            queryStatus = "ok",
            data = listOf(
                MalwareBazaarEntry(
                    sha256Hash = "abc123",
                    fileName = "malicious.apk",
                    malwareType = "trojan",
                    signature = "Generic.Trojan",
                    firstSeen = "2026-01-01"
                )
            ),
            errorMessage = null
        )
        assertEquals("ok", response.queryStatus)
        assertEquals(1, response.data!!.size)
        assertEquals("trojan", response.data!![0].malwareType)
    }

    @Test
    fun testMalwareBazaarNotFound() {
        val response = MalwareBazaarResponse(
            queryStatus = "not_found",
            data = emptyList(),
            errorMessage = null
        )
        assertEquals("not_found", response.queryStatus)
        assertTrue(response.data!!.isEmpty())
    }

    @Test
    fun testYaraRuleSet() {
        val ruleset = YaraRuleSet(
            id = EntityId("ruleset-1"),
            name = "Malware Signatures",
            version = "1.0.0",
            sha256 = HashDigest("sha256", "hash123"),
            compiledChecksum = "compiled456",
            isLastKnownGood = true,
            isActive = true,
            createdAtMillis = System.currentTimeMillis(),
            sourceUrl = "https://example.com/rules.yar"
        )
        assertEquals("Malware Signatures", ruleset.name)
        assertEquals("1.0.0", ruleset.version)
        assertTrue(ruleset.isActive)
        assertTrue(ruleset.isLastKnownGood)
    }

    @Test
    fun testYaraScanResult() {
        val scanResult = YaraScanResult(
            rulesetId = EntityId("ruleset-1"),
            matchedRules = listOf("malware-rule-1", "malware-rule-2"),
            scanDurationMillis = 5000,
            timedOut = false,
            cancelled = false
        )
        assertEquals(2, scanResult.matchedRules.size)
        assertFalse(scanResult.timedOut)
        assertFalse(scanResult.cancelled)
        assertEquals(5000, scanResult.scanDurationMillis)
    }

    @Test
    fun testSecurityReportCriticalFindings() {
        val findings = listOf(
            SecurityFinding(
                id = EntityId("f1"),
                source = SecurityFindingSource.YARA_LOCAL,
                severity = ThreatSeverity.CRITICAL,
                title = "Critical 1",
                description = null,
                ruleId = null,
                packageName = "com.test",
                detectionTimestampMillis = System.currentTimeMillis()
            ),
            SecurityFinding(
                id = EntityId("f2"),
                source = SecurityFindingSource.SIGNATURE,
                severity = ThreatSeverity.CRITICAL,
                title = "Critical 2",
                description = null,
                ruleId = null,
                packageName = "com.test",
                detectionTimestampMillis = System.currentTimeMillis()
            ),
            SecurityFinding(
                id = EntityId("f3"),
                source = SecurityFindingSource.PERMISSION,
                severity = ThreatSeverity.HIGH,
                title = "High",
                description = null,
                ruleId = null,
                packageName = "com.test",
                detectionTimestampMillis = System.currentTimeMillis()
            )
        )
        val aggregator = ThreatAggregatorImpl()
        val report = aggregator.aggregate(findings)
        assertTrue(report.isBlocked)
        assertEquals(2, report.criticalFindings.size)
        assertEquals(1, report.highFindings.size)
        assertEquals(3, report.findings.size)
    }
}
