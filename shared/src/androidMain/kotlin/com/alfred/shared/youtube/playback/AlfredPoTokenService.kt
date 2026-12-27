package com.alfred.shared.youtube.playback

import com.metrolist.innertubex.InnerTubeLogger
import com.metrolist.innertubex.extraction.potoken.WebViewPoTokenService
import com.alfred.shared.network.HttpFailureLog
import com.alfred.shared.network.sharedHttpTransportHandlesFailures
import com.alfred.shared.network.sharedOkHttpClient
import com.alfred.shared.youtube.logging.AlfredInnerTubeLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/** Runs BotGuard in the `:potoken` process with the app's HTTP client and logs. */
class AlfredPoTokenService : WebViewPoTokenService() {
    override val logger: InnerTubeLogger get() = AlfredInnerTubeLogger

    override fun createHttpClient(): HttpClient =
        HttpClient(OkHttp) {
            engine { preconfigured = sharedOkHttpClient }
            install(HttpFailureLog) { transportHandledByEngine = sharedHttpTransportHandlesFailures }
        }
}
