package com.alfred.shared.ui.menu

import androidx.compose.runtime.Composable
import com.alfred.shared.generated.resources.Res
import com.alfred.shared.generated.resources.add_to_playlist
import com.alfred.shared.generated.resources.adjust_audio_equalizer
import com.alfred.shared.generated.resources.allow_song_to_be_liked_again
import com.alfred.shared.generated.resources.block_artist
import com.alfred.shared.generated.resources.dislike_song
import com.alfred.shared.generated.resources.dislike_this_song_on_youtube_music
import com.alfred.shared.generated.resources.equalizer
import com.alfred.shared.generated.resources.listen_together
import com.alfred.shared.generated.resources.playback_speed
import com.alfred.shared.generated.resources.remove_dislike
import com.alfred.shared.generated.resources.share
import com.alfred.shared.generated.resources.start_radio
import com.alfred.shared.generated.resources.suggest_to_host
import com.alfred.shared.generated.resources.tempo_and_pitch
import com.alfred.shared.generated.resources.view_album
import com.alfred.shared.generated.resources.view_podcast
import com.alfred.shared.settings.Settings
import com.alfred.shared.ui.LocalIsTv
import com.alfred.shared.ui.components.PlayerMenuAction
import com.alfred.shared.ui.icons.AlfredIcons
import org.jetbrains.compose.resources.stringResource

@Composable
fun songPrimaryActions(
    onDismiss: () -> Unit,
    isGuest: Boolean = false,
    onStartRadio: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onAltShare: (() -> Unit)? = null,
    playbackEnabled: Boolean = true,
): List<PlayerMenuAction> =
    listOfNotNull(
        onStartRadio?.takeUnless { isGuest }?.let {
            action(AlfredIcons.Outlined.Sensors, stringResource(Res.string.start_radio), onDismiss, it).copy(enabled = playbackEnabled)
        },
        onAddToPlaylist?.let {
            PlayerMenuAction(AlfredIcons.AutoMirrored.Outlined.PlaylistAdd, stringResource(Res.string.add_to_playlist), onClick = it)
        },
        onShare?.takeUnless { LocalIsTv.current }?.let {
            action(AlfredIcons.Outlined.Share, stringResource(Res.string.share), onDismiss, it, onLongClick = onAltShare)
        },
    )

@Composable
fun dislikeMenuAction(
    isDisliked: Boolean,
    onDismiss: () -> Unit,
    onDislike: (() -> Unit)?,
    showDescription: Boolean = false,
): PlayerMenuAction? =
    onDislike?.let {
        action(
            if (isDisliked) AlfredIcons.Filled.ThumbDown else AlfredIcons.Outlined.ThumbDown,
            stringResource(if (isDisliked) Res.string.remove_dislike else Res.string.dislike_song),
            onDismiss,
            it,
            description =
                if (showDescription) {
                    stringResource(
                        if (isDisliked) Res.string.allow_song_to_be_liked_again else Res.string.dislike_this_song_on_youtube_music,
                    )
                } else {
                    null
                },
        )
    }

@Composable
fun blockArtistMenuAction(
    onDismiss: () -> Unit,
    onBlockArtist: (() -> Unit)?,
    description: String? = null,
): PlayerMenuAction? =
    onBlockArtist?.let {
        action(AlfredIcons.Outlined.Block, stringResource(Res.string.block_artist), onDismiss, it, description)
    }

@Composable
fun albumNavigationMenuAction(
    onDismiss: () -> Unit,
    onGoToAlbum: (() -> Unit)?,
    description: String? = null,
    isPodcast: Boolean = false,
): PlayerMenuAction? =
    onGoToAlbum?.let {
        action(
            AlfredIcons.Outlined.Album,
            stringResource(if (isPodcast) Res.string.view_podcast else Res.string.view_album),
            onDismiss,
            it,
            description,
        )
    }

@Composable
fun suggestToHostMenuAction(
    onDismiss: () -> Unit,
    onSuggest: () -> Unit,
): PlayerMenuAction =
    action(AlfredIcons.AutoMirrored.Outlined.QueueMusic, stringResource(Res.string.suggest_to_host), onDismiss, onSuggest)

@Composable
fun listenTogetherMenuAction(
    onDismiss: () -> Unit,
    onNavigate: (() -> Unit)?,
): PlayerMenuAction? =
    onNavigate?.takeIf { Settings.shared.listenTogetherEnabled }?.let {
        action(AlfredIcons.Outlined.Group, stringResource(Res.string.listen_together), onDismiss, it)
    }

@Composable
fun equalizerMenuAction(
    onOpen: () -> Unit,
    showDescription: Boolean = true,
): PlayerMenuAction =
    PlayerMenuAction(
        AlfredIcons.Outlined.BarChart,
        stringResource(Res.string.equalizer),
        if (showDescription) stringResource(Res.string.adjust_audio_equalizer) else null,
        onClick = onOpen,
    )

@Composable
fun tempoPitchMenuAction(
    varispeed: Boolean,
    onOpen: () -> Unit,
): PlayerMenuAction =
    PlayerMenuAction(
        AlfredIcons.Outlined.Tune,
        stringResource(if (varispeed) Res.string.playback_speed else Res.string.tempo_and_pitch),
        onClick = onOpen,
    )
