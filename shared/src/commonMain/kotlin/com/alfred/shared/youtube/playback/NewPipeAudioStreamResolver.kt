package com.alfred.shared.youtube.playback

import com.yushosei.newpipe.extractor.NewPipe
import com.yushosei.newpipe.extractor.ServiceList
import com.yushosei.newpipe.extractor.stream.AudioStream
import com.yushosei.newpipe.util.DefaultDownloaderImpl
import com.yushosei.newpipe.util.ExtractorHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant

/** A secondary extractor that returns a direct audio resource for an 11-character YouTube video ID. */
fun interface SecondaryAudioStreamResolver {
    suspend fun resolve(videoId: String): PlaybackResource?
}

/** Errors retain the extractor name and reason for the playback dialog and technical event log. */
class NewPipeStreamResolutionException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

class NewPipeAudioStreamResolver : SecondaryAudioStreamResolver {
    override suspend fun resolve(videoId: String): PlaybackResource? {
        if (!YOUTUBE_VIDEO_ID.matches(videoId)) {
            throw NewPipeStreamResolutionException("NewPipe fallback received an invalid YouTube video ID.")
        }

        return try {
            NewPipeRuntime.ensureInitialized()
            val watchUrl = "https://www.youtube.com/watch?v=$videoId"
            val info = ExtractorHelper.getStreamInfo(ServiceList.YouTube.serviceId, watchUrl, forceLoad = true)
            val stream =
                info.audioStreams
                    .asSequence()
                    .filter { audio ->
                        audio.isUrl() && audio.content.startsWith("https://", ignoreCase = true) &&
                            audio.format?.mimeType?.startsWith("audio/", ignoreCase = true) == true
                    }
                    .maxWithOrNull(
                        compareBy<AudioStream> { if (it.format?.mimeType == "audio/mp4") 1 else 0 }
                            .thenBy { it.averageBitrate },
                    )
                    ?: throw NewPipeStreamResolutionException(
                        "NewPipeExtractor returned no direct audio URL for video $videoId.",
                    )

            PlaybackResource(
                videoId = videoId,
                url = stream.content,
                headers = emptyMap(),
                loudnessDb = null,
                expiresAt = parseExpiry(stream.content),
                itag = stream.itag.takeIf { it >= 0 },
                mimeType = stream.format?.mimeType,
                codecs = stream.codec?.takeIf(String::isNotBlank),
                bitrate = stream.averageBitrate.takeIf { it > 0 },
                durationSeconds = info.duration.takeIf { it > 0L },
                clientName = "NewPipe",
                profileId = "newpipe-direct",
                requireBoundedRange = true,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: NewPipeStreamResolutionException) {
            throw error
        } catch (error: Exception) {
            val detail = error.message?.takeIf(String::isNotBlank) ?: error::class.simpleName ?: "unknown error"
            throw NewPipeStreamResolutionException("NewPipeExtractor failed for video $videoId: $detail", error)
        }
    }

    private fun parseExpiry(url: String): Instant? {
        val expirySeconds =
            url.substringAfter('?', "")
                .substringBefore('#')
                .split('&')
                .firstNotNullOfOrNull { parameter ->
                    if (parameter.substringBefore('=') == "expire") parameter.substringAfter('=', "").toLongOrNull() else null
                }?.takeIf { it > 0L }
                ?: return null
        return Instant.fromEpochSeconds(expirySeconds)
    }

    private companion object {
        val YOUTUBE_VIDEO_ID = Regex("^[A-Za-z0-9_-]{11}$")
    }
}

private object NewPipeRuntime {
    private val mutex = Mutex()
    private var initialized = false

    suspend fun ensureInitialized() {
        mutex.withLock {
            if (!initialized) {
                NewPipe.init(DefaultDownloaderImpl())
                initialized = true
            }
        }
    }
}
