package com.simplymusic.shared.ui.utils

import com.simplymusic.shared.crash.FileCrashStore
import com.simplymusic.shared.utils.XdgUtils
import java.io.File

internal actual suspend fun diagnosticDeviceInfo(): DiagnosticDeviceInfo =
    DiagnosticDeviceInfo(
        platform = System.getProperty("os.name"),
        version = System.getProperty("os.version"),
        device = System.getProperty("os.arch"),
        crashes = runCatching { FileCrashStore(File(XdgUtils.getXdgDataHome(), "simplymusic/crashes")).count() }.getOrNull(),
    )
