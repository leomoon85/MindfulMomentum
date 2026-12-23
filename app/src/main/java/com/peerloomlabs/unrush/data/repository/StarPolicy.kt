package com.peerloomlabs.unrush.data.repository

/**
 * Pure, testable domain policy for Mindful Momentum's Star System
 * (`Earn free with tasks` · `Optional 1 Star = ₹10` · hard monthly paid cap).
 */
object StarPolicy {
    const val DEFAULT_MONTHLY_PAID_CAP = 10 // ₹100/month max by default
    const val MAX_MONTHLY_PAID_CAP = 10
    const val MIN_MONTHLY_PAID_CAP = 0      // 0 = Earn-Only mode

    const val SKU_STAR_1 = "mindful_star_1_inr10"
    const val SKU_STAR_5 = "mindful_star_5_inr49"
    const val SKU_PLUS_ANNUAL = "mindful_plus_annual"
    const val SKU_PLUS_LIFETIME = "mindful_plus_lifetime"

    fun priceInRupees(starCount: Int): Int {
        return when (starCount) {
            5 -> 49
            else -> starCount.coerceAtLeast(0) * 10
        }
    }

    fun canPurchase(alreadyPurchased: Int, requestedCount: Int, monthlyCap: Int): Boolean {
        if (requestedCount <= 0) return false
        val effectiveCap = monthlyCap.coerceIn(MIN_MONTHLY_PAID_CAP, MAX_MONTHLY_PAID_CAP)
        return alreadyPurchased + requestedCount <= effectiveCap
    }

    fun activeDaysSummary(doneDateIsos: List<String>, restDateIsos: List<String>): String {
        val uniqueDone = doneDateIsos.distinct().size
        val uniqueRest = restDateIsos.distinct().size
        return if (uniqueRest > 0) {
            "Active $uniqueDone of the last 7 days · $uniqueRest rest day${if (uniqueRest == 1) "" else "s"}"
        } else {
            "Active $uniqueDone of the last 7 days · No streak resets"
        }
    }
}
