package com.alfred.shared.membership

/** color is the ARGB seed for the app's palette; tier is who keeps it once plans open. */
enum class AlfredTheme(val title: String, val color: Long, val tier: MembershipTier) {
    VIOLET("Violet", 0xFF8B2CF5, MembershipTier.PREMIUM),
    MIDNIGHT("Midnight", 0xFF1677FF, MembershipTier.PREMIUM),
    EMERALD("Emerald", 0xFF22D63A, MembershipTier.PREMIUM),
    CRIMSON("Crimson", 0xFFF01820, MembershipTier.LUXURY),
    FOUNDER_GOLD("Founder Gold", 0xFFFFB000, MembershipTier.LUXURY),
}
