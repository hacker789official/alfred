package com.simplymusic.shared.settings

import com.simplymusic.shared.model.CollectionSort
import com.simplymusic.shared.model.PlaylistSongSort
import com.simplymusic.shared.model.SortDirection
import kotlinx.serialization.Serializable

@Serializable
data class SavedPlaylistSongSorting(
    val sort: PlaylistSongSort,
    val direction: SortDirection,
)

@Serializable
data class SavedPlaylistCollectionSorting(
    val sort: CollectionSort,
    val direction: SortDirection,
)
