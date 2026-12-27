package com.alfred.android.utils

import com.alfred.android.BuildConfig
import com.alfred.shared.utils.isCrashReportingAvailable

/** The FOSS flavor ships without the Sentry SDK, so it never offers crash reporting. */
internal fun isAndroidCrashReportingAvailable(): Boolean = BuildConfig.FLAVOR != "foss" && isCrashReportingAvailable()
