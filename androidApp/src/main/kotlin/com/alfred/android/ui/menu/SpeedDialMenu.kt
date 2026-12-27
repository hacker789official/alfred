package com.alfred.android.ui.menu

import androidx.compose.runtime.Composable
import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.model.YTItem
import com.alfred.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.alfred.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
