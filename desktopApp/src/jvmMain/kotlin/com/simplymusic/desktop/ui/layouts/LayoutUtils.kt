/**
 * SimplyMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.simplymusic.desktop.ui.layouts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.simplymusic.desktop.state.app.AppState
import com.simplymusic.desktop.state.app.UiState
import com.simplymusic.desktop.state.content.ArtistState
import com.simplymusic.desktop.state.content.BrowseState
import com.simplymusic.desktop.state.content.HomeState
import com.simplymusic.desktop.state.content.LibraryContentState
import com.simplymusic.desktop.state.content.LibraryState
import com.simplymusic.desktop.state.content.PlaylistAlbumState
import com.simplymusic.desktop.state.content.PodcastState
import com.simplymusic.desktop.state.content.SearchState
import com.simplymusic.desktop.state.playback.PlayerState
import com.simplymusic.shared.generated.resources.Res
import com.simplymusic.shared.generated.resources.app_name
import com.simplymusic.shared.generated.resources.browse
import com.simplymusic.shared.generated.resources.cached_playlist
import com.simplymusic.shared.generated.resources.downloaded
import com.simplymusic.shared.generated.resources.filter_library
import com.simplymusic.shared.generated.resources.history
import com.simplymusic.shared.generated.resources.home
import com.simplymusic.shared.generated.resources.listen_together
import com.simplymusic.shared.generated.resources.podcast
import com.simplymusic.shared.generated.resources.statistics
import com.simplymusic.shared.generated.resources.top_playlist_title
import com.simplymusic.shared.generated.resources.uploaded_playlist_name
import com.simplymusic.shared.settings.NavItem
import com.simplymusic.shared.settings.NavigationId
import com.simplymusic.shared.settings.Settings
import com.simplymusic.shared.state.SongLikeState
import com.simplymusic.shared.ui.navigation.Screen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

object LayoutUtils {
    /** Pages that load inside the composition key their load on this, so a refresh keeps their filters and scroll position. */
    var contentRefreshKey by mutableIntStateOf(0)
        private set

    /** Returns the action that reloads [route], or null when the page has nothing to fetch. */
    fun refreshAction(route: Screen): (() -> Unit)? =
        when (route) {
            Screen.Home -> {
                HomeState::refresh
            }

            Screen.Library -> {
                { LibraryContentState.fetchLibraryData(force = true) }
            }

            Screen.History,
            Screen.Statistics,
            -> {
                { contentRefreshKey++ }
            }

            Screen.Search -> {
                if (SearchState.uiState.isQuerySubmitted) ::refreshSearch else null
            }

            is Screen.Artist -> {
                { ArtistState.fetchArtistData(route.id, addToHistory = false) }
            }

            is Screen.AboutArtist -> {
                {
                    ArtistState.fetchArtistData(route.id, addToHistory = false)
                    contentRefreshKey++
                }
            }

            is Screen.Playlist -> {
                if (PlaylistAlbumState.isPlaylistReordering) {
                    null
                } else {
                    { PlaylistAlbumState.fetchPlaylistData(route.id, route.thumbnailHint, addToHistory = false, forceRefresh = true) }
                }
            }

            is Screen.Album -> {
                { PlaylistAlbumState.fetchAlbumData(route.id, addToHistory = false) }
            }

            is Screen.Browse -> {
                {
                    BrowseState.fetchBrowseData(
                        route.browseId,
                        route.params,
                        route.title,
                        addToHistory = false,
                        artistId = route.artistId,
                    )
                }
            }

            is Screen.HomeSection -> {
                // Only an endpoint returns a fresh first page. A continuation extends the items already taken from Home.
                val section = route.section
                if (section?.browseId != null && section.continuation == null) ({ contentRefreshKey++ }) else null
            }

            is Screen.Podcast -> {
                { PodcastState.fetch(route.id, addToHistory = false) }
            }

            is Screen.AutoPlaylist -> {
                refreshAutoPlaylistAction(route.type)
            }

            else -> {
                null
            }
        }

    private fun refreshAutoPlaylistAction(type: String): (() -> Unit)? =
        when (type) {
            LayoutConstants.PlaylistTypes.LIKED -> {
                {
                    AppState.scope.launch { SongLikeState.refreshLikesFromRemote() }
                }
            }

            LayoutConstants.PlaylistTypes.UPLOADED -> {
                { contentRefreshKey++ }
            }

            LayoutConstants.PlaylistTypes.TOP100 -> {
                {
                    PlayerState.refreshHistory()
                }
            }

            // Downloaded and cached songs already follow the files on disk.
            else -> {
                null
            }
        }

    private fun refreshSearch() {
        val filter = SearchState.selectedSearchFilter
        if (filter != null) SearchState.updateSearchFilter(filter) else SearchState.search(SearchState.currentSearchQuery)
    }

    /** Whether [route] is loading. Pages that load inside the composition show their own progress. */
    @Composable
    fun isPageLoading(route: Screen): Boolean =
        when (route) {
            Screen.Home -> {
                HomeState.isHomeLoading
            }

            Screen.Library -> {
                LibraryContentState.isLibraryLoading
            }

            Screen.Search -> {
                SearchState.uiState.isSearching
            }

            is Screen.Artist, is Screen.AboutArtist -> {
                ArtistState.isArtistLoading
            }

            is Screen.Playlist -> {
                PlaylistAlbumState.isPlaylistLoading
            }

            is Screen.Album -> {
                PlaylistAlbumState.isAlbumLoading
            }

            is Screen.Browse -> {
                BrowseState.isBrowseLoading
            }

            is Screen.Podcast -> {
                PodcastState.isLoading && PodcastState.page == null
            }

            is Screen.AutoPlaylist -> {
                route.type == LayoutConstants.PlaylistTypes.LIKED && SongLikeState.isRefreshing.collectAsState().value
            }

            else -> {
                false
            }
        }

    @Composable
    fun rememberVisibleNavItems(): State<List<NavItem>> =
        remember {
            derivedStateOf {
                LibraryState.sidebarNavItems.filter {
                    it.visible && (it.id != NavigationId.LISTEN_TOGETHER || Settings.shared.listenTogetherEnabled)
                }
            }
        }

    @Composable
    fun rememberCurrentTitle(
        route: Screen,
        visibleItems: List<NavItem>,
        selectedNavIndex: Int,
    ): State<String> {
        val appName = stringResource(Res.string.app_name)
        val browse = stringResource(Res.string.browse)
        val podcast = stringResource(Res.string.podcast)
        val navigationTitle =
            when (visibleItems.getOrNull(selectedNavIndex)?.id) {
                NavigationId.HOME -> stringResource(Res.string.home)
                NavigationId.LIBRARY -> stringResource(Res.string.filter_library)
                NavigationId.HISTORY -> stringResource(Res.string.history)
                NavigationId.STATISTICS -> stringResource(Res.string.statistics)
                NavigationId.LISTEN_TOGETHER -> stringResource(Res.string.listen_together)
                else -> appName
            }
        val autoPlaylistTitle =
            when ((route as? Screen.AutoPlaylist)?.type) {
                LayoutConstants.PlaylistTypes.TOP100 -> stringResource(Res.string.top_playlist_title)
                LayoutConstants.PlaylistTypes.DOWNLOADED -> stringResource(Res.string.downloaded)
                LayoutConstants.PlaylistTypes.CACHED -> stringResource(Res.string.cached_playlist)
                LayoutConstants.PlaylistTypes.UPLOADED -> stringResource(Res.string.uploaded_playlist_name)
                else -> null
            }
        return remember(
            route,
            PodcastState.page,
            BrowseState.selectedBrowseTitle,
            navigationTitle,
            appName,
            browse,
            podcast,
            autoPlaylistTitle,
        ) {
            derivedStateOf {
                when (route) {
                    is Screen.Podcast -> PodcastState.page?.podcast?.title ?: podcast
                    is Screen.Browse -> BrowseState.selectedBrowseTitle ?: route.title ?: browse
                    is Screen.HomeSection -> route.title
                    is Screen.AutoPlaylist -> autoPlaylistTitle ?: navigationTitle
                    else -> navigationTitle
                }
            }
        }
    }

    fun syncContentState(route: Screen) {
        PlayerState.exitExpanded()
        UiState.showSignIn = false
        UiState.showSwitchChannel = false
        UiState.showSettings = false

        when (route) {
            is Screen.Artist -> {
                if (ArtistState.loadedArtistId == route.id) {
                    ArtistState.selectedArtistId = route.id
                } else if (ArtistState.selectedArtistId != route.id) {
                    ArtistState.fetchArtistData(route.id, addToHistory = false)
                }
            }

            is Screen.AboutArtist -> {
                if (ArtistState.loadedArtistId == route.id) {
                    ArtistState.selectedArtistId = route.id
                } else if (ArtistState.selectedArtistId != route.id) {
                    ArtistState.fetchArtistData(route.id, addToHistory = false)
                }
            }

            is Screen.Playlist -> {
                if (PlaylistAlbumState.selectedPlaylistId != route.id) {
                    PlaylistAlbumState.fetchPlaylistData(route.id, route.thumbnailHint, addToHistory = false)
                }
            }

            is Screen.Album -> {
                if (!PlaylistAlbumState.restoreAlbum(route.id) && PlaylistAlbumState.selectedAlbumId != route.id) {
                    PlaylistAlbumState.fetchAlbumData(route.id, addToHistory = false)
                }
            }

            is Screen.Browse -> {
                if (
                    BrowseState.selectedBrowseId != route.browseId ||
                    BrowseState.selectedBrowseParams != route.params ||
                    BrowseState.selectedArtistId != route.artistId
                ) {
                    BrowseState.fetchBrowseData(route.browseId, route.params, route.title, addToHistory = false, artistId = route.artistId)
                }
            }

            is Screen.Podcast -> {
                if (PodcastState.selectedPodcastId != route.id) PodcastState.fetch(route.id, addToHistory = false)
            }

            is Screen.AutoPlaylist -> {
                clearContentSelection(clearSearch = false)
                PlaylistAlbumState.selectedLocalPlaylist = route.type
            }

            Screen.Search -> {
                clearContentSelection(clearSearch = false)
            }

            Screen.Home,
            Screen.Library,
            Screen.History,
            Screen.Statistics,
            Screen.ListenTogether,
            -> {
                clearContentSelection(clearSearch = true)
            }

            else -> {
                return
            }
        }
    }

    private fun clearContentSelection(clearSearch: Boolean) {
        PlaylistAlbumState.selectedLocalPlaylist = null
        ArtistState.selectedArtistId = null
        PlaylistAlbumState.selectedPlaylistId = null
        PlaylistAlbumState.selectedPlaylistIdSetter = null
        PlaylistAlbumState.selectedAlbumId = null
        PlaylistAlbumState.selectedAlbumIdSetter = null
        BrowseState.clear()
        PodcastState.clear()
        if (clearSearch) SearchState.reset()
    }
}
