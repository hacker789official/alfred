package com.simplymusic.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
