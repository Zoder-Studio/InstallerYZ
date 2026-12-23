package com.installeryz.provider.manager

import android.content.Context

import com.installeryz.core.models.*
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderDiagnostic
import com.installeryz.installer.provider.api.ProviderInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

/**
 * Provider Manager — aggregates providers and selects one based on availability,
 * authorization, capabilities, user preference, and operation requirements.
 * Providers do not depend on each other; only on this manager through the API contract.
 */
class ProviderManager(private val context: Context) {
    private val providers: MutableList<InstallationProvider> = mutableListOf()

    fun register(provider: InstallationProvider) {
        providers.add(provider)
    }

    fun registerAll(vararg providers: InstallationProvider) {
        this.providers.addAll(providers)
    }

    suspend fun listProviders(): List<ProviderInfo> = withContext(Dispatchers.Default) {
        providers.map { p ->
            val availability = p.checkAvailability()
            ProviderInfo(
                id = p.id,
                name = p.name,
                type = p.type,
                available = availability.available,
                authorized = availability.authorized,
                supportedCapabilities = p.supportedCapabilities,
                lastError = availability.error,
            )
        }
    }

    /**
     * Select the best provider for the required capabilities.
     * Considers availability, authorization, capabilities, user preference.
     */
    suspend fun selectProvider(required: Set<ProviderCapability>): ProviderInfo? = withContext(Dispatchers.Default) {
        val all = listProviders()
        val candidates = all.filter { info ->
            info.available && info.authorized && required.all { cap -> info.supportedCapabilities.contains(cap) }
        }
        if (candidates.isEmpty()) null else candidates.first() // prefer first registered = priority order
    }

    suspend fun getProvider(id: String): InstallationProvider? = withContext(Dispatchers.Default) {
        providers.find { it.id == id }
    }

    suspend fun runDiagnostics(): List<ProviderDiagnostic> = withContext(Dispatchers.Default) {
        providers.map { p ->
            val availability = p.checkAvailability()
            ProviderDiagnostic(
                providerId = p.id,
                available = availability.available,
                authorized = availability.authorized,
                supportedCapabilities = p.supportedCapabilities,
                failureReason = availability.error,
            )
        }
    }
}
