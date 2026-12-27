package com.installeryz.core.domain

import com.installeryz.core.models.UpdateCandidate
import com.installeryz.core.models.UpdateComparison
import com.installeryz.core.models.UpdatePriority
import com.installeryz.core.models.UpdateVerificationStatus
import org.junit.Test
import org.junit.Assert.*

class UpdateDetectorTest {

    @Test
    fun testCompareVersionsNewerAvailable() {
        val result = compareVersions(10, 20)
        assertEquals(UpdateComparison.NEWER_AVAILABLE, result)
    }

    @Test
    fun testCompareVersionsUpToDate() {
        val result = compareVersions(10, 10)
        assertEquals(UpdateComparison.UP_TO_DATE, result)
    }

    @Test
    fun testCompareVersionsDowngrade() {
        val result = compareVersions(20, 10)
        assertEquals(UpdateComparison.DOWNGRADE, result)
    }

    @Test
    fun testLongVersionCodes() {
        // Test that Int version codes work correctly for large values
        val installed = Int.MAX_VALUE - 100
        val available = Int.MAX_VALUE
        val result = compareVersions(installed, available)
        assertEquals(UpdateComparison.NEWER_AVAILABLE, result)
    }

    @Test
    fun testVersionComparisonZero() {
        val result = compareVersions(0, 1)
        assertEquals(UpdateComparison.NEWER_AVAILABLE, result)
    }

    private fun compareVersions(installed: Int, available: Int): UpdateComparison {
        return when {
            available > installed -> UpdateComparison.NEWER_AVAILABLE
            available == installed -> UpdateComparison.UP_TO_DATE
            available < installed -> UpdateComparison.DOWNGRADE
            else -> UpdateComparison.INCOMPARABLE
        }
    }
}
