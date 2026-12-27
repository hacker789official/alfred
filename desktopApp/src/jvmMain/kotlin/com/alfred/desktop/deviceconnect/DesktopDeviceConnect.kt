package com.alfred.desktop.deviceconnect

import com.alfred.desktop.state.playback.ListenTogetherState
import com.alfred.shared.deviceconnect.DeviceConnectDeviceType
import com.alfred.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    val manager: DeviceConnectManager =
        DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP).also {
            it.remote.transferBlocked = { ListenTogetherState.listenTogetherManager.hasActiveOrPendingRoom }
        }
}
