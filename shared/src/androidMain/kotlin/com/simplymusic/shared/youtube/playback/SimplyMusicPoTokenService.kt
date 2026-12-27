package com.simplymusic.shared.youtube.playback

import com.metrolist.innertubex.InnerTubeLogger
import com.metrolist.innertubex.extraction.potoken.WebViewPoTokenService
import com.simplymusic.shared.network.HttpFailureLog
import com.simplymusic.shared.network.sharedHttpTransportHandlesFailures
import com.simplymusic.shared.network.sharedOkHttpClient
import com.simplymusic.shared.youtube.logging.SimplyMusicInnerTubeLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/** Runs BotGuard in the `:potoken` process with the app's HTTP client and logs. */
class SimplyMusicPoTokenService : WebViewPoTokenService() {
    override val logger: InnerTubeLogger get() = SimplyMusicInnerTubeLogger

    override fun createHttpClient(): HttpClient =
        HttpClient(OkHttp) {
            engine { preconfigured = sharedOkHttpClient }
            install(HttpFailureLog) { transportHandledByEngine = sharedHttpTransportHandlesFailures }
        }
}
