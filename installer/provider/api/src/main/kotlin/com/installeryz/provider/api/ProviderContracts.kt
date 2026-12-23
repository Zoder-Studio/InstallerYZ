package com.installeryz.installer.provider.api

import com.installeryz.core.models.*

/** Result of a provider availability/authorization check. */
data class ProviderAvailability(
    val available: Boolean,
    val authorized: Boolean,
    val capabilities: Set<ProviderCapability>,
    val error: String?,
)

/** Contract all installation providers must implement. */
interface InstallationProvider {
    val id: String
    val name: String
    val type: ProviderType
    val supportedCapabilities: Set<ProviderCapability>

    suspend fun checkAvailability(): ProviderAvailability
    suspend fun install(source: PackageSource): Result<InstallationOutcome>
    suspend fun uninstall(packageName: String): Result<Boolean>
}

/** Diagnostic info for provider selection troubleshooting. */
data class ProviderDiagnostic(
    val providerId: String,
    val available: Boolean,
    val authorized: Boolean,
    val supportedCapabilities: Set<ProviderCapability>,
    val failureReason: String?,
)

/** Provider capability flags. */
enum class ProviderCapability {
    SILENT_INSTALL, UNINSTALL, UPDATE, SPLIT_APK_INSTALL, BACKGROUND_INSTALL
}

/** Provider type. */
enum class ProviderType {
    NATIVE, ADB, SHIZUKU, DHIZUKU
}

/** Provider availability and capability metadata. */
data class ProviderInfo(
    val id: String,
    val name: String,
    val type: ProviderType,
    val available: Boolean,
    val authorized: Boolean,
    val supportedCapabilities: Set<ProviderCapability>,
    val lastError: String?,
)
