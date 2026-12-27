package com.simplymusic.shared.ui.mobile

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.simplymusic.shared.db.MusicDatabase
import com.simplymusic.shared.model.SongItem
import com.simplymusic.shared.ui.components.ModalBottomSheet
import com.simplymusic.shared.ui.menu.SongDetailsContent
import com.simplymusic.shared.ui.playback.PlaybackUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MobileSongDetailsSheet(
    state: PlaybackUiState,
    database: MusicDatabase,
    onDismiss: () -> Unit,
    song: SongItem? = state.currentSong,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        SongDetailsContent(
            song = song,
            database = database,
            playbackResource = state.currentPlaybackResource,
            durationMs = state.durationMs.takeIf { it > 0 && state.currentSong?.id == song?.id },
        )
    }
}
