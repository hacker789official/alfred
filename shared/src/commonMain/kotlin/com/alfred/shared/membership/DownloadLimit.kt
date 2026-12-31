package com.alfred.shared.membership

import kotlinx.coroutines.flow.MutableStateFlow

object DownloadLimit {
    /** True after a download was refused, until the person closes the notice. */
    val reached = MutableStateFlow(false)

    /** How many more downloads fit when [used] songs are already saved or queued. */
    fun room(used: Int): Int {
        val limit = Entitlements(Membership.tier()).downloadLimit ?: return Int.MAX_VALUE
        return (limit - used).coerceAtLeast(0)
    }
}
