package com.alfred.shared.youtube.playback

// YouTube refuses visionOS requests on reused connections, and the iOS URL loader does not let InnerTubeX close them.
internal actual val playbackStartsTokenless: Boolean = false
internal actual val newPipeFallbackSupported: Boolean = false
