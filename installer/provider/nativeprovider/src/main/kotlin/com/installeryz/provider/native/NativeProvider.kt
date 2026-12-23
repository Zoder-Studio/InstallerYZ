package com.installeryz.provider.nativeprovider

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageInstaller
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import com.installeryz.core.models.InstallationOutcome
import com.installeryz.core.models.PackageSource
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import com.installeryz.installer.provider.api.InstallationProvider
import com.installeryz.installer.provider.api.ProviderAvailability
import com.installeryz.installer.provider.api.ProviderCapability
import com.installeryz.installer.provider.api.ProviderType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

class NativeProvider(private val context: Context) : InstallationProvider {

    override val id: String = "native"
    override val name: String = "Android PackageInstaller"
    override val type: ProviderType = ProviderType.NATIVE
    override val supportedCapabilities: Set<ProviderCapability> =
        setOf(
            ProviderCapability.SPLIT_APK_INSTALL,
            ProviderCapability.BACKGROUND_INSTALL
        )

    private val workerThread = HandlerThread("NativeProviderWorker").apply { start() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var activeSessionId: Int = -1

    override suspend fun checkAvailability(): ProviderAvailability {
        return withContext(Dispatchers.Default) {
            val canRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.packageManager.canRequestPackageInstalls()
            } else {
                true
            }
            ProviderAvailability(
                available = true,
                authorized = canRequest,
                capabilities = supportedCapabilities,
                error = if (!canRequest) "REQUEST_INSTALL_PACKAGES not granted" else null
            )
        }
    }

    override suspend fun install(source: PackageSource): Result<InstallationOutcome> {
        return withContext(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()

            try {
                val availability = checkAvailability()
                if (!availability.available || !availability.authorized) {
                    return@withContext Result.Error(
                        IllegalStateException("Native provider unavailable: ${availability.error}")
                    )
                }

                val outcome = performInstall(source, startTime)
                Result.Success(outcome)
            } catch (e: Exception) {
                Result.Success(
                    InstallationOutcome(
                        source = source,
                        providerId = id,
                        succeeded = false,
                        cancelled = false,
                        errorMessage = e.message ?: e.toString(),
                        completedAtMillis = System.currentTimeMillis(),
                        packageName = null,
                    )
                )
            }
        }
    }

    override suspend fun uninstall(packageName: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val result = uninstallViaPackageManager(packageName)
                Result.Success(result)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    private fun uninstallViaPackageManager(packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val method = pm.javaClass.getMethod("deletePackage", String::class.java, android.content.IntentSender::class.java, android.os.Handler::class.java)
            method.invoke(pm, packageName, null, null) as Boolean
        } catch (e: Exception) {
            false
        }
    }

    private fun performInstall(source: PackageSource, startTime: Long): InstallationOutcome {
        val installer = context.packageManager.packageInstaller

        val params = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        ).apply {
            setAppPackageName(context.packageName)
        }

        val sessionId = installer.createSession(params)
        activeSessionId = sessionId

        return try {
            val session = installer.openSession(sessionId)

            val sink = session.openWrite("package", 0, source.sizeInBytes ?: -1)
            source.uri?.let { uriString ->
                val uri = android.net.Uri.parse(uriString)
                val scheme = uri.scheme
                if (scheme == "file") {
                    val path = uri.path
                    if (path != null) {
                        val file = java.io.File(path)
                        if (file.exists() && file.isFile) {
                            file.inputStream().use { input ->
                                input.copyTo(sink)
                            }
                        }
                    }
                } else if (scheme == "content") {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.copyTo(sink)
                    }
                }
            }
            sink.close()

            val receiverIntent = Intent("com.installeryz.action.INSTALL_RESULT").apply {
                putExtra("session_id", sessionId)
                putExtra("package_name", source.id.value)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                sessionId,
                receiverIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val intentSender: IntentSender = pendingIntent.intentSender

            session.commit(intentSender)

            InstallationOutcome(
                source = source,
                providerId = id,
                succeeded = true,
                cancelled = false,
                errorMessage = null,
                completedAtMillis = System.currentTimeMillis(),
                packageName = null,
            )
        } catch (e: Exception) {
            try {
                closeSessionSilently(sessionId)
            } catch (ignore: Exception) {
            }
            activeSessionId = -1
            InstallationOutcome(
                source = source,
                providerId = id,
                succeeded = false,
                cancelled = false,
                errorMessage = e.message ?: e.toString(),
                completedAtMillis = System.currentTimeMillis(),
                packageName = null,
            )
        } finally {
            activeSessionId = -1
        }
    }

    private fun closeSessionSilently(sessionId: Int) {
        try {
            val installer = context.packageManager.packageInstaller
            val method = installer.javaClass.getMethod("closeSession", Int::class.javaPrimitiveType)
            method.invoke(installer, sessionId)
        } catch (e: Exception) {
            // Ignore
        }
    }

    suspend fun cancelActiveSession(): Boolean {
        return withContext(Dispatchers.IO) {
            val sessionId = activeSessionId
            if (sessionId >= 0) {
                try {
                    closeSessionSilently(sessionId)
                    activeSessionId = -1
                    true
                } catch (e: Exception) {
                    false
                }
            } else {
                false
            }
        }
    }

    fun handleSessionResult(sessionId: Int, resultCode: Int, data: Intent?): InstallationOutcome {
        val succeeded = resultCode == android.app.Activity.RESULT_OK
        val cancelled = resultCode == android.app.Activity.RESULT_CANCELED

        // PackageInstaller status codes (API 21+)
        val EXTRA_STATUS_CODE = "status"
        val STATUS_FAILURE = 1
        val STATUS_FAILURE_CONFLICTING_EXISTING_APPLICATION = 2
        val STATUS_FAILURE_INVALID_APK = 4
        val STATUS_FAILURE_INVALID_INSTALL_LOCATION = 5
        val STATUS_FAILURE_BLOCKED = 6
        val STATUS_FAILURE_STORAGE = 7
        val STATUS_FAILURE_ABORTED = 8

        val errorMessage = if (!succeeded && !cancelled) {
            val statusCode = data?.getIntExtra(EXTRA_STATUS_CODE, -1) ?: -1
            when (statusCode) {
                STATUS_FAILURE -> "Installation failed"
                STATUS_FAILURE_CONFLICTING_EXISTING_APPLICATION ->
                    "Conflicting existing application (signature mismatch)"
                STATUS_FAILURE_INVALID_APK -> "Invalid APK file"
                STATUS_FAILURE_INVALID_INSTALL_LOCATION ->
                    "Invalid install location"
                STATUS_FAILURE_BLOCKED -> "Installation blocked by policy"
                STATUS_FAILURE_STORAGE -> "Insufficient storage"
                STATUS_FAILURE_ABORTED -> "Installation aborted"
                else -> "Installation failed with unknown error"
            }
        } else {
            null
        }

        activeSessionId = -1

        return InstallationOutcome(
            source = PackageSource(
                id = com.installeryz.core.models.EntityId(value = ""),
                uri = "",
                scheme = "file",
                expectedHash = null,
                sizeInBytes = null,
            ),
            providerId = id,
            succeeded = succeeded,
            cancelled = cancelled,
            errorMessage = errorMessage,
            completedAtMillis = System.currentTimeMillis(),
            packageName = data?.getStringExtra("package_name"),
        )
    }

    fun cleanup() {
        workerThread.quitSafely()
        scope.cancel()
    }
}
