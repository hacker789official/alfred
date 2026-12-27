package com.alfred.shared.playback

import com.metrolist.innertubex.sabr.ExperimentalSabrApi
import com.metrolist.innertubex.sabr.SabrAudioStream
import com.metrolist.innertubex.sabr.SabrChunk
import com.metrolist.innertubex.sabr.SabrResponseDiagnostics
import com.alfred.shared.youtube.playback.PlaybackResource
import io.ktor.client.HttpClient
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Max time to wait for the next SABR chunk before treating the download as stalled. */
internal const val SABR_CHUNK_STALL_TIMEOUT_MS = 30_000L

/**
 * Collects [upstream], failing with [IncompleteAudioDownloadException] if no element
 * arrives within [timeoutMs]. A SABR stream can stall without completing its Flow
 * (no chunk, no error); without this bound the download freezes forever at a partial
 * percentage instead of failing and retrying.
 */
internal suspend fun <T> Flow<T>.collectWithStallTimeout(
    timeoutMs: Long,
    stallMessage: () -> String,
    action: suspend (T) -> Unit,
) = coroutineScope {
    val channel = Channel<T>(Channel.UNLIMITED)
    val producer =
        launch {
            try {
                collect { channel.trySend(it) }
                channel.close()
            } catch (t: kotlinx.coroutines.CancellationException) {
                channel.cancel(t)
                throw t
            } catch (t: Throwable) {
                channel.close(t)
            }
        }
    try {
        while (true) {
            val result =
                try {
                    withTimeout(timeoutMs) { channel.receiveCatching() }
                } catch (timeout: TimeoutCancellationException) {
                    throw IncompleteAudioDownloadException(stallMessage())
                }
            if (result.isClosed) {
                result.exceptionOrNull()?.let { throw it }
                break
            }
            action(result.getOrThrow())
            currentCoroutineContext().ensureActive()
        }
    } finally {
        producer.cancel()
    }
}

@OptIn(ExperimentalSabrApi::class)
internal suspend fun fetchSabrAudio(
    client: HttpClient,
    resource: PlaybackResource,
    maxBytes: Long,
    onResponse: ((SabrResponseDiagnostics) -> Unit)? = null,
    write: suspend (Long, ByteArray, Int) -> Unit,
): Long {
    val bootstrap = requireNotNull(resource.sabrBootstrap)
    return withTimeoutOrNull(IOS_SABR_PREPARATION_TIMEOUT_MS) {
        collectSabrAudio(
            SabrAudioStream(
                client,
                bootstrap,
                maxRequestsWithoutProgress = 2,
                tokenSupplier = resource.sabrTokenSupplier,
                onResponse = onResponse,
            ).chunks(),
            bootstrap.contentLengthBytes ?: resource.contentLengthBytes,
            maxBytes,
            expectedDurationMs = bootstrap.durationMs,
            write = write,
        )
    } ?: throw IncompleteAudioDownloadException("SABR audio preparation timed out")
}

internal suspend fun collectSabrAudio(
    chunks: Flow<SabrChunk>,
    contentLength: Long?,
    maxBytes: Long,
    expectedDurationMs: Long? = null,
    awaitReady: suspend () -> Unit = {},
    onProgress: (Long, Long?) -> Unit = { _, _ -> },
    write: suspend (Long, ByteArray, Int) -> Unit,
): Long {
    if (contentLength != null && contentLength !in 1..maxBytes) {
        throw IncompleteAudioDownloadException("Invalid SABR audio size")
    }
    var written = 0L
    var endMs = 0L
    chunks.collectWithStallTimeout(
        SABR_CHUNK_STALL_TIMEOUT_MS,
        { "SABR audio stalled: no chunk received within ${SABR_CHUNK_STALL_TIMEOUT_MS}ms at $written bytes" },
    ) { chunk ->
        currentCoroutineContext().ensureActive()
        awaitReady()
        if (chunk.startRange != written || chunk.endRangeExclusive > minOf(contentLength ?: maxBytes, maxBytes)) {
            throw IncompleteAudioDownloadException("SABR audio has an invalid byte range")
        }
        write(written, chunk.data, chunk.data.size)
        written = chunk.endRangeExclusive
        val start = chunk.startMs
        val duration = chunk.durationMs
        if (start != null && duration != null && start >= 0 && duration >= 0 && start <= Long.MAX_VALUE - duration) {
            endMs = maxOf(endMs, start + duration)
        }
        onProgress(written, contentLength)
    }
    currentCoroutineContext().ensureActive()
    awaitReady()
    if (written < 1024L || (contentLength != null && written != contentLength) ||
        (
            expectedDurationMs != null && (
                expectedDurationMs <= 0 || abs(
                    endMs - expectedDurationMs,
                ) > maxOf(2000L, expectedDurationMs / 100)
            )
        )
    ) {
        throw IncompleteAudioDownloadException("SABR audio ended before the complete track was downloaded")
    }
    return written
}
