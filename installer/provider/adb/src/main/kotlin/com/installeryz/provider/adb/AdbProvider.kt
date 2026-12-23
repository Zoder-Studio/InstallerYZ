package com.installeryz.provider.adb

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.installeryz.core.models.*
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderAvailability
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderType

/**
 * ADB Provider — optional. Requires an authorized ADB session (adb install).
 * Never assumes ADB grants unrestricted installation privileges.
 */
class AdbProvider(private val context: Context) : InstallationProvider {
    override val id: String = "adb"
    override val name: String = "ADB"
    override val type: ProviderType = ProviderType.ADB
    override val supportedCapabilities: Set<ProviderCapability> =
        setOf(ProviderCapability.SILENT_INSTALL, ProviderCapability.UNINSTALL)

    override suspend fun checkAvailability(): ProviderAvailability {
        return withContext(Dispatchers.Default) {
            val adbAvailable = adbBinaryAvailable()
            val authorized = adbAvailable && adbAuthorized()
            ProviderAvailability(
                available = adbAvailable,
                authorized = authorized,
                capabilities = if (authorized) supportedCapabilities else emptySet(),
                error = if (!adbAvailable) "adb binary not found" else if (!authorized) "ADB not authorized" else null
            )
        }
    }

    override suspend fun install(source: PackageSource): Result<InstallationOutcome> {
        return withContext(Dispatchers.Default) {
            val availability = checkAvailability()
            if (!availability.available || !availability.authorized) {
                Result.Error(IllegalStateException("ADB provider unavailable: ${availability.error}"))
            } else {
                Result.Error(UnsupportedOperationException("ADB install path not yet wired to ProcessBuilder"))
            }
        }
    }

    override suspend fun uninstall(packageName: String): Result<Boolean> {
        return withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("ADB uninstall not yet implemented"))
        }
    }

    private fun adbBinaryAvailable(): Boolean {
        return Runtime.getRuntime().exec("which adb").waitFor() == 0
    }

    private fun adbAuthorized(): Boolean {
        // Conservative: not authorized until actually verified via `adb get-state`.
        return false
    }
}
