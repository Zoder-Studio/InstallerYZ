package com.installeryz.core.domain

import com.installeryz.core.models.*
import org.junit.Test
import org.junit.Assert.*

class UpdateManagerTest {

    @Test
    fun testUpdateCandidateCreation() {
        val candidate = UpdateCandidate(
            packageName = "com.example.app",
            appName = "Example App",
            installedVersionCode = 10,
            installedVersionName = "1.0",
            latestVersionCode = 20,
            latestVersionName = "2.0",
            comparison = UpdateComparison.NEWER_AVAILABLE,
            priority = UpdatePriority.CRITICAL,
            downloadUrl = "https://example.com/app.apk",
            fileSize = 1024000,
            sha256 = "abc123",
            format = "apk",
            releaseNotes = "Security fix",
            minSdk = 28,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
            signingCertificateSha256 = "cert123",
            releaseTimestampMillis = System.currentTimeMillis(),
            sourceId = "test-source",
            sourceName = "Test Source",
        )

        assertEquals("com.example.app", candidate.packageName)
        assertEquals(UpdateComparison.NEWER_AVAILABLE, candidate.comparison)
        assertEquals(UpdatePriority.CRITICAL, candidate.priority)
        assertEquals(UpdateVerificationStatus.PENDING, candidate.verificationStatus)
    }

    @Test
    fun testUpdateCandidateDefaults() {
        val candidate = UpdateCandidate(
            packageName = "com.example.app",
            appName = null,
            installedVersionCode = 1,
            installedVersionName = "1.0",
            latestVersionCode = 2,
            latestVersionName = "2.0",
            comparison = UpdateComparison.NEWER_AVAILABLE,
            priority = UpdatePriority.UNKNOWN,
            downloadUrl = null,
            fileSize = null,
            sha256 = null,
            format = null,
            releaseNotes = null,
            minSdk = null,
            supportedAbis = emptyList(),
            signingCertificateSha256 = null,
            releaseTimestampMillis = null,
            sourceId = "test",
            sourceName = "Test",
        )

        assertEquals(UpdateVerificationStatus.PENDING, candidate.verificationStatus)
        assertEquals(emptyList<String>(), candidate.verificationReasons)
        assertNull(candidate.downloadId)
    }

    @Test
    fun testUpdateVerificationResult() {
        val result = UpdateVerificationResult(
            packageName = "com.example.app",
            verified = true,
            status = UpdateVerificationStatus.VERIFIED,
            reasons = emptyList(),
        )

        assertTrue(result.verified)
        assertEquals(UpdateVerificationStatus.VERIFIED, result.status)
    }

    @Test
    fun testUpdateVerificationResultFailed() {
        val result = UpdateVerificationResult(
            packageName = "com.example.app",
            verified = false,
            status = UpdateVerificationStatus.INCOMPATIBLE,
            reasons = listOf("Signature mismatch", "ABI not supported"),
        )

        assertFalse(result.verified)
        assertEquals(UpdateVerificationStatus.INCOMPATIBLE, result.status)
        assertEquals(2, result.reasons.size)
    }

    @Test
    fun testUpdateHistoryEntry() {
        val entry = UpdateHistoryEntry(
            packageName = "com.example.app",
            appName = "Example App",
            previousVersionCode = 10,
            previousVersionName = "1.0",
            newVersionCode = 20,
            newVersionName = "2.0",
            sourceId = "test-source",
            sourceName = "Test Source",
            downloadStatus = "COMPLETED",
            verificationStatus = "VERIFIED",
            installationStatus = "INSTALLED",
            timestampMillis = System.currentTimeMillis(),
            errorMessage = null,
            sha256 = "abc123",
            downloadTaskId = "task-123",
        )

        assertEquals("com.example.app", entry.packageName)
        assertEquals(10, entry.previousVersionCode)
        assertEquals(20, entry.newVersionCode)
        assertEquals("INSTALLED", entry.installationStatus)
    }

    @Test
    fun testUpdateSettingsDefaults() {
        val settings = UpdateSettings()
        assertFalse(settings.autoCheckEnabled)
        assertEquals(24, settings.checkIntervalHours)
        assertTrue(settings.checkOnWifiOnly)
        assertTrue(settings.batteryAware)
        assertNull(settings.lastCheckMillis)
    }

