package com.alfred.shared.membership

import androidx.compose.runtime.snapshots.Snapshot
import com.alfred.shared.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals

class MembershipSnapshotTest {
    /** Composition and download threads both ask for the plan. A write here crashes the recomposer. */
    @Test
    fun readingThePlanWritesNoSnapshotState() {
        Settings.shared.licenseLastSeen = 0L
        var writes = 0
        val snapshot = Snapshot.takeMutableSnapshot(writeObserver = { writes++ })
        try {
            snapshot.enter { Membership.tier() }
        } finally {
            snapshot.dispose()
        }
        assertEquals(0, writes)
    }
}
