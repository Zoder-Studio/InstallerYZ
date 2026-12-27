package com.installeryz.provider.manager

import android.content.Context
import com.installeryz.core.domain.*
import com.installeryz.core.models.*
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderDiagnostic
import com.installeryz.installer.provider.api.ProviderInfo
import com.installeryz.installer.provider.api.ProviderType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Enhanced ProviderManager with selection policy, diagnostics, and history tracking.
 *
 * Providers do not depend on each other; only on this manager through the API contract.
 */
class ProviderManagerExtendedImpl(
    private val context: Context,
    private val settingsRepository: ProviderSettingsRepository,
    private val operationHistoryRepository: ProviderOperationHistoryRepository,
) {
    private val providers: MutableList<Any> = mutableListOf()

    fun register(provider: Any) {
        providers.add(provider)
    }

    fun registerAll(vararg providers: Any) {
        this.providers.addAll(providers)
    }

    suspend fun listProviders(): List<ProviderInfo> = withContext(Dispatchers.Default) {
        providers.mapNotNull { p ->
            (p as? InstallationProvider)?.let { provider ->
                val availability = provider.checkAvailability()
                ProviderInfo(
                    id = provider.id,
                    name = provider.name,
                    type = provider.type,
                    available = availability.available,
                    authorized = availability.authorized,
                    supportedCapabilities = provider.supportedCapabilities,
                    lastError = availability.error,
                )
            }
        }
    }

    suspend fun runDiagnostics(): List<ProviderDiagnostic> = withContext(Dispatchers.Default) {
        providers.mapNotNull { p ->
            (p as? InstallationProvider)?.let { provider ->
                val availability = provider.checkAvailability()
                ProviderDiagnostic(
                    providerId = provider.id,
                    available = availability.available,
                    authorized = availability.authorized,
                    supportedCapabilities = provider.supportedCapabilities,
                    failureReason = availability.error,
                )
            }
        }
    }

    suspend fun selectProvider(
        requiredCaps: Set<ProviderCapability>,
        packageFormat: String?,
        minSdk: Int?,
        supportedAbis: List<String>,
    ): ProviderSelectionResult = withContext(Dispatchers.Default) {
        val settings = settingsRepository.getSettings()
        val all = listProviders()
        val candidates = all.filter { info ->
            info.available && info.authorized && requiredCaps.all { cap -> info.supportedCapabilities.contains(cap) }
        }

        var selected: ProviderInfo? = null
        var reason = ""
        var fallbackUsed = false

        if (candidates.isEmpty()) {
            reason = "No available and authorized provider supports required capabilities: ${requiredCaps.joinToString(",")}"
        } else {
            // Apply user selection policy
            when (settings.selectionMode) {
                ProviderSelectionMode.MANUAL -> {
                    val defaultId = settings.defaultProviderId
                    if (defaultId != null) {
                        val defaultCandidate = candidates.find { it.id == defaultId }
                        if (defaultCandidate != null) {
                            selected = defaultCandidate
                            reason = "User-selected default provider: ${defaultCandidate.name}"
                        } else {
                            // Default provider not available for required capabilities, try priority
                            val prioritized = applyPriority(settings, candidates)
                            selected = prioritized.firstOrNull()
                            reason = if (selected != null) "Default provider unavailable, using highest priority: ${selected.name}" else "No provider available"
                            if (selected != null && settings.fallbackPolicy == ProviderFallbackPolicy.ALLOW_FALLBACK) {
                                fallbackUsed = true
                            }
                        }
                    } else {
                        val prioritized = applyPriority(settings, candidates)
                        selected = prioritized.firstOrNull()
                        reason = if (selected != null) "Using highest priority provider: ${selected.name}" else "No provider available"
                        if (selected != null) fallbackUsed = true
                    }
                }
                ProviderSelectionMode.AUTOMATIC -> {
                    val prioritized = applyPriority(settings, candidates)
                    selected = prioritized.firstOrNull()
                    reason = if (selected != null) "Automatically selected: ${selected.name}" else "No provider available"
                    if (selected != null && settings.defaultProviderId != null && selected.id != settings.defaultProviderId) {
                        fallbackUsed = true
                    }
                }
            }

            if (selected == null) {
                reason = "No provider available and authorized for required capabilities"
            }
        }

        ProviderSelectionResult(
            selectedProviderId = selected?.id,
            selectedProviderName = selected?.name,
            reason = reason,
            candidatesConsidered = all.size,
            fallbackUsed = fallbackUsed,
        )
    }

    private fun applyPriority(settings: ProviderSettings, candidates: List<ProviderInfo>): List<ProviderInfo> {
        val priorityMap = settings.providerPriorities.associateBy { it.providerId }
        return candidates.sortedWith(
            compareBy<ProviderInfo>(
                { priorityMap[it.id]?.enabled != true },
                { priorityMap[it.id]?.priority ?: Int.MAX_VALUE }
            )
        )
    }

    suspend fun getProvider(id: String): InstallationProvider? = withContext(Dispatchers.Default) {
        (providers.find { (it as? InstallationProvider)?.id == id } as? InstallationProvider)
    }

    suspend fun getProviderSettings(): ProviderSettings = withContext(Dispatchers.Default) {
        settingsRepository.getSettings()
    }

    suspend fun saveProviderSettings(settings: ProviderSettings) = withContext(Dispatchers.Default) {
        settingsRepository.saveSettings(settings)
    }

    suspend fun recordOperation(record: ProviderOperationRecord) = withContext(Dispatchers.Default) {
        operationHistoryRepository.saveRecord(record)
    }

    suspend fun getOperationHistory(): List<ProviderOperationRecord> = withContext(Dispatchers.Default) {
        operationHistoryRepository.getAllRecords()
    }

    suspend fun getOperationHistoryForProvider(providerId: String): List<ProviderOperationRecord> = withContext(Dispatchers.Default) {
        operationHistoryRepository.getRecordsForProvider(providerId)
    }

    suspend fun getOperationHistoryForPackage(packageName: String): List<ProviderOperationRecord> = withContext(Dispatchers.Default) {
        operationHistoryRepository.getRecordsForPackage(packageName)
    }

    fun getProvidersList(): List<InstallationProvider> = providers.mapNotNull { it as? InstallationProvider }
}
