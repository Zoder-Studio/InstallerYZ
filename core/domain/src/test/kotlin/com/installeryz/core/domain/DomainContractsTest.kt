package com.installeryz.core.domain

import com.installeryz.core.models.*
import org.junit.Test
import org.junit.Assert.*

class DomainContractsTest {

    @Test
    fun testResultTypeSealed() {
        val success: Result<String> = Result.Success("test")
        val error: Result<String> = Result.Error(RuntimeException("fail"))

        assertTrue(success is Result.Success<*>)
        assertTrue(error is Result.Error)
    }

    @Test
    fun testEntityId() {
        val id = EntityId("test-123")
        assertEquals("test-123", id.value)
    }

    @Test
    fun testAppVersion() {
        val version = AppVersion(
            code = 1,
            name = "1.0",
            minSdk = 28,
            targetSdk = 35
        )
        assertEquals(1, version.code)
        assertEquals("1.0", version.name)
        assertEquals(28, version.minSdk)
        assertEquals(35, version.targetSdk)
    }

    @Test
    fun testOsCompatibility() {
        val compat = OsCompatibility(
            minSdk = 28,
            maxSdk = 35,
            supportedAbis = listOf("arm64-v8a", "x86_64")
        )
        assertEquals(28, compat.minSdk)
        assertEquals(35, compat.maxSdk)
        assertEquals(2, compat.supportedAbis.size)
    }

    @Test
    fun testPackageSource() {
        val source = PackageSource(
            id = EntityId("src-1"),
            uri = "file:///downloads/app.apk",
            scheme = "file",
            expectedHash = HashDigest("sha256", "abc123"),
            sizeInBytes = 1000000
        )
        assertEquals("file", source.scheme)
        assertEquals(1000000L, source.sizeInBytes)
    }

    @Test
    fun testPackageFormatEnum() {
        assertEquals(PackageFormat.APK, PackageFormat.APK)
        assertEquals(PackageFormat.XAPK, PackageFormat.XAPK)
        assertEquals(PackageFormat.APKS, PackageFormat.APKS)
        assertEquals(PackageFormat.AAB, PackageFormat.AAB)
        assertEquals(PackageFormat.UNKNOWN, PackageFormat.UNKNOWN)
    }

    @Test
    fun testProviderTypeEnum() {
        assertEquals(ProviderType.NATIVE, ProviderType.NATIVE)
        assertEquals(ProviderType.ADB, ProviderType.ADB)
        assertEquals(ProviderType.SHIZUKU, ProviderType.SHIZUKU)
        assertEquals(ProviderType.DHIZUKU, ProviderType.DHIZUKU)
    }

    @Test
    fun testProviderCapabilityEnum() {
        assertEquals(ProviderCapability.SILENT_INSTALL, ProviderCapability.SILENT_INSTALL)
        assertEquals(ProviderCapability.UNINSTALL, ProviderCapability.UNINSTALL)
        assertEquals(ProviderCapability.UPDATE, ProviderCapability.UPDATE)
        assertEquals(ProviderCapability.SPLIT_APK_INSTALL, ProviderCapability.SPLIT_APK_INSTALL)
        assertEquals(ProviderCapability.BACKGROUND_INSTALL, ProviderCapability.BACKGROUND_INSTALL)
    }

    @Test
    fun testInstallationOutcome() {
        val outcome = InstallationOutcome(
            source = PackageSource(
                id = EntityId("s1"),
                uri = "file:///app.apk",
                scheme = "file",
                expectedHash = null,
                sizeInBytes = 500000
            ),
            providerId = "native",
            succeeded = true,
            cancelled = false,
            errorMessage = null,
            completedAtMillis = System.currentTimeMillis(),
            packageName = "com.test.app"
        )
        assertTrue(outcome.succeeded)
        assertFalse(outcome.cancelled)
        assertEquals("native", outcome.providerId)
        assertEquals("com.test.app", outcome.packageName)
    }

    @Test
    fun testInstalledApp() {
        val app = InstalledApp(
            packageName = "com.test.app",
            versionCode = 42,
            versionName = "1.2.3",
            appName = "Test App",
            iconData = null,
            isSystemApp = false,
            installTimeMillis = System.currentTimeMillis(),
            updateTimeMillis = System.currentTimeMillis(),
            isHidden = false,
            permissions = listOf("android.permission.INTERNET")
        )
        assertEquals("com.test.app", app.packageName)
        assertEquals(42, app.versionCode)
        assertFalse(app.isSystemApp)
        assertFalse(app.isHidden)
    }

    @Test
    fun testDownloadStatusEnum() {
        assertEquals(DownloadStatus.PENDING, DownloadStatus.PENDING)
        assertEquals(DownloadStatus.RUNNING, DownloadStatus.RUNNING)
        assertEquals(DownloadStatus.COMPLETED, DownloadStatus.COMPLETED)
        assertEquals(DownloadStatus.FAILED, DownloadStatus.FAILED)
        assertEquals(DownloadStatus.CANCELLED, DownloadStatus.CANCELLED)
    }

    @Test
    fun testLauncherVisibility() {
        val visibility = LauncherVisibility(
            visible = true,
            canRestore = true,
            lastChangedAtMillis = System.currentTimeMillis()
        )
        assertTrue(visibility.visible)
        assertTrue(visibility.canRestore)
    }

    @Test
    fun testThreatSeverityValues() {
        assertEquals(5, ThreatSeverity.values().size)
        assertEquals(ThreatSeverity.INFO, ThreatSeverity.INFO)
        assertEquals(ThreatSeverity.LOW, ThreatSeverity.LOW)
        assertEquals(ThreatSeverity.MEDIUM, ThreatSeverity.MEDIUM)
        assertEquals(ThreatSeverity.HIGH, ThreatSeverity.HIGH)
        assertEquals(ThreatSeverity.CRITICAL, ThreatSeverity.CRITICAL)
    }

    @Test
    fun testSecurityFindingSources() {
        assertEquals(7, SecurityFindingSource.values().size)
        assertEquals(SecurityFindingSource.MALWAREBAZAAR, SecurityFindingSource.MALWAREBAZAAR)
        assertEquals(SecurityFindingSource.YARA_LOCAL, SecurityFindingSource.YARA_LOCAL)
        assertEquals(SecurityFindingSource.YARAIFY_CLOUD, SecurityFindingSource.YARAIFY_CLOUD)
        assertEquals(SecurityFindingSource.SIGNATURE, SecurityFindingSource.SIGNATURE)
        assertEquals(SecurityFindingSource.PERMISSION, SecurityFindingSource.PERMISSION)
        assertEquals(SecurityFindingSource.ARCHIVE, SecurityFindingSource.ARCHIVE)
        assertEquals(SecurityFindingSource.INTEGRITY, SecurityFindingSource.INTEGRITY)
    }

    @Test
    fun testLauncherVisibilityRestore() {
        val hidden = LauncherVisibility(visible = false, canRestore = true, lastChangedAtMillis = null)
        val visible = LauncherVisibility(visible = true, canRestore = true, lastChangedAtMillis = System.currentTimeMillis())

        assertFalse(hidden.visible)
        assertTrue(hidden.canRestore)
        assertTrue(visible.visible)
        assertTrue(visible.canRestore)
    }
}
