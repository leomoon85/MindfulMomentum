package com.mindfulmomentum.app

import com.mindfulmomentum.app.data.repository.StarPolicy
import com.mindfulmomentum.app.data.usage.PersonalBaselineSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarPolicyAndBaselineTest {

    @Test
    fun `earn only mode blocks all paid star purchases`() {
        assertFalse(StarPolicy.canPurchase(alreadyPurchased = 0, requestedCount = 1, monthlyCap = 0))
        assertFalse(StarPolicy.canPurchase(alreadyPurchased = 0, requestedCount = 5, monthlyCap = 0))
    }

    @Test
    fun `monthly paid star cap stops purchases past limit`() {
        assertTrue(StarPolicy.canPurchase(alreadyPurchased = 0, requestedCount = 1, monthlyCap = 10))
        assertTrue(StarPolicy.canPurchase(alreadyPurchased = 5, requestedCount = 5, monthlyCap = 10))
        assertFalse(StarPolicy.canPurchase(alreadyPurchased = 6, requestedCount = 5, monthlyCap = 10))
        assertFalse(StarPolicy.canPurchase(alreadyPurchased = 10, requestedCount = 1, monthlyCap = 10))
    }

    @Test
    fun `star pricing matches play store india tiers`() {
        assertEquals(10, StarPolicy.priceInRupees(1))
        assertEquals(49, StarPolicy.priceInRupees(5))
        assertEquals(20, StarPolicy.priceInRupees(2))
    }

    @Test
    fun `active days summary preserves non punitive rest days`() {
        val summary = StarPolicy.activeDaysSummary(
            doneDateIsos = listOf("2026-12-14", "2026-12-15", "2026-12-15", "2026-12-18"),
            restDateIsos = listOf("2026-12-16")
        )
        assertEquals("Active 3 of the last 7 days · 1 rest day", summary)
    }

    @Test
    fun `personal baseline trend labels avoid scores and compare only to self`() {
        val summary = PersonalBaselineSummary(
            hasUsagePermission = true,
            todayMinutes = 90,
            usualMinutes = 120,
            todayUnlocks = 42,
            usualUnlocks = 43,
            todayLateNightChecks = 5,
            usualLateNightChecks = 2,
            last7Days = emptyList()
        )
        assertEquals("↓ 30 min below your usual", summary.trendLabel(90, 120, "min"))
        assertEquals("~ near your usual", summary.trendLabel(42, 43, "checks"))
        assertEquals("↑ 3 more than your usual", summary.trendLabel(5, 2, "checks"))
    }
}
