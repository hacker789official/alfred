package com.simplymusic.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
