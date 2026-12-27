package com.installeryz.core.domain

import com.installeryz.core.models.*
import com.installeryz.core.models.ProviderDiagnostic
import kotlinx.serialization.Serializable

/** Provider selection mode. */
@Serializable
enum class ProviderSelectionMode {
    AUTOMATIC,
    MANUAL,
}

/** Fallback policy when the selected provider is unavailable. */
@Serializable
enum class ProviderFallbackPolicy {
    ALLOW_FALLBACK,
    NO_FALLBACK,
}

/** Confirmation policy for provider operations. */
@Serializable
enum class ProviderConfirmationPolicy {
    ALWAYS_CONFIRM,
    CONFIRM_ONLY_UNSAFE,
}

/** Provider priority configuration. */
@Serializable
data class ProviderPriority(
    val providerId: String,
    val priority: Int, // Lower number = higher priority
    val enabled: Boolean = true,
)

/** Provider settings persisted by the user. */
@Serializable
data class ProviderSettings(
    val selectionMode: ProviderSelectionMode = ProviderSelectionMode.AUTOMATIC,
    val defaultProviderId: String? = null,
    val providerPriorities: List<ProviderPriority> = emptyList(),
    val fallbackPolicy: ProviderFallbackPolicy = ProviderFallbackPolicy.ALLOW_FALLBACK,
    val confirmationPolicy: ProviderConfirmationPolicy = ProviderConfirmationPolicy.CONFIRM_ONLY_UNSAFE,
)

/** Result of provider selection with explanation. */
@Serializable
data class ProviderSelectionResult(
    val selectedProviderId: String?,
    val selectedProviderName: String?,
    val reason: String,
    val candidatesConsidered: Int,
    val fallbackUsed: Boolean,
)

/** Provider operation history entry. */
@Serializable
data class ProviderOperationRecord(
    val id: String,
    val providerId: String,
    val packageName: String,
    val operationType: String, // "install", "uninstall", "update"
    val timestampMillis: Long,
    val result: String, // "success", "failure", "cancelled"
    val failureReason: String?,
    val wasFallback: Boolean,
    val userSelected: Boolean,
)

/** Contract: provider settings persistence. */
interface ProviderSettingsRepository {
    suspend fun saveSettings(settings: ProviderSettings)
    suspend fun getSettings(): ProviderSettings
}

/** Contract: provider operation history persistence. */
interface ProviderOperationHistoryRepository {
    suspend fun saveRecord(record: ProviderOperationRecord)
    suspend fun getAllRecords(): List<ProviderOperationRecord>
    suspend fun getRecordsForProvider(providerId: String): List<ProviderOperationRecord>
    suspend fun getRecordsForPackage(packageName: String): List<ProviderOperationRecord>
    suspend fun deleteAllRecords()
}

/** Contract: enhanced provider manager with selection policy, diagnostics, and history. */
interface ProviderManagerExtended {
    /**
     * Register a provider.
     */
    fun register(provider: Any)

    /**
     * Register multiple providers.
     */
    fun registerAll(vararg providers: Any)

    /**
     * List all providers with their current availability and authorization status.
     */
    suspend fun listProviders(): List<ProviderInfo>

    /**
     * Run diagnostics on all providers.
     */
    suspend fun runDiagnostics(): List<ProviderDiagnostic>

    /**
     * Select the best provider for the required capabilities according to user policy.
     * Returns the selected provider and an explanation.
     */
    suspend fun selectProvider(
        requiredCaps: Set<ProviderCapability>,
        packageFormat: String?,
        minSdk: Int?,
        supportedAbis: List<String>,
    ): ProviderSelectionResult

    /**
     * Get a specific provider by ID.
     */
    suspend fun getProvider(id: String): Any?

    /**
     * Get provider settings.
     */
    suspend fun getProviderSettings(): ProviderSettings

    /**
     * Save provider settings.
     */
    suspend fun saveProviderSettings(settings: ProviderSettings)

    /**
     * Record a provider operation in history.
     */
    suspend fun recordOperation(record: ProviderOperationRecord)

    /**
     * Get all operation history.
     */
    suspend fun getOperationHistory(): List<ProviderOperationRecord>

    /**
     * Get operation history for a specific provider.
     */
    suspend fun getOperationHistoryForProvider(providerId: String): List<ProviderOperationRecord>

    /**
     * Get operation history for a specific package.
     */
    suspend fun getOperationHistoryForPackage(packageName: String): List<ProviderOperationRecord>
}
