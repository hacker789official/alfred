package com.alfred.shared.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alfred.shared.settings.Settings

private val Panel = Color(0xFF111111)
private val Gold = Color(0xFFD4AF37)
private val Highlight = Color(0xFFF3D27A)
private val Hairline = Color(0x2ED4AF37)
private val Ivory = Color(0xFFF5F2EB)
private val Muted = Color(0xFFA39E93)

private val slides =
    listOf(
        "Help and support" to listOf("Email arnavrana.dev@gmail.com or message @Batcave.lab on Instagram.", "Plans: open About, then Support Alfred."),
        "Welcome to Alfred" to listOf("Pure black and gold.", "Listen and build your library without signing in."),
        "Where everything lives" to
            listOf(
                "Home: Speed Dial",
                "Library: Liked, Downloaded, Cached, Playlists",
                "History, Stats and Alfred Wrapped",
                "Listen Together (needs a room server)",
            ),
        "Lyrics and playback" to
            listOf("Synced lyrics, with romanization where available.", "Adjust the sync offset and text size."),
        "Import your music" to
            listOf("Bring in Spotify playlists.", "Back up your library and restore it later."),
        "Performance and Last.fm" to
            listOf(
                "Performance mode is on by default on desktop. Turn it off in Appearance for full effects.",
                "Last.fm scrobbling is optional. Set it up in Settings.",
            ),
    )

/** Shows until dismissed once. Setting [Settings.hasSeenQuickTour] to false opens it again. */
@Composable
fun QuickTour() {
    if (Settings.shared.hasSeenQuickTour) return
    var page by remember { mutableIntStateOf(0) }
    val focus = remember { FocusRequester() }
    val last = slides.lastIndex
    val close = { Settings.shared.hasSeenQuickTour = true }
    val back = { page = (page - 1).coerceAtLeast(0) }
    val next = { page = (page + 1).coerceAtMost(last) }
    val advance = { if (page == last) close() else next() }

    Dialog(onDismissRequest = close, properties = DialogProperties(dismissOnClickOutside = false)) {
        Surface(
            modifier =
                Modifier
                    .widthIn(max = 460.dp)
                    .focusRequester(focus)
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        when (event.key) {
                            Key.Escape -> close()
                            Key.DirectionLeft -> back()
                            Key.DirectionRight -> next()
                            Key.Enter, Key.NumPadEnter -> advance()
                            else -> return@onKeyEvent false
                        }
                        true
                    }.focusable()
                    .pointerInput(Unit) {
                        var drag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { drag = 0f },
                            onDragEnd = { if (drag < -80f) next() else if (drag > 80f) back() },
                        ) { _, amount -> drag += amount }
                    },
            shape = RoundedCornerShape(20.dp),
            color = Panel,
            border = BorderStroke(1.dp, Hairline),
        ) {
            Column(Modifier.padding(24.dp)) {
                val (title, lines) = slides[page]
                Column(Modifier.heightIn(min = 190.dp, max = 320.dp).verticalScroll(rememberScrollState())) {
                    Text(title, color = Ivory, style = MaterialTheme.typography.headlineSmall)
                    lines.forEach {
                        Text(it, color = Muted, modifier = Modifier.padding(top = 12.dp))
                    }
                }
                Row(
                    Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    slides.indices.forEach {
                        Box(Modifier.size(8.dp).background(if (it == page) Highlight else Hairline, CircleShape))
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = close) { Text("Skip", color = Muted) }
                    Spacer(Modifier.weight(1f))
                    if (page > 0) TextButton(onClick = back) { Text("Back", color = Gold) }
                    Button(
                        onClick = advance,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                    ) { Text(if (page == last) "Get Started" else "Next") }
                }
            }
        }
        LaunchedEffect(Unit) { focus.requestFocus() }
    }
}
