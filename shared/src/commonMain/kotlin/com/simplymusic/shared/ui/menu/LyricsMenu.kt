/**
 * SimplyMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.simplymusic.shared.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.simplymusic.shared.api.lyrics.LyricsUtils
import com.simplymusic.shared.generated.resources.Res
import com.simplymusic.shared.generated.resources.cancel
import com.simplymusic.shared.generated.resources.copied
import com.simplymusic.shared.generated.resources.copy
import com.simplymusic.shared.generated.resources.edit
import com.simplymusic.shared.generated.resources.edit_lyrics
import com.simplymusic.shared.generated.resources.lyrics_offset
import com.simplymusic.shared.generated.resources.lyrics_romanization_show_original
import com.simplymusic.shared.generated.resources.lyrics_romanize_title
import com.simplymusic.shared.generated.resources.lyrics_show_translations
import com.simplymusic.shared.generated.resources.lyrics_translation_again
import com.simplymusic.shared.generated.resources.no_provider_results_found
import com.simplymusic.shared.generated.resources.offset_ms
import com.simplymusic.shared.generated.resources.open_lyrics_settings
import com.simplymusic.shared.generated.resources.refetch
import com.simplymusic.shared.generated.resources.save
import com.simplymusic.shared.generated.resources.sources
import com.simplymusic.shared.model.LyricsProviderResult
import com.simplymusic.shared.model.SongItem
import com.simplymusic.shared.model.previewAspectRatio
import com.simplymusic.shared.model.previewThumbnailUrl
import com.simplymusic.shared.settings.Settings
import com.simplymusic.shared.settings.displayNames
import com.simplymusic.shared.ui.components.ExpressiveSwitch
import com.simplymusic.shared.ui.components.Material3MenuGroup
import com.simplymusic.shared.ui.components.Material3MenuItemData
import com.simplymusic.shared.ui.components.PlayerMenuAction
import com.simplymusic.shared.ui.components.PlayerMenuPrimaryActions
import com.simplymusic.shared.ui.components.PopupVisibility
import com.simplymusic.shared.ui.components.lyrics.LyricsEditorScreen
import com.simplymusic.shared.ui.components.lyrics.LyricsTranslationControl
import com.simplymusic.shared.ui.components.lyrics.LyricsTranslationIcon
import com.simplymusic.shared.ui.icons.SimplyMusicIcons
import com.simplymusic.shared.ui.player.LocalPlayerPlatform
import com.simplymusic.shared.ui.settings.SettingsPageId
import com.simplymusic.shared.ui.utils.setText
import com.simplymusic.shared.ui.utils.verticalScrollWithDrag
import com.simplymusic.shared.viewmodels.LyricsUiState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsMenu(
    song: SongItem,
    lyricsUiState: LyricsUiState,
    onDismiss: () -> Unit,
    onRefetch: (customTitle: String?, customArtist: String?) -> Unit,
    onLoadProviders: (customTitle: String?, customArtist: String?) -> Unit,
    onSelectProvider: (LyricsProviderResult) -> Unit,
    onShowLyricsOffset: () -> Unit,
    onLyricsChanged: () -> Unit,
    onTranslate: (enabled: Boolean, retranslate: Boolean) -> Unit,
    onOpenLyricsSettings: (SettingsPageId) -> Unit,
    onWebSearch: ((String) -> Boolean)? = null,
    onCopied: (() -> Unit)? = null,
) {
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    var editorSong by remember { mutableStateOf(song.id to song.title) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showProviderDialog by rememberSaveable { mutableStateOf(false) }
    var showSearchDialog by rememberSaveable { mutableStateOf(false) }

    val queryTitle = lyricsUiState.queryTitle ?: song.title
    val queryArtist = lyricsUiState.queryArtist ?: song.artists.joinToString { it.name }
    var editText by rememberSaveable(
        stateSaver = TextFieldValue.Saver,
    ) { mutableStateOf(TextFieldValue(lyricsUiState.rawLyrics.orEmpty())) }
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedMessage = stringResource(Res.string.copied)
    val romanizeAsMain = Settings.shared.isLyricsRomanizationActive && Settings.shared.lyricsRomanizeAsMain
    val toggleChecked =
        if (romanizeAsMain) {
            Settings.shared.lyricsShowOriginalLyrics
        } else {
            Settings.shared.lyricsRomanizationEnabled
        }
    val translation = LyricsTranslationControl(lyricsUiState.lyrics, lyricsUiState.translationProgress, onTranslate = onTranslate)

    PopupVisibility(visible = showEditDialog) {
        LyricsEditorScreen(
            songId = editorSong.first,
            songTitle = editorSong.second,
            rawLyrics = editText.text,
            onChanged = onLyricsChanged,
            onDismiss = {
                showEditDialog = false
                onDismiss()
            },
        )
    }

    PopupVisibility(visible = showSearchDialog) {
        LyricsSearchDialog(
            initialTitle = queryTitle,
            initialArtist = queryArtist,
            onDismiss = { showSearchDialog = false },
            onSearch = { title, artist ->
                onLoadProviders(title, artist)
                showSearchDialog = false
                showProviderDialog = true
            },
            onSearchOnline =
                onWebSearch?.let { search ->
                    { query ->
                        if (search(query)) {
                            showSearchDialog = false
                            onDismiss()
                        }
                    }
                },
        )
    }

    PopupVisibility(visible = showProviderDialog) {
        LyricsProviderDialog(
            search = lyricsUiState.providerSearch,
            noResultsText = stringResource(Res.string.no_provider_results_found),
            onDismiss = { showProviderDialog = false },
            onSelect = { result ->
                onSelectProvider(result)
                showProviderDialog = false
                onDismiss()
            },
        )
    }

    LocalPlayerPlatform.current.ModalSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScrollWithDrag(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveMediaMenuHeader(
                title = song.title,
                subtitle = song.artists.displayNames(),
                thumbnail = song.previewThumbnailUrl,
                thumbnailAspectRatio = song.previewAspectRatio,
            )

            PlayerMenuPrimaryActions(
                actions =
                    listOf(
                        PlayerMenuAction(
                            icon = SimplyMusicIcons.Outlined.Edit,
                            title = stringResource(Res.string.edit),
                            onClick = {
                                editText = TextFieldValue(LyricsUtils.lyricsForEditing(lyricsUiState.rawLyrics, lyricsUiState.lyrics))
                                editorSong = song.id to song.title
                                showEditDialog = true
                            },
                        ),
                        PlayerMenuAction(
                            icon = SimplyMusicIcons.Outlined.Cached,
                            title = stringResource(Res.string.refetch),
                            onClick = {
                                onRefetch(queryTitle, queryArtist)
                                onDismiss()
                            },
                        ),
                        PlayerMenuAction(
                            icon = SimplyMusicIcons.Outlined.Search,
                            title = stringResource(Res.string.sources),
                            onClick = {
                                showSearchDialog = true
                            },
                        ),
                    ),
            )

            Material3MenuGroup(
                items =
                    listOfNotNull(
                        if (lyricsUiState.lyrics.isEmpty()) {
                            null
                        } else {
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.lyrics_show_translations)) },
                                description = {
                                    Text(
                                        stringResource(translation.status),
                                        color = if (translation.failed) MaterialTheme.colorScheme.error else Color.Unspecified,
                                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                    )
                                },
                                icon = { LyricsTranslationIcon(translation.isTranslating) },
                                onClick = {
                                    if (translation.needsSetup) {
                                        onDismiss()
                                        onOpenLyricsSettings(SettingsPageId.LYRICS_AI_SETUP)
                                    } else {
                                        translation.setChecked(!translation.checked)
                                    }
                                },
                                trailingContent = {
                                    if (translation.needsSetup) {
                                        Icon(SimplyMusicIcons.Outlined.ChevronRight, contentDescription = null)
                                    } else {
                                        ExpressiveSwitch(checked = translation.checked, onCheckedChange = translation::setChecked)
                                    }
                                },
                            )
                        },
                        if (translation.offersRetranslation) {
                            // The row stays while translating, so the rows below do not move under a finger.
                            val rowAlpha = Modifier.alpha(if (translation.isTranslating) 0.38f else 1f)
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.lyrics_translation_again), rowAlpha) },
                                description = {
                                    Text(
                                        stringResource(translation.retranslationStatus),
                                        color = if (translation.retranslationFailed) MaterialTheme.colorScheme.error else Color.Unspecified,
                                        modifier = rowAlpha.semantics { liveRegion = LiveRegionMode.Polite },
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = SimplyMusicIcons.Outlined.Cached,
                                        contentDescription = null,
                                        modifier = rowAlpha,
                                    )
                                },
                                onClick = if (translation.isTranslating) null else translation::retranslate,
                            )
                        } else {
                            null
                        },
                        Material3MenuItemData(
                            title = {
                                Text(
                                    stringResource(
                                        if (romanizeAsMain) {
                                            Res.string.lyrics_romanization_show_original
                                        } else {
                                            Res.string.lyrics_romanize_title
                                        },
                                    ),
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = SimplyMusicIcons.Outlined.Abc,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                if (romanizeAsMain) {
                                    Settings.shared.lyricsShowOriginalLyrics = !toggleChecked
                                } else {
                                    Settings.shared.lyricsRomanizationEnabled = !toggleChecked
                                }
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = toggleChecked,
                                    onCheckedChange = {
                                        if (romanizeAsMain) {
                                            Settings.shared.lyricsShowOriginalLyrics = it
                                        } else {
                                            Settings.shared.lyricsRomanizationEnabled = it
                                        }
                                    },
                                )
                            },
                        ),
                        if (lyricsUiState.lyrics.any { it.time > 0L }) {
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.lyrics_offset)) },
                                description = {
                                    val sign = if (lyricsUiState.timingOffsetMs > 0) "+" else ""
                                    Text(sign + stringResource(Res.string.offset_ms, lyricsUiState.timingOffsetMs))
                                },
                                icon = {
                                    Icon(
                                        imageVector = SimplyMusicIcons.Outlined.FastForward,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    onDismiss()
                                    onShowLyricsOffset()
                                },
                            )
                        } else {
                            null
                        },
                        Material3MenuItemData(
                            title = { Text(stringResource(Res.string.copy)) },
                            description = {
                                Text(
                                    lyricsUiState.lyrics
                                        .firstOrNull()
                                        ?.text
                                        .orEmpty(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = SimplyMusicIcons.Outlined.ContentCopy,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                val textToCopy =
                                    LyricsUtils.toPlainText(lyricsUiState.lyrics)
                                coroutineScope.launch {
                                    clipboard.setText(textToCopy)
                                    if (onCopied != null) {
                                        onCopied()
                                    } else {
                                        snackbarHostState.showSnackbar(copiedMessage)
                                    }
                                }
                            },
                        ),
                        Material3MenuItemData(
                            title = { Text(stringResource(Res.string.open_lyrics_settings)) },
                            icon = {
                                Icon(
                                    imageVector = SimplyMusicIcons.Outlined.Settings,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                onDismiss()
                                onOpenLyricsSettings(SettingsPageId.LYRICS)
                            },
                        ),
                    ),
            )

            SnackbarHost(snackbarHostState)
            Spacer(Modifier.height(24.dp))
        }
    }
}
