package com.simplymusic.desktop.deviceconnect

import com.simplymusic.desktop.state.playback.ListenTogetherState
import com.simplymusic.shared.deviceconnect.DeviceConnectDeviceType
import com.simplymusic.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    val manager: DeviceConnectManager =
        DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP).also {
            it.remote.transferBlocked = { ListenTogetherState.listenTogetherManager.hasActiveOrPendingRoom }
        }
}
