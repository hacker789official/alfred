package com.alfred.shared.ui.membership

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.alfred.shared.membership.Membership
import com.alfred.shared.membership.MembershipTier
import com.alfred.shared.settings.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun ToolsDialog(onDismiss: () -> Unit) {
    val tier = remember { Membership.tier() }
    val founder = tier == MembershipTier.LUXURY
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var message by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf<Insights?>(null) }
    var goal by remember { mutableStateOf(Settings.shared.dailyGoalMinutes.toFloat()) }
    var plans by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (founder) stats = runCatching { insights() }.getOrNull() }

    fun run(action: suspend () -> String) {
        if (busy) return
        busy = true
        message = "Working…"
        scope.launch {
            message =
                try {
                    action()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    "That didn't work. Please try again."
                }
            busy = false
        }
    }

    WideDialog(
        onDismiss,
        first = {
            Text("Library tools", color = Look.accent)
            if (tier == MembershipTier.FREE) {
                Text("🔒 Playlist from a link, smart mix and duplicate remover come with Premium.")
                Button({ plans = true }) { Text("See plans") }
            } else {
                OutlinedTextField(link, { link = it }, label = { Text("YouTube playlist link") }, singleLine = true)
                Button({ run { importLink(link) } }) { Text("Import playlist") }
                Button({ run { saveMix("Smart mix") } }) { Text("Make a smart mix") }
                Button({ run { removeDuplicates() } }) { Text("Remove duplicate songs") }
            }
            if (message.isNotEmpty()) Text(message, color = Look.accent)
        },
        second = {
            Text("Founder insights", color = Look.accent)
            val data = stats
            if (!founder) {
                Text("🔒 Streaks, artist stats, year recap, daily goal and time-of-day mixes.")
                Button({ plans = true }) { Text("Get Founder") }
            } else if (data == null) {
                Text("Reading your history…")
            } else {
                Text("🔥 ${data.streakDays}-day listening streak")
                Text("Today: ${data.todayMinutes} of ${goal.toInt()} minutes")
                Slider(
                    goal,
                    { goal = it },
                    onValueChangeFinished = { Settings.shared.dailyGoalMinutes = goal.toLong() },
                    valueRange = 15f..300f,
                )
                data.topArtists.forEach { (name, minutes) -> Text("$name · $minutes min") }
                Button({ run { saveMix("Morning mix", 5..11) } }) { Text("Morning mix") }
                Button({ run { saveMix("Night mix", 20..23) } }) { Text("Night mix") }
                TextButton({
                    clipboard.setText(
                        AnnotatedString(
                            "My last 12 months on Alfred: ${data.yearMinutes} minutes, a ${data.streakDays}-day streak, " +
                                "top song ${data.topSong ?: "none yet"}, top artist " +
                                "${data.topArtists.firstOrNull()?.first ?: "none yet"}. Beat that! " +
                                "https://alfred-music.vercel.app/",
                        ),
                    )
                    message = "Recap copied. Send it to a friend to compare."
                }) { Text("Copy my recap to compare") }
            }
            TextButton(onDismiss) { Text("Close") }
        },
    )
    if (plans) AlfredSupportDialog(onDismiss = { plans = false })
}
