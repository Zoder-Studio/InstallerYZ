package com.installeryz.provider.dhizuku

import android.content.Context
import android.app.admin.DevicePolicyManager
import android.os.Build

import com.installeryz.core.models.*
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderAvailability
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Dhizuku Provider — optional. Uses explicitly granted Device Owner capabilities.
 * Never assumes Device Owner grants unrestricted installation privileges.
 */
class DhizukuProvider(private val context: Context) : InstallationProvider {
    override val id: String = "dhizuku"
    override val name: String = "Dhizuku"
    override val type: ProviderType = ProviderType.DHIZUKU
    override val supportedCapabilities: Set<ProviderCapability> =
        setOf(ProviderCapability.SILENT_INSTALL)

    override suspend fun checkAvailability(): ProviderAvailability {
        return withContext(Dispatchers.Default) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val available = dpm != null
            val authorized = false // Conservative: Device Owner status requires explicit verification
            ProviderAvailability(
                available = available,
                authorized = authorized,
                capabilities = if (authorized) supportedCapabilities else emptySet(),
                error = if (!available) "No Device Policy Manager" else if (!authorized) "Device Owner not active" else null
            )
        }
    }

    override suspend fun install(source: PackageSource): Result<InstallationOutcome> {
        return withContext(Dispatchers.Default) {
            val availability = checkAvailability()
            if (!availability.available || !availability.authorized) {
                Result.Error(IllegalStateException("Dhizuku provider unavailable: ${availability.error}"))
            } else {
                Result.Error(UnsupportedOperationException("Dhizuku install integration not yet wired"))
            }
        }
    }

    override suspend fun uninstall(packageName: String): Result<Boolean> {
        return withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("Dhizuku uninstall not yet implemented"))
        }
    }
}
