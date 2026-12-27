/**
 * SimplyMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.simplymusic.android.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.simplymusic.android.playback.PlayerConnection
import com.simplymusic.android.ui.component.AdaptiveModalBottomSheet
import com.simplymusic.shared.db.MusicDatabase
import com.simplymusic.shared.model.SongItem
import com.simplymusic.shared.ui.menu.SongDetailsContent
import com.simplymusic.shared.youtube.playback.PlaybackResource
import org.koin.compose.koinInject

@Composable
fun SongDetailsSheet(
    song: SongItem?,
    playbackResource: PlaybackResource? = null,
    volume: Float? = null,
    onDismiss: () -> Unit,
) {
    val database: MusicDatabase = koinInject()
    val playerConnection: PlayerConnection = koinInject()
    val currentResource by playerConnection.currentPlaybackResource.collectAsState()
    val currentVolume by playerConnection.volume.collectAsState()
    AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
        SongDetailsContent(song, database, playbackResource ?: currentResource, volume ?: currentVolume)
    }
}
