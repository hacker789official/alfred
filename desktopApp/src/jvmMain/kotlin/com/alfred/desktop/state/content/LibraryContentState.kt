package com.alfred.desktop.state.content

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alfred.desktop.state.app.AppState
import com.alfred.desktop.storage.DownloadManager
import com.alfred.desktop.storage.DownloadState
import com.alfred.shared.db.MusicDatabase
import com.alfred.shared.db.entities.PlaylistEntity
import com.alfred.shared.model.AlbumItem
import com.alfred.shared.model.PlaylistItem
import com.alfred.shared.model.SongItem
import com.alfred.shared.model.YTItem
import com.alfred.shared.playlist.createStoredLocalPlaylist
import com.alfred.shared.playlist.deleteStoredPlaylist
import com.alfred.shared.playlist.renameStoredPlaylist
import com.alfred.shared.state.GlobalYouTubeRepository
import com.alfred.shared.viewmodels.LibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext
import kotlin.time.Duration.Companion.seconds

private val CREATE_PLAYLIST_TIMEOUT = 60.seconds

object LibraryContentState {
    private val database: MusicDatabase by lazy { GlobalContext.get().get() }
    private val libraryViewModel =
        LibraryViewModel(
            AppState.scope,
            database,
            DownloadManager.downloadStates.map { states -> states.filterValues { it == DownloadState.DOWNLOADED }.keys },
            downloadedSongDates =
                combine(DownloadManager.downloadedFiles, DownloadManager.downloadStates) { files, states ->
                    files.filter { states[it.songId] == DownloadState.DOWNLOADED }.associate { it.songId to it.downloadDate }
                },
        )
    var libraryItems by mutableStateOf<List<YTItem>>(emptyList())
        private set
    var libraryAlbums by mutableStateOf<List<AlbumItem>>(emptyList())
        private set
    var downloadedSongs by mutableStateOf<List<SongItem>>(emptyList())
        private set
    var downloadedAlbums by mutableStateOf<List<AlbumItem>>(emptyList())
        private set
    var downloadedCollectionSongIds by mutableStateOf<Map<String, List<String>>>(emptyMap())
        private set
    var libraryError by mutableStateOf(false)
        private set
    var isLibraryLoading by mutableStateOf(true)
        private set
    var contentMatchedSongs by mutableStateOf<List<SongItem>>(emptyList())
        private set
    private val playlistRenameRequests = PlaylistRenameRequests()

    init {
        AppState.scope.launch {
            libraryViewModel.uiState.collect { state ->
                libraryItems = state.items
                libraryAlbums = state.albums
                downloadedSongs = state.downloadedSongs
                downloadedAlbums = state.downloadedAlbums
                downloadedCollectionSongIds = state.downloadedCollectionSongIds
                isLibraryLoading = state.isLoading || state.isRefreshing
                libraryError = state.error
            }
        }
        AppState.scope.launch {
            libraryViewModel.contentMatchedSongs.collect { contentMatchedSongs = it }
        }
    }

    val contentSearchHasMore = libraryViewModel.contentSearchHasMore
    val presentation = libraryViewModel.presentation

    fun setActive(active: Boolean) {
        libraryViewModel.setActive(active)
    }

    fun loadMoreContentMatches() = libraryViewModel.loadMoreContentMatches()

    fun setSearchDescending(descending: Boolean) = libraryViewModel.setSearchDescending(descending)

    fun updateLibrarySearchQuery(query: String) {
        libraryViewModel.setSearchQuery(query)
    }

    fun fetchLibraryData(force: Boolean = false) {
        libraryViewModel.refresh(force)
    }

    fun createPlaylist(
        name: String,
        onResult: (Result<String>) -> Unit,
    ) {
        AppState.scope.launch {
            val local = !GlobalYouTubeRepository.instance.canManagePlaylists()
            val result =
                withTimeoutOrNull(CREATE_PLAYLIST_TIMEOUT) {
                    withContext(Dispatchers.IO) {
                        if (local) {
                            createStoredLocalPlaylist(database, name).map { it.id }
                        } else {
                            GlobalYouTubeRepository.instance.createPlaylist(name)
                        }
                    }
                } ?: Result.failure(IllegalStateException("Creating the playlist timed out"))
            result.onSuccess { playlistId ->
                if (!local) {
                    withContext(Dispatchers.IO) {
                        database.dao().insert(
                            PlaylistEntity(
                                name = name.trim(),
                                browseId = playlistId.removePrefix("VL"),
                                isEditable = true,
                                isAutoSync = true,
                            ),
                        )
                    }
                }
                fetchLibraryData(force = true)
            }
            onResult(result)
        }
    }

    fun renamePlaylist(
        playlist: PlaylistItem,
        name: String,
        onResult: (Result<Unit>) -> Unit,
    ) {
        AppState.scope.launch {
            val result =
                playlistRenameRequests.save(playlist.id) {
                    withContext(Dispatchers.IO) {
                        renameStoredPlaylist(database, GlobalYouTubeRepository.instance, playlist.id, name)
                    }
                }
            onResult(result)
            if (result.isSuccess) fetchLibraryData(force = true)
        }
    }

    fun deletePlaylist(
        playlist: PlaylistItem,
        onResult: (Result<Unit>) -> Unit,
    ) = AppState.scope.launch {
        val result =
            withContext(Dispatchers.IO) {
                deleteStoredPlaylist(database, GlobalYouTubeRepository.instance, playlist.id)
            }
        if (result.isSuccess) {
            libraryViewModel.onPlaylistDeleted(playlist.id)
            fetchLibraryData(force = true)
        }
        onResult(result)
    }
}
