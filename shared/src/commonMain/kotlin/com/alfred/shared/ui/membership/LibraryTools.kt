@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.alfred.shared.ui.membership

import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.db.entities.EventWithSong
import com.alfred.shared.db.entities.PlaylistSongMap
import com.alfred.shared.model.SongItem
import com.alfred.shared.playlist.PlaylistChanges
import com.alfred.shared.playlist.appendPlaylistSongs
import com.alfred.shared.playlist.createStoredLocalPlaylist
import com.alfred.shared.state.GlobalYouTubeRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.mp.KoinPlatform

internal class Insights(
    val streakDays: Int,
    val todayMinutes: Long,
    val yearMinutes: Long,
    val topArtists: List<Pair<String, Long>>,
    val topSong: String?,
)

private fun database() = KoinPlatform.getKoin().get<MusicDatabase>()

private fun now() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

private suspend fun history(): List<EventWithSong> = database().dao().events().first()

internal suspend fun insights(): Insights {
    val events = history()
    val today = now().date
    val days = events.mapTo(hashSetOf()) { it.event.timestamp.date.toEpochDays().toLong() }
    var day = today.toEpochDays().toLong()
    if (day !in days) day--
    var streak = 0
    while (day in days) {
        streak++
        day--
    }
    val year = events.filter { today.toEpochDays().toLong() - it.event.timestamp.date.toEpochDays().toLong() < 365 }
    fun minutes(list: List<EventWithSong>) = list.sumOf { it.event.playTime } / 60_000
    return Insights(
        streakDays = streak,
        todayMinutes = minutes(events.filter { it.event.timestamp.date == today }),
        yearMinutes = minutes(year),
        topArtists =
            year.groupBy { it.songs.firstOrNull()?.artists?.firstOrNull()?.name ?: "Unknown" }
                .map { (name, list) -> name to minutes(list) }
                .sortedByDescending { it.second }
                .take(5),
        topSong = year.mapNotNull { it.songs.firstOrNull()?.song?.title }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key,
    )
}

/** Saves the most played songs; with hours set, only plays from that part of the day count. */
internal suspend fun saveMix(name: String, hours: IntRange? = null): String {
    val ids =
        history()
            .filter { hours == null || it.event.timestamp.hour in hours }
            .filter { it.songs.isNotEmpty() }
            .groupingBy { it.event.songId }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(40)
            .map { it.key }
    if (ids.isEmpty()) return "Play a few songs first, then try again."
    val database = database()
    val playlist = createStoredLocalPlaylist(database, name).getOrThrow()
    ids.forEachIndexed { index, id ->
        database.dao().insert(PlaylistSongMap(playlistId = playlist.id, songId = id, position = index))
    }
    PlaylistChanges.notifyChanged(playlist.id)
    return "Saved \"$name\" with ${ids.size} songs."
}

/** Removes repeats inside each of your own local playlists. Synced playlists are left alone. */
internal suspend fun removeDuplicates(): String {
    val dao = database().dao()
    var removed = 0
    dao.playlistsByNameAsc().first()
        .filter { it.playlist.isEditable && it.playlist.browseId == null }
        .forEach { playlist ->
            val seen = hashSetOf<String>()
            dao.playlistSongs(playlist.playlist.id).first().forEach {
                if (!seen.add(it.map.songId)) {
                    dao.delete(it.map)
                    removed++
                }
            }
            PlaylistChanges.notifyChanged(playlist.playlist.id)
        }
    return if (removed == 0) "No duplicates found." else "Removed $removed duplicates."
}

internal suspend fun importLink(link: String): String {
    val id = Regex("[?&]list=([A-Za-z0-9_-]+)").find(link)?.groupValues?.get(1)
        ?: return "Paste a playlist link that contains list=."
    val songs =
        GlobalYouTubeRepository.instance.getPlaylist(id).values.flatten()
            .filterIsInstance<SongItem>()
            .distinctBy { it.id }
    if (songs.isEmpty()) return "Couldn't read that playlist."
    val database = database()
    val playlist = createStoredLocalPlaylist(database, "Imported playlist").getOrThrow()
    appendPlaylistSongs(database, playlist.id, songs, null)
    PlaylistChanges.notifyChanged(playlist.id)
    return "Imported ${songs.size} songs."
}
