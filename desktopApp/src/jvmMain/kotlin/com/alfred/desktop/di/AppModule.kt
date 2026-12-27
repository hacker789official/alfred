/**
 * Alfred Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.alfred.desktop.di

import com.alfred.desktop.state.playback.PlayerState
import com.alfred.desktop.storage.DownloadManager
import com.alfred.desktop.storage.SongCacheManager
import com.alfred.desktop.storage.desktopSongOfflineAvailability
import com.alfred.desktop.utils.ComposeTrayManager
import com.alfred.desktop.youtube.DesktopPageBoundTokenRuntime
import com.metrolist.innertubex.extraction.TokenProvider
import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.db.OfflineSongAvailability
import com.alfred.shared.db.daos.DatabaseDao
import com.alfred.shared.db.getDatabaseBuilder
import com.alfred.shared.utils.OsUtil
import com.alfred.shared.youtube.playback.DesktopTokenProvider
import com.alfred.shared.youtube.playback.LocalAudioSource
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
