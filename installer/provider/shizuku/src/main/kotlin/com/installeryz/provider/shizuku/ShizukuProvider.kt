package com.installeryz.provider.shizuku

import android.content.Context
import android.content.pm.PackageManager

import com.installeryz.core.models.*
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderAvailability
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shizuku Provider — optional. Uses supported Shizuku APIs and requires user
 * authorization. Never assumes Shizuku grants unrestricted installation.
 */
class ShizukuProvider(private val context: Context) : InstallationProvider {
    override val id: String = "shizuku"
    override val name: String = "Shizuku"
    override val type: ProviderType = ProviderType.SHIZUKU
    override val supportedCapabilities: Set<ProviderCapability> =
        setOf(ProviderCapability.SILENT_INSTALL)

    private companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    }

    override suspend fun checkAvailability(): ProviderAvailability {
        return withContext(Dispatchers.Default) {
            val shizukuInstalled = isPackageInstalled(SHIZUKU_PACKAGE)
            val authorized = shizukuInstalled && isShizukuAuthorized()
            ProviderAvailability(
                available = shizukuInstalled,
                authorized = authorized,
                capabilities = if (authorized) supportedCapabilities else emptySet(),
                error = if (!shizukuInstalled) "Shizuku app not installed" else if (!authorized) "Shizuku not authorized" else null
            )
        }
    }

    override suspend fun install(source: PackageSource): Result<InstallationOutcome> {
        return withContext(Dispatchers.Default) {
            val availability = checkAvailability()
            if (!availability.available || !availability.authorized) {
                Result.Error(IllegalStateException("Shizuku provider unavailable: ${availability.error}"))
            } else {
                Result.Error(UnsupportedOperationException("Shizuku install integration not yet wired"))
            }
        }
    }

    override suspend fun uninstall(packageName: String): Result<Boolean> {
        return withContext(Dispatchers.Default) {
            Result.Error(UnsupportedOperationException("Shizuku uninstall not yet implemented"))
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, PackageManager.GET_META_DATA)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun isShizukuAuthorized(): Boolean {
        // Real Shizuku authorization check would bind to the Shizuku service and
        // query the authorization status. Conservative default: not authorized.
        return false
    }
}
