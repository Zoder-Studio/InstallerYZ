package com.installeryz.installer.engine

import android.content.Context
import com.installeryz.core.domain.Installer
import com.installeryz.core.domain.PackageResolver
import com.installeryz.core.domain.SecurityAnalyzer
import com.installeryz.core.database.AppDatabase
import com.installeryz.core.database.InstallationHistoryEntity
import com.installeryz.core.models.InstallationOutcome
import com.installeryz.core.models.PackageAnalysis
import com.installeryz.core.models.PackageFormat
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.ProviderCapability
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.core.models.SecurityReport
import com.installeryz.core.security.SignatureVerifier
import com.installeryz.core.security.SignatureVerificationResult
import com.installeryz.core.security.ThreatAggregator
import com.installeryz.core.yara.YaraNative
import com.installeryz.installer.provider.api.ProviderCapability as ApiProviderCapability
import com.installeryz.installer.provider.api.ProviderInfo
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.provider.manager.ProviderManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstallerEngine(
    private val context: Context,
    private val packageResolver: PackageResolver,
    private val securityAnalyzer: SecurityAnalyzer,
    private val signatureVerifier: SignatureVerifier,
    private val threatAggregator: ThreatAggregator,
    private val providerManager: ProviderManager,
    private val database: AppDatabase?,
) : Installer {

    private val activeOperations = mutableMapOf<String, Boolean>()

    override suspend fun install(source: PackageSource): Result<InstallationOutcome> {
        val sourceKey = source.uri ?: source.id.value

        if (activeOperations[sourceKey] == true) {
            return Result.Error(IllegalStateException("Installation already in progress for $sourceKey"))
        }

        activeOperations[sourceKey] = true

        return try {
            executeInstall(source)
        } finally {
            activeOperations.remove(sourceKey)
        }
    }

    private suspend fun executeInstall(source: PackageSource): Result<InstallationOutcome> {
        // 1. Resolve and analyze the package source.
        val resolveResult = packageResolver.resolve(source)
        if (resolveResult is Error) {
            return Result.Error(resolveResult.exception)
        }
        val analysis: PackageAnalysis = (resolveResult as Result.Success<PackageAnalysis>).data

        // 2. Integrity / signature verification.
        val sigResult = signatureVerifier.verifySignature(source.uri ?: "")
        if (sigResult is Error) {
            return Result.Error(sigResult.exception)
        }
        val signatureResult: SignatureVerificationResult = (sigResult as Result.Success<SignatureVerificationResult>).data
        if (!signatureResult.valid) {
            return Result.Error(SecurityRejectionException("Signature verification failed: ${signatureResult.error}"))
        }

        // 3. Security analysis / threat aggregation.
        val securityResult = securityAnalyzer.analyze(analysis)
        if (securityResult is Error) {
            return Result.Error(securityResult.exception)
        }
        val securityReport: SecurityReport = (securityResult as Result.Success<SecurityReport>).data

        // CRITICAL findings block installation — no provider fallback can override.
        if (securityReport.isBlocked) {
            persistInstallationRecord(
                source = source,
                providerId = "none",
                succeeded = false,
                cancelled = false,
                errorMessage = "Installation blocked: critical threat findings",
                packageName = analysis.packageName,
            )
            return Result.Error(SecurityRejectionException("Installation blocked: critical threat findings"))
        }

        // 4. Select provider supporting required capabilities.
        val requiredCaps = setOf(ApiProviderCapability.SPLIT_APK_INSTALL)
        val providerInfo = providerManager.selectProvider(requiredCaps)
            ?: return Result.Error(ProviderUnavailableException("No provider available for required capabilities"))

        val provider = providerManager.getProvider(providerInfo.id)
            ?: return Result.Error(ProviderUnavailableException("Provider ${providerInfo.id} not registered"))

        // 5. Install via selected provider.
        val installResult = provider.install(source)
        if (installResult is Result.Success) {
            val outcome = installResult.data
            // 7. Persist the result.
            persistInstallationRecord(
                source = source,
                providerId = provider.id,
                succeeded = outcome.succeeded,
                cancelled = outcome.cancelled,
                errorMessage = outcome.errorMessage,
                packageName = analysis.packageName,
            )
        }
        return installResult
    }

    override suspend fun uninstall(packageName: String): Result<Boolean> {
        return withContext(Dispatchers.Default) {
            val providerInfo = providerManager.selectProvider(setOf(ApiProviderCapability.UNINSTALL))
                ?: return@withContext Result.Error(ProviderUnavailableException("No uninstall provider"))
            val provider = providerManager.getProvider(providerInfo.id)
                ?: return@withContext Result.Error(ProviderUnavailableException("Provider not registered"))
            provider.uninstall(packageName)
        }
    }

    private suspend fun persistInstallationRecord(
        source: PackageSource,
        providerId: String,
        succeeded: Boolean,
        cancelled: Boolean,
        errorMessage: String?,
        packageName: String?,
    ) {
        if (database == null) return

        withContext(Dispatchers.IO) {
            try {
                database.installationHistoryDao().insert(
                    InstallationHistoryEntity(
                        packageName = packageName,
                        providerId = providerId,
                        succeeded = succeeded,
                        cancelled = cancelled,
                        errorMessage = errorMessage,
                        completedAtMillis = System.currentTimeMillis(),
                        sourceUri = source.uri,
                    )
                )
            } catch (e: Exception) {
            }
        }
    }

    suspend fun getInstallationHistory(): List<InstallationHistoryEntity> {
        return if (database != null) {
            withContext(Dispatchers.IO) {
                database.installationHistoryDao().getAll()
            }
        } else {
            emptyList()
        }
    }

    suspend fun cancelInstallation(sourceUri: String): Boolean {
        return withContext(Dispatchers.Default) {
            if (activeOperations.remove(sourceUri) == true) {
                true
            } else {
                false
            }
        }
    }

    fun getActiveOperations(): Map<String, Boolean> {
        return activeOperations.toMap()
    }
}

class SecurityRejectionException(message: String) : Exception(message)
class ProviderUnavailableException(message: String) : Exception(message)