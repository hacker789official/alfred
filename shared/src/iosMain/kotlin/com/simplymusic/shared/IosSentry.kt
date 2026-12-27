package com.simplymusic.shared

import com.simplymusic.shared.utils.isCrashReportingAvailable

/** Sideloading changes bundle IDs and drops version suffixes, so neither identifies the release. */
fun iosSentryRelease(): String = "com.simplymusic.ios@${BuildConfig.APP_VERSION}"

fun iosCrashReportingAvailable(): Boolean = isCrashReportingAvailable()
