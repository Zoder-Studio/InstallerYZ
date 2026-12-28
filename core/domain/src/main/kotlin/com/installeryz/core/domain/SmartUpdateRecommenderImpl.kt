package com.installeryz.core.domain

import com.installeryz.core.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Provides smart update recommendations based on update candidates and their status. */
class SmartUpdateRecommenderImpl(
    private val updateDetector: UpdateDetector,
) : SmartUpdateRecommender {

    override suspend fun recommend(packageName: String): Result<SmartUpdateRecommendation> =
        withContext(Dispatchers.Default) {
            val result = updateDetector.checkPackageUpdates(packageName)
            when (result) {
                is Result.Success -> {
                    val candidates = result.data
                    if (candidates.isEmpty()) {
                        Result.Success(
                            SmartUpdateRecommendation(
                                packageName = packageName,
                                shouldUpdate = false,
                                priority = UpdatePriority.UNKNOWN,
                                reasons = emptyList(),
                                candidate = null,
                            )
                        )
                    } else {
                        val candidate = candidates.first()
                        val shouldUpdate = candidate.comparison == UpdateComparison.NEWER_AVAILABLE &&
                            candidate.verificationStatus == com.installeryz.core.models.UpdateVerificationStatus.VERIFIED
                        val reasons = buildReasons(candidate)
                        Result.Success(
                            SmartUpdateRecommendation(
                                packageName = packageName,
                                shouldUpdate = shouldUpdate,
                                priority = candidate.priority,
                                reasons = reasons,
                                candidate = candidate,
                            )
                        )
                    }
                }
                is Result.Error -> Result.Error(result.exception)
            }
        }

    override suspend fun recommendAll(): Result<List<SmartUpdateRecommendation>> =
        withContext(Dispatchers.Default) {
            val result = updateDetector.detectUpdates()
            when (result) {
                is Result.Success -> {
                    val recommendations = result.data.candidates.map { candidate ->
                        SmartUpdateRecommendation(
                            packageName = candidate.packageName,
                            shouldUpdate = candidate.comparison == UpdateComparison.NEWER_AVAILABLE &&
                                candidate.verificationStatus == com.installeryz.core.models.UpdateVerificationStatus.VERIFIED,
                            priority = candidate.priority,
                            reasons = buildReasons(candidate),
                            candidate = candidate,
                        )
                    }
                    Result.Success(recommendations)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        }

    private fun buildReasons(candidate: com.installeryz.core.models.UpdateCandidate): List<String> {
        val reasons = mutableListOf<String>()
        when (candidate.comparison) {
            com.installeryz.core.models.UpdateComparison.NEWER_AVAILABLE -> {
                reasons.add("New version available: ${candidate.latestVersionName} (${candidate.latestVersionCode})")
                if (candidate.priority == com.installeryz.core.models.UpdatePriority.CRITICAL) {
                    reasons.add("Critical priority update")
                }
            }
            com.installeryz.core.models.UpdateComparison.UP_TO_DATE -> {
                reasons.add("Already up to date")
            }
            com.installeryz.core.models.UpdateComparison.DOWNGRADE -> {
                reasons.add("Downgrade not available")
            }
            com.installeryz.core.models.UpdateComparison.INCOMPARABLE -> {
                reasons.add("Unable to compare versions")
            }
            com.installeryz.core.models.UpdateComparison.UNKNOWN -> {
                reasons.add("Update status unknown")
            }
        }
        when (candidate.verificationStatus) {
            com.installeryz.core.models.UpdateVerificationStatus.VERIFIED -> {
                reasons.add("Verified and compatible")
            }
            com.installeryz.core.models.UpdateVerificationStatus.INCOMPATIBLE -> {
                reasons.add("Incompatible with this device")
                reasons.addAll(candidate.verificationReasons)
            }
            com.installeryz.core.models.UpdateVerificationStatus.UNVERIFIED -> {
                reasons.add("Verification pending")
            }
            com.installeryz.core.models.UpdateVerificationStatus.BLOCKED -> {
                reasons.add("Blocked by security policy")
            }
            else -> {
                reasons.add("Unknown verification status")
            }
        }
        if (candidate.downloadUrl == null) {
            reasons.add("No download URL available")
        }
        return reasons
    }
}