    @Test
    fun testBatchUpdateResult() {
        val entry = UpdateHistoryEntry(
            packageName = "com.example.app",
            appName = null,
            previousVersionCode = 1,
            previousVersionName = "1.0",
            newVersionCode = 2,
            newVersionName = "2.0",
            sourceId = "test",
            sourceName = "Test",
            downloadStatus = "COMPLETED",
            verificationStatus = "VERIFIED",
            installationStatus = "INSTALLED",
            timestampMillis = System.currentTimeMillis(),
            errorMessage = null,
            sha256 = null,
            downloadTaskId = null,
        )

        val result = BatchUpdateResult(
            totalUpdates = 5,
            successful = 3,
            failed = 1,
            skipped = 1,
            cancelled = 0,
            results = listOf(entry),
            errors = listOf("Network error"),
        )

        assertEquals(5, result.totalUpdates)
        assertEquals(3, result.successful)
        assertEquals(1, result.failed)
        assertEquals(1, result.skipped)
        assertEquals(1, result.errors.size)
    }

    @Test
    fun testSmartUpdateRecommendation() {
        val candidate = UpdateCandidate(
            packageName = "com.example.app",
            appName = "Example App",
            installedVersionCode = 10,
            installedVersionName = "1.0",
            latestVersionCode = 20,
            latestVersionName = "2.0",
            comparison = UpdateComparison.NEWER_AVAILABLE,
            priority = UpdatePriority.CRITICAL,
            downloadUrl = "https://example.com/app.apk",
            fileSize = 1024000,
            sha256 = "abc123",
            format = "apk",
            releaseNotes = "Critical security fix",
            minSdk = 28,
            supportedAbis = listOf("arm64-v8a"),
            signingCertificateSha256 = "cert123",
            releaseTimestampMillis = System.currentTimeMillis(),
            sourceId = "test",
            sourceName = "Test",
            verificationStatus = UpdateVerificationStatus.VERIFIED,
        )

        val recommendation = SmartUpdateRecommendation(
            packageName = "com.example.app",
            shouldUpdate = true,
            priority = UpdatePriority.CRITICAL,
            reasons = listOf("Critical security fix", "Verified and compatible"),
            candidate = candidate,
        )

        assertTrue(recommendation.shouldUpdate)
        assertEquals(UpdatePriority.CRITICAL, recommendation.priority)
        assertEquals(2, recommendation.reasons.size)
        assertNotNull(recommendation.candidate)
    }

    @Test
    fun testUpdatePriorityEnum() {
        assertEquals(UpdatePriority.CRITICAL, UpdatePriority.valueOf("CRITICAL"))
        assertEquals(UpdatePriority.RECOMMENDED, UpdatePriority.valueOf("RECOMMENDED"))
        assertEquals(UpdatePriority.OPTIONAL, UpdatePriority.valueOf("OPTIONAL"))
        assertEquals(UpdatePriority.UNKNOWN, UpdatePriority.valueOf("UNKNOWN"))
    }

    @Test
    fun testUpdateComparisonEnum() {
        assertEquals(UpdateComparison.NEWER_AVAILABLE, UpdateComparison.valueOf("NEWER_AVAILABLE"))
        assertEquals(UpdateComparison.UP_TO_DATE, UpdateComparison.valueOf("UP_TO_DATE"))
        assertEquals(UpdateComparison.DOWNGRADE, UpdateComparison.valueOf("DOWNGRADE"))
        assertEquals(UpdateComparison.INCOMPARABLE, UpdateComparison.valueOf("INCOMPARABLE"))
        assertEquals(UpdateComparison.UNKNOWN, UpdateComparison.valueOf("UNKNOWN"))
    }

    @Test
    fun testUpdateVerificationStatusEnum() {
        assertEquals(UpdateVerificationStatus.PENDING, UpdateVerificationStatus.valueOf("PENDING"))
        assertEquals(UpdateVerificationStatus.VERIFIED, UpdateVerificationStatus.valueOf("VERIFIED"))
        assertEquals(UpdateVerificationStatus.INCOMPATIBLE, UpdateVerificationStatus.valueOf("INCOMPATIBLE"))
        assertEquals(UpdateVerificationStatus.UNVERIFIED, UpdateVerificationStatus.valueOf("UNVERIFIED"))
        assertEquals(UpdateVerificationStatus.BLOCKED, UpdateVerificationStatus.valueOf("BLOCKED"))
    }

