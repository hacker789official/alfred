package com.alfred.shared.youtube.playback

import com.metrolist.innertubex.extraction.TokenProvider
import com.metrolist.innertubex.extraction.potoken.WebViewTokenProvider
import com.alfred.shared.youtube.logging.AlfredInnerTubeLogger

@Suppress("FunctionName")
actual fun PlatformTokenProvider(): TokenProvider =
    WebViewTokenProvider(AndroidContextProvider.applicationContext, AlfredInnerTubeLogger, AlfredPoTokenService::class.java)
