package com.alfred.shared.ui.screens

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.playlist.PlaylistChanges
import com.alfred.shared.playlist.appendPlaylistSongs
import com.alfred.shared.playlist.createStoredLocalPlaylist
import com.alfred.shared.state.GlobalYouTubeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

private const val TOP_SONGS = 50

/** Saves an artist's top songs as a playlist in the library, stored on this device. */
@Composable
fun SaveTopSongsButton(artistId: String, artistName: String, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var label by remember(artistId) { mutableStateOf("＋ Add top songs to library") }
    var busy by remember(artistId) { mutableStateOf(false) }
    ExtendedFloatingActionButton(
        modifier = modifier,
        onClick = {
            if (busy || label.startsWith("✓")) return@ExtendedFloatingActionButton
            busy = true
            label = "Saving…"
            scope.launch {
                try {
                    val songs = GlobalYouTubeRepository.instance.getArtistSongs(artistId).take(TOP_SONGS)
                    check(songs.isNotEmpty())
                    val database = KoinPlatform.getKoin().get<MusicDatabase>()
                    val playlist = createStoredLocalPlaylist(database, "$artistName · Top songs").getOrThrow()
                    appendPlaylistSongs(database, playlist.id, songs, null)
                    PlaylistChanges.notifyChanged(playlist.id)
                    label = "✓ Saved ${songs.size} songs to Library"
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    label = "Couldn't save. Tap to retry"
                } finally {
                    busy = false
                }
            }
        },
    ) { Text(label) }
}
