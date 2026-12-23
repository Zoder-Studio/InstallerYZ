package com.installeryz.core.yara

import com.installeryz.core.models.*
import org.junit.Test
import org.junit.Assert.*

class YaraNativeTest {

    @Test
    fun testYaraScanResultMatched() {
        val result = YaraScanResult(
            rulesetId = EntityId("ruleset-1"),
            matchedRules = listOf("trojan-rule", "malware-rule"),
            scanDurationMillis = 3000,
            timedOut = false,
            cancelled = false
        )
        assertEquals(2, result.matchedRules.size)
        assertTrue(result.matchedRules.contains("trojan-rule"))
        assertFalse(result.timedOut)
        assertFalse(result.cancelled)
    }

    @Test
    fun testYaraScanResultNoMatch() {
        val result = YaraScanResult(
            rulesetId = EntityId("ruleset-1"),
            matchedRules = emptyList(),
            scanDurationMillis = 1000,
            timedOut = false,
            cancelled = false
        )
        assertTrue(result.matchedRules.isEmpty())
        assertFalse(result.timedOut)
    }

    @Test
    fun testYaraScanResultTimedOut() {
        val result = YaraScanResult(
            rulesetId = EntityId("ruleset-1"),
            matchedRules = emptyList(),
            scanDurationMillis = 120000,
            timedOut = true,
            cancelled = false
        )
        assertTrue(result.timedOut)
    }

    @Test
    fun testYaraScanResultCancelled() {
        val result = YaraScanResult(
            rulesetId = EntityId("ruleset-1"),
            matchedRules = emptyList(),
            scanDurationMillis = 5000,
            timedOut = false,
            cancelled = true
        )
        assertTrue(result.cancelled)
    }

    @Test
    fun testYaraRuleSetActive() {
        val ruleset = YaraRuleSet(
            id = EntityId("r1"),
            name = "Security Rules",
            version = "2.0",
            sha256 = HashDigest("sha256", "abc"),
            compiledChecksum = "compiled",
            isLastKnownGood = true,
            isActive = true,
            createdAtMillis = System.currentTimeMillis(),
            sourceUrl = null
        )
        assertTrue(ruleset.isActive)
        assertTrue(ruleset.isLastKnownGood)
    }

    @Test
    fun testYaraRuleSetInactive() {
        val ruleset = YaraRuleSet(
            id = EntityId("r2"),
            name = "Old Rules",
            version = "1.0",
            sha256 = HashDigest("sha256", "def"),
            compiledChecksum = null,
            isLastKnownGood = false,
            isActive = false,
            createdAtMillis = System.currentTimeMillis(),
            sourceUrl = null
        )
        assertFalse(ruleset.isActive)
        assertFalse(ruleset.isLastKnownGood)
        assertNull(ruleset.compiledChecksum)
    }

    @Test
    fun testHashDigestYara() {
        val hash = HashDigest("sha256", "deadbeef")
        assertEquals("sha256:deadbeef", hash.toHexString())
    }
}
