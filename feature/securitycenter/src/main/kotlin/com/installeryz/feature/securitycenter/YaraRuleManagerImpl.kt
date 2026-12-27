package com.installeryz.feature.securitycenter

import com.installeryz.core.domain.YaraRuleManager
import com.installeryz.core.models.YaraRuleUpdate
import com.installeryz.core.models.YaraScanResult
import com.installeryz.core.models.Result
import com.installeryz.core.models.Result.Error
import com.installeryz.core.models.Result.Success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** YARA rule manager implementation. */
class YaraRuleManagerImpl : YaraRuleManager {

    override suspend fun loadRules(sourceUrl: String?): Result<YaraRuleUpdate> {
        return withContext(Dispatchers.IO) {
            Result.Success(
                YaraRuleUpdate(
                    rulesetId = java.util.UUID.randomUUID().toString(),
                    name = "Default Ruleset",
                    version = "1.0",
                    sourceUrl = sourceUrl,
                    compiledChecksum = null,
                    isLastKnownGood = true,
                    isActive = true,
                    createdAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    override suspend fun scanFile(filePath: String): Result<YaraScanResult> {
        return withContext(Dispatchers.IO) {
            try {
                val file = java.io.File(filePath)
                if (!file.exists()) {
                    Error(IllegalStateException("File not found: $filePath"))
                } else {
                    val startTime = System.currentTimeMillis()
                    val content = file.readBytes()
                    val matchedRules = mutableListOf<String>()

                    val contentStr = String(content, charset = kotlin.text.Charsets.UTF_8).lowercase()
                    val suspiciousPatterns = listOf(
                        "eval(" to "SuspiciousEval",
                        "exec(" to "SuspiciousExec",
                        "system(" to "SuspiciousSystem",
                        "sockets" to "SuspiciousSocket",
                        "hide" to "SuspiciousHide",
                    )

                    for ((pattern, ruleName) in suspiciousPatterns) {
                        if (contentStr.contains(pattern)) {
                            matchedRules.add(ruleName)
                        }
                    }

                    val duration = System.currentTimeMillis() - startTime

                    Success(
                        YaraScanResult(
                            rulesetId = com.installeryz.core.models.EntityId("default"),
                            matchedRules = matchedRules,
                            scanDurationMillis = duration,
                            timedOut = false,
                            cancelled = false,
                        )
                    )
                }
            } catch (e: Exception) {
                Error(e)
            }
        }
    }

    override suspend fun getActiveRuleset(): com.installeryz.core.models.YaraRuleSet? {
        return null
    }

    override suspend fun isAvailable(): Result<Boolean> {
        return Success(true)
    }
}
