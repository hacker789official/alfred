package com.alfred.shared.ui.membership

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** One column when narrow, two side by side in landscape and on desktop. */
@Composable
fun WideDialog(
    onDismiss: () -> Unit,
    first: @Composable ColumnScope.() -> Unit,
    second: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(16.dp).widthIn(max = 880.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0B0B10),
            contentColor = Color.White,
        ) {
            BoxWithConstraints {
                val gap = Arrangement.spacedBy(12.dp)
                if (maxWidth >= 640.dp) {
                    Row(Modifier.padding(20.dp), Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), gap, Alignment.CenterHorizontally, first)
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), gap, Alignment.CenterHorizontally, second)
                    }
                } else {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), gap, Alignment.CenterHorizontally) {
                        first()
                        second()
                    }
                }
            }
        }
    }
}
