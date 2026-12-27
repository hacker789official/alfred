package com.alfred.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
