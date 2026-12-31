package com.alfred.shared.ui.membership

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alfred.shared.settings.Settings

/** Screen positions of the controls the guide can point at. */
private val targets = mutableStateMapOf<String, Rect>()

fun Modifier.guideTarget(id: String): Modifier =
    onGloballyPositioned { targets[id] = Rect(it.positionOnScreen(), it.size.toSize()) }

private class Step(val target: String?, val title: String, val body: String)

private val steps =
    listOf(
        Step(null, "Welcome to Alfred", "What should we call you? Your plan badge appears under your name."),
        Step(null, "Find your music", "Search for songs, albums and artists, then tap to play."),
        Step(null, "Player and lyrics", "Open the player to see the queue and synced lyrics."),
        Step(null, "Your library", "Keep playlists and favourites, and import from Spotify."),
        Step(null, "Listen together", "Start or join a room to play music with friends."),
        Step(null, "Offline songs", "Free saves 20 songs, Plus 200, Founder unlimited."),
        Step(null, "History and stats", "See what you have played and listened to most."),
        Step(null, "Backup and settings", "Back up your library, restore it, and change playback or appearance in Settings."),
        Step(null, "Updates", "When a new version is out, choose Update or Ignore."),
        Step("customize", "Make it yours", "Themes, badge and accent. Founders get extra colours and a custom title."),
        Step("support", "Support and plans", "See plans and enter your key here."),
        Step(null, "Need help?", "Message @Batcave.lab or email arnavrana.dev@gmail.com."),
        Step(null, "Sign in (recommended)", "Sign in with Google to get your library and playlists. It is optional."),
    )

@Composable
fun CoachGuide() {
    if (!Settings.shared.hasSeenQuickTour || Settings.shared.hasSeenCoachGuide) return
    var index by remember { mutableStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    if (done) return
    val finish = {
        done = true
        Settings.shared.hasSeenCoachGuide = true
    }
    val next = { if (index == steps.lastIndex) finish() else index++ }
    val step = steps[index]

    Dialog(onDismissRequest = finish, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionOnScreen() }.clickable { if (index > 0) next() },
        ) {
            val hole = step.target?.let { targets[it] }?.translate(-origin.x, -origin.y)
            var lower by remember { mutableStateOf(false) }
            Canvas(Modifier.fillMaxSize()) {
                val shade = Path()
                shade.fillType = PathFillType.EvenOdd
                shade.addRect(Rect(Offset.Zero, size))
                if (hole != null) {
                    lower = hole.center.y > size.height / 2
                    val ring = RoundRect(hole.inflate(8.dp.toPx()), CornerRadius(24.dp.toPx()))
                    shade.addRoundRect(ring)
                    val outline = Path()
                    outline.addRoundRect(ring)
                    drawPath(outline, Color(0xFFF59E0B), style = Stroke(3.dp.toPx()))
                }
                drawPath(shade, Color(0xCC000000))
            }
            val place = if (hole == null) Alignment.Center else if (lower) Alignment.TopCenter else Alignment.BottomCenter
            Column(
                Modifier.align(place).padding(32.dp, 96.dp).widthIn(max = 340.dp)
                    .background(Color(0xFF23232B), RoundedCornerShape(16.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (hole != null) Text(if (lower) "👇" else "👆")
                Text(step.title, color = Color(0xFFF59E0B))
                Text(step.body, color = Color.White)
                if (index == 0) {
                    OutlinedTextField(Look.name, { Look.name = it }, label = { Text("Your name") }, singleLine = true)
                }
                if (index == steps.lastIndex && Settings.shared.accountName.isBlank()) {
                    Button({
                        finish()
                        SignInRequest.pending.value = true
                    }) { Text("Sign in with Google (recommended)") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${index + 1} / ${steps.size}", color = Color.Gray)
                    TextButton(finish) { Text("Skip") }
                    TextButton({ next() }) { Text(if (index == steps.lastIndex) "Done" else "Next") }
                }
            }
        }
    }
}
