package com.simplymusic.shared.youtube.playback

import com.metrolist.innertubex.extraction.TokenProvider
import com.metrolist.innertubex.extraction.potoken.WebViewTokenProvider
import com.simplymusic.shared.youtube.logging.SimplyMusicInnerTubeLogger

@Suppress("FunctionName")
actual fun PlatformTokenProvider(): TokenProvider =
    WebViewTokenProvider(AndroidContextProvider.applicationContext, SimplyMusicInnerTubeLogger, SimplyMusicPoTokenService::class.java)