    @Test
    fun testUpdateOperationStatusEnum() {
        assertEquals(UpdateOperationStatus.PENDING, UpdateOperationStatus.valueOf("PENDING"))
        assertEquals(UpdateOperationStatus.DOWNLOADING, UpdateOperationStatus.valueOf("DOWNLOADING"))
        assertEquals(UpdateOperationStatus.INSTALLED, UpdateOperationStatus.valueOf("INSTALLED"))
        assertEquals(UpdateOperationStatus.FAILED, UpdateOperationStatus.valueOf("FAILED"))
        assertEquals(UpdateOperationStatus.CANCELLED, UpdateOperationStatus.valueOf("CANCELLED"))
    }

    @Test
    fun testUpdateInstallationStatusEnum() {
        assertEquals(UpdateInstallationStatus.PENDING, UpdateInstallationStatus.valueOf("PENDING"))
        assertEquals(UpdateInstallationStatus.DOWNLOADING, UpdateInstallationStatus.valueOf("DOWNLOADING"))
        assertEquals(UpdateInstallationStatus.INSTALLED, UpdateInstallationStatus.valueOf("INSTALLED"))
        assertEquals(UpdateInstallationStatus.FAILED, UpdateInstallationStatus.valueOf("FAILED"))
        assertEquals(UpdateInstallationStatus.SKIPPED, UpdateInstallationStatus.valueOf("SKIPPED"))
    }

    @Test
    fun testUpdateSourceTypeEnum() {
        assertEquals(UpdateSourceType.DIRECT_URL, UpdateSourceType.valueOf("DIRECT_URL"))
        assertEquals(UpdateSourceType.LOCAL_FILE, UpdateSourceType.valueOf("LOCAL_FILE"))
        assertEquals(UpdateSourceType.REPOSITORY, UpdateSourceType.valueOf("REPOSITORY"))
        assertEquals(UpdateSourceType.FUTURE_RESERVED, UpdateSourceType.valueOf("FUTURE_RESERVED"))
    }

    @Test
    fun testUpdateSource() {
        val source = UpdateSource(
            id = "test-source",
            name = "Test Source",
            type = UpdateSourceType.DIRECT_URL,
            enabled = true,
            metadataUrl = "https://example.com/updates.json",
            localMetadataPath = null,
            lastError = null,
        )

        assertEquals("test-source", source.id)
        assertEquals("Test Source", source.name)
        assertEquals(UpdateSourceType.DIRECT_URL, source.type)
        assertTrue(source.enabled)
        assertEquals("https://example.com/updates.json", source.metadataUrl)
    }

    @Test
    fun testUpdateMetadata() {
        val metadata = UpdateMetadata(
            packageName = "com.example.app",
            appName = "Example App",
            latestVersionCode = 20,
            latestVersionName = "2.0",
            downloadUrl = "https://example.com/app.apk",
            fileSize = 1024000,
            sha256 = "abc123",
            format = "apk",
            releaseNotes = "Security fix",
            minSdk = 28,
            supportedAbis = listOf("arm64-v8a"),
            signingCertificateSha256 = "cert123",
            releaseTimestampMillis = System.currentTimeMillis(),
            sourceId = "test",
            sourceName = "Test",
            priority = UpdatePriority.CRITICAL,
        )

        assertEquals("com.example.app", metadata.packageName)
        assertEquals(20, metadata.latestVersionCode)
        assertEquals(UpdatePriority.CRITICAL, metadata.priority)
    }

    @Test
    fun testUpdateDetectionResult() {
        val candidate = UpdateCandidate(
            packageName = "com.example.app",
            appName = null,
            installedVersionCode = 1,
            installedVersionName = "1.0",
            latestVersionCode = 2,
            latestVersionName = "2.0",
            comparison = UpdateComparison.NEWER_AVAILABLE,
            priority = UpdatePriority.UNKNOWN,
            downloadUrl = null,
            fileSize = null,
            sha256 = null,
            format = null,
            releaseNotes = null,
            minSdk = null,
            supportedAbis = emptyList(),
            signingCertificateSha256 = null,
            releaseTimestampMillis = null,
            sourceId = "test",
            sourceName = "Test",
        )

        val result = UpdateDetectionResult(
            candidates = listOf(candidate),
            checkedAtMillis = System.currentTimeMillis(),
            sourcesChecked = listOf("test-source"),
            errors = emptyList(),
        )

        assertEquals(1, result.candidates.size)
        assertEquals(1, result.sourcesChecked.size)
        assertEquals(0, result.errors.size)
    }
}
