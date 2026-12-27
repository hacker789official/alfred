package com.alfred.android.ui.components

import com.alfred.android.playback.PlayerConnection
import com.alfred.android.ui.utils.playSong
import com.alfred.shared.model.AlbumItem
import com.alfred.shared.model.ArtistItem
import com.alfred.shared.model.BrowseItem
import com.alfred.shared.model.EpisodeItem
import com.alfred.shared.model.PlaylistItem
import com.alfred.shared.model.PodcastItem
import com.alfred.shared.model.SongItem
import com.alfred.shared.model.YTItem
import com.alfred.shared.model.toSongItem
import com.alfred.shared.ui.components.CollectionPreviews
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
