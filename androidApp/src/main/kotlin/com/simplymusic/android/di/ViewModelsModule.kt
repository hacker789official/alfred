package com.simplymusic.android.di

import android.app.Application
import com.simplymusic.android.R
import com.simplymusic.android.data.PlayHistoryRepository
import com.simplymusic.android.playback.AndroidPlayerPlatformServices
import com.simplymusic.android.playback.PlayerConnection
import com.simplymusic.android.viewmodels.AboutArtistViewModel
import com.simplymusic.android.viewmodels.AlbumViewModel
import com.simplymusic.android.viewmodels.ArtistViewModel
import com.simplymusic.android.viewmodels.BrowseViewModel
import com.simplymusic.android.viewmodels.HistoryViewModel
import com.simplymusic.android.viewmodels.HomeViewModel
import com.simplymusic.android.viewmodels.LibraryViewModel
import com.simplymusic.android.viewmodels.PlaybackViewModel
import com.simplymusic.android.viewmodels.PlaylistViewModel
import com.simplymusic.android.viewmodels.SearchViewModel
import com.simplymusic.android.viewmodels.StatsViewModel
import com.simplymusic.shared.api.artwork.AnimatedArtworkService
import com.simplymusic.shared.api.artwork.DirectCanvasProvider
import com.simplymusic.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelsModule =
    module {
        singleOf(::PlayHistoryRepository)

        viewModel { StatsViewModel(get<PlayHistoryRepository>()) }

        viewModel { params ->
            AlbumViewModel(
                params.getOrNull(),
                get(),
                get(),
                get<CoroutineScope>(),
            )
        }

        singleOf(::AnimatedArtworkService)

        viewModel { params ->
            BrowseViewModel(params[0], params[1], params[2], params[3])
        }

        viewModel { params ->
            ArtistViewModel(params.getOrNull(), get(), get(), get<CoroutineScope>())
        }

        viewModel { (id: String, name: String) -> AboutArtistViewModel(id, name) }

        viewModel {
            PlaybackViewModel(
                androidContext().applicationContext as Application,
                get(),
                get(),
            )
        }

        viewModel { HistoryViewModel(get<PlayHistoryRepository>(), get<CoroutineScope>()) }
        viewModelOf(::LibraryViewModel)
        viewModel {
            HomeViewModel(
                database = get(),
                likedSongsName = androidContext().getString(R.string.liked_songs),
            )
        }
        viewModelOf(::SearchViewModel)
        single { DirectCanvasProvider(get()) }

        viewModel { params ->
            PlaylistViewModel(
                params.getOrNull(),
                get(),
                get<CoroutineScope>(),
                thumbnailHint = params[1],
            )
        }

        single {
            PlayerViewModel(
                playerConnection = get<PlayerConnection>(),
                imageLoader = get(),
                platformContext = androidContext().applicationContext,
                platform = AndroidPlayerPlatformServices(androidContext().applicationContext, get(), get()),
                lyricsRepository = get(),
                animatedArtworkService = get(),
                musicVideoResolver = get(),
                viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            )
        }
    }
