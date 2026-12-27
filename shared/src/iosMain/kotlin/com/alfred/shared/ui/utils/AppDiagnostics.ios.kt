package com.alfred.shared.ui.utils

import com.alfred.shared.crash.IosCrashRecovery
import platform.UIKit.UIDevice

internal actual suspend fun diagnosticDeviceInfo(): DiagnosticDeviceInfo =
    DiagnosticDeviceInfo(
        platform = UIDevice.currentDevice.systemName,
        version = UIDevice.currentDevice.systemVersion,
        device = UIDevice.currentDevice.model,
        crashes = runCatching { IosCrashRecovery.count() }.getOrNull(),
    )
