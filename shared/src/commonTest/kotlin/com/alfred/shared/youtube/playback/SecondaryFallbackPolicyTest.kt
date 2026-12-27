package com.alfred.shared.youtube.playback

import com.metrolist.innertubex.extraction.StreamResolveException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecondaryFallbackPolicyTest {
    @Test
    fun networkFailuresAreEligibleForSecondaryExtraction() {
        assertTrue(shouldAttemptNewPipeFallback(StreamResolveException.Reason.NETWORK, emptyList()))
    }

    @Test
    fun timeoutAndForbiddenDiagnosticsAreEligible() {
        assertTrue(shouldAttemptNewPipeFallback(StreamResolveException.Reason.NO_PLAYABLE_STREAM, listOf("request:timeout")))
        assertTrue(shouldAttemptNewPipeFallback(StreamResolveException.Reason.NO_PLAYABLE_STREAM, listOf("request:http_403")))
    }

    @Test
    fun playabilityAndRateLimitFailuresAreNotEligibleByThemselves() {
        assertFalse(shouldAttemptNewPipeFallback(StreamResolveException.Reason.UNAVAILABLE, emptyList()))
        assertFalse(shouldAttemptNewPipeFallback(StreamResolveException.Reason.NO_PLAYABLE_STREAM, listOf("HTTP 429 Too Many Requests")))
    }

    @Test
    fun primaryExtractorLeavesTimeForEligibleSecondaryFallback() {
        assertEquals(
            35_000L,
            innerTubePrimaryTimeoutMs(
                resolveTimeoutMs = 55_000L,
                elapsedMs = 0L,
                secondaryFallbackEligible = true,
                preferSecondary = false,
                secondaryTimeoutMs = 20_000L,
            ),
        )
        assertEquals(
            35_000L,
            innerTubePrimaryTimeoutMs(
                resolveTimeoutMs = 55_000L,
                elapsedMs = 20_000L,
                secondaryFallbackEligible = true,
                preferSecondary = true,
                secondaryTimeoutMs = 20_000L,
            ),
        )
        assertEquals(
            55_000L,
            innerTubePrimaryTimeoutMs(
                resolveTimeoutMs = 55_000L,
                elapsedMs = 0L,
                secondaryFallbackEligible = false,
                preferSecondary = false,
                secondaryTimeoutMs = 20_000L,
            ),
        )
    }
}
