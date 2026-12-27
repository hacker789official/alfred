package com.simplymusic.desktop.state.content

import com.simplymusic.shared.db.entities.PlaylistEntity
import com.simplymusic.shared.db.hasCompleteStoredSongs
import com.simplymusic.shared.model.SongItem
import kotlinx.coroutines.Job

internal fun hasCompleteStoredPlaylist(
    playlist: PlaylistEntity,
    songs: List<SongItem>,
): Boolean = playlist.hasCompleteStoredSongs(songs)

internal suspend fun awaitCompletePlaylist(
    loadJob: Job?,
    hasMore: () -> Boolean,
): Boolean {
    if (hasMore()) loadJob?.join()
    return !hasMore()
}
