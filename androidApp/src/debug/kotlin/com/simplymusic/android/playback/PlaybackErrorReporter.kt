package com.simplymusic.android.playback

import com.simplymusic.shared.model.SongItem
import com.simplymusic.shared.playback.PlaybackErrorContext
import com.simplymusic.shared.youtube.playback.PlaybackResource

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
