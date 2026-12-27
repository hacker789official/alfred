package com.simplymusic.android.ui.menu

import androidx.compose.runtime.Composable
import com.simplymusic.shared.db.MusicDatabase
import com.simplymusic.shared.model.YTItem
import com.simplymusic.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.simplymusic.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
