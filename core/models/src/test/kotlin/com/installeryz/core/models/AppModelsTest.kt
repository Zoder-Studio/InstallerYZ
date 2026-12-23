package com.installeryz.core.models

import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import org.junit.Test
import org.junit.Assert.*

class AppModelsTest {

    @Test
    fun testResultSuccess() {
        val result: Result<String> = Success("value")
        assertTrue(result is Success)
        assertEquals("value", (result as Success<String>).data)
    }

    @Test
    fun testResultError() {
        val exception = RuntimeException("test error")
        val result: Result<String> = Error(exception)
        assertTrue(result is Error)
        assertEquals(exception, (result as Error).exception)
    }

    @Test
    fun testPackageFormat() {
        assertEquals(PackageFormat.APK, PackageFormat.APK)
        assertEquals(PackageFormat.AAB, PackageFormat.AAB)
        assertNotNull(PackageFormat.UNKNOWN)
    }

    @Test
    fun testThreatSeverityOrdering() {
        assertTrue(ThreatSeverity.CRITICAL.ordinal > ThreatSeverity.HIGH.ordinal)
        assertTrue(ThreatSeverity.HIGH.ordinal > ThreatSeverity.MEDIUM.ordinal)
    }

    @Test
    fun testSecurityFindingCreation() {
        val finding = SecurityFinding(
            id = EntityId("test-1"),
            source = SecurityFindingSource.YARA_LOCAL,
            severity = ThreatSeverity.CRITICAL,
            title = "Test finding",
            description = "Test description",
            ruleId = "test-rule",
            packageName = "com.test.app",
            detectionTimestampMillis = System.currentTimeMillis()
        )
        assertEquals("com.test.app", finding.packageName)
        assertEquals(ThreatSeverity.CRITICAL, finding.severity)
    }

    @Test
    fun testSecurityReportAggregation() {
        val findings = listOf(
            SecurityFinding(
                id = EntityId("f1"),
                source = SecurityFindingSource.YARA_LOCAL,
                severity = ThreatSeverity.CRITICAL,
                title = "Critical",
                description = null,
                ruleId = null,
                packageName = "com.test",
                detectionTimestampMillis = System.currentTimeMillis()
            ),
            SecurityFinding(
                id = EntityId("f2"),
                source = SecurityFindingSource.MALWAREBAZAAR,
                severity = ThreatSeverity.HIGH,
                title = "High",
                description = null,
                ruleId = null,
                packageName = "com.test",
                detectionTimestampMillis = System.currentTimeMillis()
            )
        )
        assertEquals(2, findings.size)
        assertEquals(ThreatSeverity.CRITICAL, findings[0].severity)
        assertEquals(ThreatSeverity.HIGH, findings[1].severity)
    }

    @Test
    fun testHashDigest() {
        val hash = HashDigest("sha256", "abc123")
        assertEquals("sha256", hash.algorithm)
        assertEquals("abc123", hash.value)
        assertEquals("sha256:abc123", hash.toHexString())
    }

    @Test
    fun testDownloadRecordStatus() {
        assertEquals(DownloadStatus.PENDING, DownloadStatus.PENDING)
        assertEquals(DownloadStatus.COMPLETED, DownloadStatus.COMPLETED)
        assertEquals(DownloadStatus.FAILED, DownloadStatus.FAILED)
        assertEquals(DownloadStatus.CANCELLED, DownloadStatus.CANCELLED)
    }

    @Test
    fun testProviderInfo() {
        val info = ProviderInfo(
            id = "native",
            name = "Native Provider",
            type = ProviderType.NATIVE,
            available = true,
            authorized = true,
            supportedCapabilities = setOf(ProviderCapability.SPLIT_APK_INSTALL),
            lastError = null
        )
        assertTrue(info.available)
        assertTrue(info.authorized)
        assertEquals(ProviderType.NATIVE, info.type)
    }
}
