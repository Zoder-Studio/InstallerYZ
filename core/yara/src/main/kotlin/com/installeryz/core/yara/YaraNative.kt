package com.installeryz.core.yara

import com.installeryz.core.common.Timeouts
import com.installeryz.core.models.EntityId
import com.installeryz.core.models.Result
import com.installeryz.core.models.YaraScanResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Kotlin-side orchestration of the native YARA engine. */
class YaraNative(private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)) {

    /** Load the native library. Safe to call multiple times. */
    fun loadLibrary() {
        System.loadLibrary("installeryz_yara")
    }

    external fun nativeGetVersion(): String
    external fun nativeGetLastError(): String
    external fun nativeIsInitialized(): Boolean
    external fun nativeInitialize(): Int
    external fun nativeCompileRuleset(rulesPath: String, outCompiledPath: String): Int
    external fun nativeScanFile(filePath: String, compiledRulesPath: String, timeoutSeconds: Int): List<String>
    external fun nativeCancelScan(): Boolean

    private var activeJob: Job? = null

    suspend fun getVersion(): String = withContext(Dispatchers.Default) {
        nativeGetVersion()
    }

    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.Default) {
        val code = nativeInitialize()
        if (code == 0) Result.Success(Unit) else Result.Error(RuntimeException("YARA init failed: $code"))
    }

    suspend fun isInitialized(): Boolean = withContext(Dispatchers.Default) {
        nativeIsInitialized()
    }

    suspend fun compileRuleset(rulesPath: String, outCompiledPath: String): Result<Unit> = withContext(Dispatchers.Default) {
        val code = nativeCompileRuleset(rulesPath, outCompiledPath)
        if (code == 0) Result.Success(Unit) else Result.Error(RuntimeException("YARA compile failed: $code"))
    }

    /**
     * Scan a file against a compiled ruleset with timeout and cancellation support.
     * Returns matched rule names.
     */
    suspend fun scanFile(
        filePath: String,
        compiledRulesPath: String,
        timeoutSeconds: Int = Timeouts.YARA_SCAN_SECONDS.toInt(),
        onCancel: () -> Unit = {}
    ): Result<YaraScanResult> = withContext(Dispatchers.Default) {
        val start = System.currentTimeMillis()
        activeJob = this.coroutineContext.job
        val result: List<String>? = withTimeoutOrNull(timeoutSeconds * 1000L) {
            nativeScanFile(filePath, compiledRulesPath, timeoutSeconds)
        }
        val timedOut = result == null
        val cancelled = activeJob?.isCancelled ?: false
        if (cancelled) onCancel()
        val matched = result ?: emptyList()
        val duration = System.currentTimeMillis() - start
        activeJob = null
        Result.Success(
            YaraScanResult(
                rulesetId = EntityId(value = compiledRulesPath),
                matchedRules = matched,
                scanDurationMillis = duration,
                timedOut = timedOut,
                cancelled = cancelled,
            )
        )
    }

    fun cancel() {
        activeJob?.cancel()
        nativeCancelScan()
    }
}
