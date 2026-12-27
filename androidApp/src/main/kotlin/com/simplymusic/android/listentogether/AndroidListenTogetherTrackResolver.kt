package com.simplymusic.android.listentogether

import com.simplymusic.shared.listentogether.ListenTogetherTrackResolver
import com.simplymusic.shared.listentogether.toSongItem
import com.simplymusic.shared.model.SongItem

internal fun androidListenTogetherTrackResolver(
    metadata: suspend (String) -> SongItem?,
    fallbackArtist: suspend () -> String,
): ListenTogetherTrackResolver =
    ListenTogetherTrackResolver { track ->
        metadata(track.id) ?: track.toSongItem(
            fallbackArtist = fallbackArtist(),
            omitNonPositiveDuration = true,
        )
    }
