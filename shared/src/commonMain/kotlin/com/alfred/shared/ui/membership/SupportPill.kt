package com.alfred.shared.ui.membership

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** A gold button that opens the support screen. */
@Composable
fun SupportPill(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Button(
        onClick = { open = true },
        modifier = modifier.padding(start = 8.dp).guideTarget("support").background(Look.brush, CircleShape),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Black),
    ) { Text("♥ Support", maxLines = 1) }
    CoachGuide()
    if (open) AlfredSupportDialog(onDismiss = { open = false })
}
