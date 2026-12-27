package com.simplymusic.shared.utils

import kotlin.time.Clock

object SimplyMusicClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
