package com.simplymusic.shared

import com.simplymusic.shared.api.artwork.AnimatedArtworkService
import com.simplymusic.shared.api.lastfm.LastFM
import com.simplymusic.shared.auth.AuthManager
import com.simplymusic.shared.backup.IosBackupRestoreManager
import com.simplymusic.shared.db.MusicDatabase
import com.simplymusic.shared.db.daos.DatabaseDao
import com.simplymusic.shared.db.getDatabaseBuilder
import com.simplymusic.shared.discord.DiscordRpcManager
import com.simplymusic.shared.playback.MusicPlayer
import com.simplymusic.shared.repository.LyricsRepository
import com.simplymusic.shared.scrobble.ScrobbleSessions
import com.simplymusic.shared.settings.BlockedContent
import com.simplymusic.shared.settings.Settings
import com.simplymusic.shared.settings.recoverIosCredentials
import com.simplymusic.shared.state.GlobalYouTube
import com.simplymusic.shared.state.SongLikeState
import com.simplymusic.shared.state.coreModule
import com.simplymusic.shared.youtube.di.sharedModule
import com.simplymusic.shared.youtube.playback.StreamResolver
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

object SimplyMusicPlatform {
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
