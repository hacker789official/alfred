package com.simplymusic.android.ui.components

import com.simplymusic.android.playback.PlayerConnection
import com.simplymusic.android.ui.utils.playSong
import com.simplymusic.shared.model.AlbumItem
import com.simplymusic.shared.model.ArtistItem
import com.simplymusic.shared.model.BrowseItem
import com.simplymusic.shared.model.EpisodeItem
import com.simplymusic.shared.model.PlaylistItem
import com.simplymusic.shared.model.PodcastItem
import com.simplymusic.shared.model.SongItem
import com.simplymusic.shared.model.YTItem
import com.simplymusic.shared.model.toSongItem
import com.simplymusic.shared.ui.components.CollectionPreviews
import kotlinx.coroutines.CoroutineScope

fun handleItemClick(
    item: YTItem,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onNavigateToPlaylist: (String, String?) -> Unit,
    onNavigateToPodcast: (String) -> Unit,
    playerConnection: PlayerConnection?,
    scope: CoroutineScope,
    onNavigateToBrowse: (String, String?, String) -> Unit = { _, _, _ -> },
    songs: List<SongItem> = emptyList(),
    startVideo: Boolean = false,
) {
    when (item) {
        is SongItem -> {
            playSong(item, playerConnection, scope, songs, startVideo = startVideo)
        }

        is AlbumItem -> {
            onNavigateToAlbum(item.id)
        }

        is ArtistItem -> {
            CollectionPreviews.record(item)
            onNavigateToArtist(item.id)
        }

        is PlaylistItem -> {
            onNavigateToPlaylist(item.id, item.thumbnail)
        }

        is PodcastItem -> {
            onNavigateToPodcast(item.id)
        }

        is EpisodeItem -> {
            playSong(item.toSongItem(), playerConnection, scope, songs)
        }

        is BrowseItem -> {
            onNavigateToBrowse(item.id, item.params, item.title)
        }
    }
}
