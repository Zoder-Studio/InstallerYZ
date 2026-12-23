package com.installeryz.installer.engine

import com.installeryz.core.models.*
import org.junit.Test
import org.junit.Assert.*

class InstallerEngineTest {

    @Test
    fun testSecurityRejectionException() {
        val exception = SecurityRejectionException("Critical threat found")
        assertEquals("Critical threat found", exception.message)
    }

    @Test
    fun testProviderUnavailableException() {
        val exception = ProviderUnavailableException("No provider available")
        assertEquals("No provider available", exception.message)
    }

    @Test
    fun testProviderCapabilityRequired() {
        val required = setOf(ProviderCapability.SPLIT_APK_INSTALL)
        assertTrue(required.contains(ProviderCapability.SPLIT_APK_INSTALL))
    }

    @Test
    fun testInstallationOutcomeSuccess() {
        val outcome = InstallationOutcome(
            source = PackageSource(
                id = EntityId("s1"),
                uri = "file:///app.apk",
                scheme = "file",
                expectedHash = null,
                sizeInBytes = 1000000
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
        assertNull(outcome.errorMessage)
        assertEquals("native", outcome.providerId)
    }

    @Test
    fun testInstallationOutcomeFailure() {
        val outcome = InstallationOutcome(
            source = PackageSource(
                id = EntityId("s1"),
                uri = "file:///app.apk",
                scheme = "file",
                expectedHash = null,
                sizeInBytes = 1000000
            ),
            providerId = "native",
            succeeded = false,
            cancelled = false,
            errorMessage = "Installation failed",
            completedAtMillis = System.currentTimeMillis(),
            packageName = null
        )
        assertFalse(outcome.succeeded)
        assertFalse(outcome.cancelled)
        assertEquals("Installation failed", outcome.errorMessage)
    }

    @Test
    fun testInstallationOutcomeCancelled() {
        val outcome = InstallationOutcome(
            source = PackageSource(
                id = EntityId("s1"),
                uri = "file:///app.apk",
                scheme = "file",
                expectedHash = null,
                sizeInBytes = 1000000
            ),
            providerId = "native",
            succeeded = false,
            cancelled = true,
            errorMessage = null,
            completedAtMillis = System.currentTimeMillis(),
            packageName = null
        )
        assertFalse(outcome.succeeded)
        assertTrue(outcome.cancelled)
    }
}
