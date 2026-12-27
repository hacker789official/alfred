package com.simplymusic.shared.viewmodels

import com.simplymusic.shared.model.AgentInfo
import com.simplymusic.shared.model.LyricsEntry
import com.simplymusic.shared.model.LyricsTranslationProgress
import com.simplymusic.shared.repository.LyricsProviderSearch

data class LyricsUiState(
    val songId: String? = null,
    val lyrics: List<LyricsEntry> = emptyList(),
    val rawLyrics: String? = null,
    val songwriters: List<String> = emptyList(),
    val agents: Map<String, AgentInfo> = emptyMap(),
    val provider: String? = null,
    val queryTitle: String? = null,
    val queryArtist: String? = null,
    val timingOffsetMs: Int = 0,
    val isLoading: Boolean = false,
    val providerSearch: LyricsProviderSearch? = null,
    val translationProgress: LyricsTranslationProgress = LyricsTranslationProgress(),
)
