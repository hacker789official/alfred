package com.alfred.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
