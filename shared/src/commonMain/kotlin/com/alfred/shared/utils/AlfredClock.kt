package com.alfred.shared.utils

import kotlin.time.Clock

object AlfredClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
