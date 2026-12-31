package com.alfred.desktop.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.alfred.desktop.state.app.AppState
import com.alfred.desktop.state.app.UiState
import com.alfred.desktop.update.DesktopUpdateManager
import com.alfred.shared.ui.membership.SignInRequest

/** Asks once per launch. "Ignore" asks again the next time the app opens. */
@Composable
fun UpdatePrompt() {
    val signIn by SignInRequest.pending.collectAsState()
    LaunchedEffect(signIn) {
        if (signIn) {
            SignInRequest.pending.value = false
            UiState.showSignIn = true
        }
    }
    var ignored by remember { mutableStateOf(false) }
    val progress by DesktopUpdateManager.downloadProgress.collectAsState()
    if (UiState.availableUpdate == null || !UiState.canInstallUpdate || ignored) return
    val busy = UiState.isDownloadingUpdate
    AlertDialog(
        onDismissRequest = { if (!busy) ignored = true },
        title = { Text("A new version of Alfred is ready") },
        text = {
            Column {
                Text(UiState.updateDownloadError ?: if (busy) "Downloading ${progress ?: 0}%" else "Update now?")
                if (busy) LinearProgressIndicator(progress = { (progress ?: 0) / 100f })
            }
        },
        confirmButton = { TextButton({ AppState.installUpdate() }, enabled = !busy) { Text("Update") } },
        dismissButton = { TextButton({ ignored = true }, enabled = !busy) { Text("Ignore") } },
    )
}
