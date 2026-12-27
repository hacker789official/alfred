package com.alfred.android.playback

import com.alfred.shared.model.SongItem
import com.alfred.shared.playback.PlaybackErrorContext
import com.alfred.shared.youtube.playback.PlaybackResource

internal object PlaybackErrorReporter {
    fun setActivePlayback(
        song: SongItem,
        resource: PlaybackResource?,
    ) = Unit

    fun clearActivePlayback() = Unit

    fun report(
        error: Throwable,
        context: PlaybackErrorContext,
    ) = Unit
}
