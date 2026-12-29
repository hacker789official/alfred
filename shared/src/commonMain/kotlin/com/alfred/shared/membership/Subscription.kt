package com.alfred.shared.membership

/** expiresAt is null for Lifetime. Times are epoch milliseconds from a signed licence. */
data class Subscription(val tier: MembershipTier, val expiresAt: Long?) {
    /** lastSeen is the latest time the app has recorded, so turning the clock back does not help. */
    fun activeTier(now: Long, lastSeen: Long): MembershipTier =
        if (expiresAt == null || maxOf(now, lastSeen) < expiresAt) tier else MembershipTier.FREE
}

/** After expiry the oldest downloads up to the free limit stay; the rest are returned for removal. */
fun downloadsToRemove(oldestFirst: List<String>, activeTier: MembershipTier): List<String> =
    if (activeTier == MembershipTier.FREE) oldestFirst.drop(Entitlements.FREE_DOWNLOAD_LIMIT) else emptyList()
