package com.alfred.shared.ui.membership

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.alfred.shared.membership.DownloadLimit

@Composable
fun DownloadLimitNotice() {
    val reached by DownloadLimit.reached.collectAsState()
    var plans by remember { mutableStateOf(false) }
    if (reached) {
        AlertDialog(
            onDismissRequest = { DownloadLimit.reached.value = false },
            title = { Text("Download limit reached") },
            text = { Text("Free: 20 songs. Plus: 200. Founder: unlimited.") },
            confirmButton = {
                TextButton({
                    DownloadLimit.reached.value = false
                    plans = true
                }) { Text("See plans") }
            },
            dismissButton = { TextButton({ DownloadLimit.reached.value = false }) { Text("Not now") } },
        )
    }
    if (plans) AlfredSupportDialog(onDismiss = { plans = false })
}
