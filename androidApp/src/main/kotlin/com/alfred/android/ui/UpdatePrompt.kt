package com.alfred.android.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.alfred.android.update.AppUpdateManager
import com.alfred.android.update.AppUpdateState
import kotlinx.coroutines.launch

/** Asks once per launch. "Ignore" asks again the next time the app opens. */
@Composable
fun UpdatePrompt() {
    var ignored by remember { mutableStateOf(false) }
    val state by AppUpdateManager.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = state
    val ready =
        current is AppUpdateState.Available || current is AppUpdateState.Downloading || current is AppUpdateState.Downloaded
    if (ignored || !ready) return
    AlertDialog(
        onDismissRequest = { ignored = true },
        title = { Text("A new version of Alfred is ready") },
        text = {
            Column {
                when (current) {
                    is AppUpdateState.Downloading -> {
                        Text("Downloading ${current.progress}%")
                        LinearProgressIndicator(progress = { current.progress / 100f })
                    }
                    is AppUpdateState.Downloaded -> Text("Downloaded. Tap Install.")
                    else -> Text("Update now?")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    scope.launch {
                        if (current is AppUpdateState.Available) AppUpdateManager.download(context, current.release)
                        val done = AppUpdateManager.state.value
                        if (done is AppUpdateState.Downloaded) AppUpdateManager.install(context, done)
                    }
                },
                enabled = current !is AppUpdateState.Downloading,
            ) { Text(if (current is AppUpdateState.Downloaded) "Install" else "Update") }
        },
        dismissButton = { TextButton({ ignored = true }) { Text("Ignore") } },
    )
}
