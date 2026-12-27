/**
 * SimplyMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.simplymusic.desktop.di

import com.simplymusic.desktop.state.playback.PlayerState
import com.simplymusic.desktop.storage.DownloadManager
import com.simplymusic.desktop.storage.SongCacheManager
import com.simplymusic.desktop.storage.desktopSongOfflineAvailability
import com.simplymusic.desktop.utils.ComposeTrayManager
import com.simplymusic.desktop.youtube.DesktopPageBoundTokenRuntime
import com.metrolist.innertubex.extraction.TokenProvider
import com.simplymusic.shared.db.MusicDatabase
import com.simplymusic.shared.db.OfflineSongAvailability
import com.simplymusic.shared.db.daos.DatabaseDao
import com.simplymusic.shared.db.getDatabaseBuilder
import com.simplymusic.shared.utils.OsUtil
import com.simplymusic.shared.youtube.playback.DesktopTokenProvider
import com.simplymusic.shared.youtube.playback.LocalAudioSource
import org.koin.dsl.module

val composeStateModule =
    module {
        single<MusicDatabase> { getDatabaseBuilder().build() }
        single<LocalAudioSource> {
            LocalAudioSource { id, song ->
                DownloadManager.getLocalPlaybackResource(id, song) ?: SongCacheManager.getCachedPlaybackResource(id, song)
            }
        }
        single<DatabaseDao> { get<MusicDatabase>().dao() }
        single<OfflineSongAvailability> { desktopSongOfflineAvailability(get()) }
        single {
            // Outside Windows the token WebView lives in the main window, which composes nothing while a --minimized
            // launch keeps it hidden, so playback goes without PO tokens until the window is first shown.
            DesktopPageBoundTokenRuntime(isHostAvailable = { OsUtil.isWindows || !ComposeTrayManager.isHiddenAtStart })
        }
        single<TokenProvider> {
            DesktopTokenProvider(get<DesktopPageBoundTokenRuntime>()) {
                val queue = PlayerState.queue.snapshots.value
                queue.displayedItems
                    .asSequence()
                    .drop(queue.currentIndex + 1)
                    .take(2)
                    .map { it.id }
                    .toList()
            }
        }
    }
