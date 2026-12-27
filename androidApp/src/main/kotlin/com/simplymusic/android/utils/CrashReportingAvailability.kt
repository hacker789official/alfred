package com.simplymusic.android.utils

import com.simplymusic.android.BuildConfig
import com.simplymusic.shared.utils.isCrashReportingAvailable

/** The FOSS flavor ships without the Sentry SDK, so it never offers crash reporting. */
internal fun isAndroidCrashReportingAvailable(): Boolean = BuildConfig.FLAVOR != "foss" && isCrashReportingAvailable()
