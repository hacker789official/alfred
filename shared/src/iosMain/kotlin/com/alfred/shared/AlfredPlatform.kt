package com.alfred.shared

import com.alfred.shared.api.artwork.AnimatedArtworkService
import com.alfred.shared.api.lastfm.LastFM
import com.alfred.shared.auth.AuthManager
import com.alfred.shared.backup.IosBackupRestoreManager
import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.db.daos.DatabaseDao
import com.alfred.shared.db.getDatabaseBuilder
import com.alfred.shared.discord.DiscordRpcManager
import com.alfred.shared.playback.MusicPlayer
import com.alfred.shared.repository.LyricsRepository
import com.alfred.shared.scrobble.ScrobbleSessions
import com.alfred.shared.settings.BlockedContent
import com.alfred.shared.settings.Settings
import com.alfred.shared.settings.recoverIosCredentials
import com.alfred.shared.state.GlobalYouTube
import com.alfred.shared.state.SongLikeState
import com.alfred.shared.state.coreModule
import com.alfred.shared.youtube.di.sharedModule
import com.alfred.shared.youtube.playback.StreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationProtectedDataDidBecomeAvailable

object AlfredPlatform {
    private var isInitialized = false

    fun initialize() {
        if (isInitialized) return
        IosBackupRestoreManager().recoverInterruptedRestore()
        isInitialized = true
        startKoin {
            modules(
                coreModule,
                sharedModule,
                module {
                    single<MusicDatabase> { getDatabaseBuilder(null).build() }
                    single<DatabaseDao> { get<MusicDatabase>().dao() }
                    single { AnimatedArtworkService(GlobalYouTube.client) }
                    single { MusicPlayer(animatedArtworkService = get()) }
                },
            )
        }

        LastFM.initialize(
            apiKey = BuildConfig.LASTFM_API_KEY,
            secret = BuildConfig.LASTFM_SECRET,
        )
        LastFM.sessionKey = Settings.shared.lastFmSession.ifBlank { null }
        ScrobbleSessions.restorePersistedAccounts()

        AuthManager().restorePersistedSession()
        observeCredentialRecovery()

        val startupScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        startupScope.launch {
            BlockedContent.refreshAiSlopBlocklist()
        }
        startupScope.launch {
            val _ =
                runCatching {
                    KoinPlatform.getKoin().get<StreamResolver>().prewarm()
                }
        }
    }

    private fun observeCredentialRecovery() {
        val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        listOf(UIApplicationProtectedDataDidBecomeAvailable, UIApplicationDidBecomeActiveNotification).forEach { name ->
            NSNotificationCenter.defaultCenter.addObserverForName(name, null, NSOperationQueue.mainQueue) {
                if (recoverIosCredentials()) {
                    scope.launch {
                        refreshRestoredSettings()
                        AuthManager().restoreSession()
                    }
                }
            }
        }
    }

    suspend fun reopenDatabaseAfterRestore(): MusicDatabase {
        val koin = KoinPlatform.getKoin()
        val database = getDatabaseBuilder(null).build()
        koin.declare(database)
        koin.declare(database.dao())
        koin.declare(MusicPlayer(animatedArtworkService = koin.get()))
        koin.declare(
            LyricsRepository(
                lyricsClient = koin.get(),
                lyricsTranslationClient = koin.get(),
                databaseDao = database.dao(),
                youtubeLyricsApi = koin.get(),
                aiModelCatalog = koin.get(),
            ),
        )
        refreshRestoredSettings()
        return database
    }

    suspend fun refreshRestoredSettings() {
        DiscordRpcManager.reloadAfterRestore(GlobalYouTube.client)
        AuthManager().restorePersistedSession()
        ScrobbleSessions.restorePersistedAccounts()
        SongLikeState.refreshFromSettings()
    }
}
