package com.alfred.shared.viewmodels

import com.alfred.shared.model.AgentInfo
import com.alfred.shared.model.LyricsEntry
import com.alfred.shared.model.LyricsTranslationProgress
import com.alfred.shared.repository.LyricsProviderSearch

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
