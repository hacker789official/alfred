package com.alfred.shared.playback

import com.alfred.shared.model.SongItem

const val QUEUE_SOURCE_ADDED_MANUALLY = "alfred:queue-source:added-manually"
const val QUEUE_SOURCE_AUTO_MIX = "alfred:queue-source:auto-mix"
const val QUEUE_SOURCE_RECOMMENDED = "alfred:queue-source:recommended"

fun String?.isRecommendedQueueSource(): Boolean = this == QUEUE_SOURCE_RECOMMENDED || this == "Recommended"

fun String?.isAutoMixQueueSource(): Boolean = this == QUEUE_SOURCE_AUTO_MIX

fun String?.isRecommendationGeneratedQueueSource(): Boolean = isRecommendedQueueSource() || isAutoMixQueueSource()

fun SongItem.asManuallyAddedQueueItem(): SongItem =
    copy(
        queueSourceTitle =
            queueSourceTitle
                ?.takeUnless(String::isRecommendationGeneratedQueueSource)
                ?: QUEUE_SOURCE_ADDED_MANUALLY,
    )

private fun String?.queuePlaylistId(): String? = this?.removePrefix("VL")?.takeIf(String::isNotBlank)

fun SongItem.fromPlaylist(playlistId: String?): SongItem = playlistId.queuePlaylistId()?.let { copy(queuePlaylistId = it) } ?: this

fun List<SongItem>.fromPlaylist(playlistId: String?): List<SongItem> {
    val id = playlistId.queuePlaylistId() ?: return this
    return map { it.copy(queuePlaylistId = id) }
}
