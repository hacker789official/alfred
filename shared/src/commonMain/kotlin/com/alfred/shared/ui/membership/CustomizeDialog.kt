package com.alfred.shared.ui.membership

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alfred.shared.membership.AlfredTheme
import com.alfred.shared.membership.Membership
import com.alfred.shared.membership.MembershipTier
import com.alfred.shared.settings.Settings

private const val GOLD = 0xFFF59E0B

/** Compose state mirrors of the look settings, so every open screen updates at once. */
object Look {
    private val badgeState by lazy { mutableStateOf(Settings.shared.showBadge) }
    private val gradientState by lazy { mutableStateOf(Settings.shared.accentGradient) }
    private val colorState by lazy { mutableStateOf(Settings.shared.selectedThemeColor) }

    private val nameState by lazy { mutableStateOf(Settings.shared.displayName) }
    private val titleState by lazy { mutableStateOf(Settings.shared.founderTitle) }

    var name: String
        get() = nameState.value
        set(value) {
            nameState.value = value.take(30)
            Settings.shared.displayName = value.take(30)
        }
    var title: String
        get() = titleState.value
        set(value) {
            titleState.value = value.take(20)
            Settings.shared.founderTitle = value.take(20)
        }

    private val symbolState by lazy { mutableStateOf(Settings.shared.badgeSymbol) }
    private val shineState by lazy { mutableStateOf(Settings.shared.gradientName) }

    var symbol: String
        get() = symbolState.value
        set(value) {
            symbolState.value = value
            Settings.shared.badgeSymbol = value
        }
    var shine: Boolean
        get() = shineState.value
        set(value) {
            shineState.value = value
            Settings.shared.gradientName = value
        }

    var badge: Boolean
        get() = badgeState.value
        set(value) {
            badgeState.value = value
            Settings.shared.showBadge = value
        }
    var gradient: Boolean
        get() = gradientState.value
        set(value) {
            gradientState.value = value
            Settings.shared.accentGradient = value
        }
    var color: Long
        get() = colorState.value
        set(value) {
            colorState.value = value
            Settings.shared.dynamicTheme = false
            Settings.shared.selectedThemeColor = value
        }
    val accent: Color get() = Color(if (color == 0L) GOLD else color)
    val brush: Brush
        get() = if (gradient) Brush.horizontalGradient(listOf(accent, Color(0xFFFFE08A))) else SolidColor(accent)
}

private val founderColors = listOf(
        "Royal" to 0xFF9D4EDDL, "Rose" to 0xFFFF6F91L, "Ice" to 0xFF7DF9FFL, "Sunset" to 0xFFFF7A18L,
        "Mint" to 0xFF3EFFC0L, "Lavender" to 0xFFB8A1FFL, "Sakura" to 0xFFFFB7D5L, "Lime" to 0xFFC6FF00L,
    )

private fun useFounderColor(value: Long) {
    Settings.shared.founderColor = value
    Look.color = value
}

@Composable
fun CustomizeDialog(onDismiss: () -> Unit) {
    var plans by remember { mutableStateOf(false) }
    val badge = supporterBadge(Membership.tier())
    WideDialog(
        onDismiss,
        first = {
                Text("Customize your look", style = MaterialTheme.typography.headlineSmall)
                Column(Modifier.fillMaxWidth().background(Color(0xFF17171D), RoundedCornerShape(18.dp)).padding(16.dp)) {
                    Text("Alfred" + if (Look.badge && badge != null) "  $badge" else "", color = Look.accent)
                    Text("Preview song · Preview artist", style = MaterialTheme.typography.bodySmall)
                    Column(Modifier.padding(top = 10.dp).background(Look.brush, RoundedCornerShape(50)).padding(24.dp, 8.dp)) {
                        Text("▶ Play", color = Color.Black)
                    }
                }
                Text("Theme")
                (listOf<AlfredTheme?>(null) + AlfredTheme.entries).forEach { theme ->
                    val value = theme?.color ?: 0L
                    val unlocked = theme == null || Membership.allows(theme)
                    Row(
                        Modifier.fillMaxWidth().clickable { if (unlocked) Look.color = value else plans = true }.padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.size(24.dp).background(Color(theme?.color ?: GOLD), RoundedCornerShape(50))) {}
                        Text(theme?.title ?: "Pure Black & Gold")
                        Text(if (!unlocked) "🔒" else if (Look.color == value) "✓" else "")
                    }
                }
        },
        second = {
                OutlinedTextField(Look.name, { Look.name = it }, label = { Text("Your name") }, singleLine = true)
                NameBadge()
                Text("Founder exclusives", color = Look.accent)
                if (Membership.tier() == MembershipTier.LUXURY) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                        founderColors.forEach { (label, value) ->
                            FilterChip(Look.color == value, { useFounderColor(value) }, { Text(label, color = Color(value)) })
                        }
                    }
                    var hue by remember { mutableStateOf(40f) }
                    Text("Your own accent colour")
                    Slider(
                        value = hue,
                        onValueChange = { hue = it },
                        onValueChangeFinished = { useFounderColor(Color.hsv(hue, 0.85f, 1f).toArgb().toLong() and 0xFFFFFFFFL) },
                        valueRange = 0f..360f,
                    )
                    Text("Badge symbol")
                    Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                        listOf("★", "👑", "🦇", "⚡", "💎", "🎧", "🔥").forEach { symbol ->
                            FilterChip(Look.symbol == symbol, { Look.symbol = symbol }, { Text(symbol, color = Color.White) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Switch(Look.shine, { Look.shine = it })
                        Text("Gradient name")
                    }
                    OutlinedTextField(Look.title, { Look.title = it }, label = { Text("Your own title") }, singleLine = true)
                } else {
                    Text("🔒 Exclusive colours, any accent colour, glowing badge and your own title")
                    TextButton({ plans = true }) { Text("Get Founder") }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Switch(Look.badge, { Look.badge = it })
                    Text(if (badge == null) "Show badge (needs a plan)" else "Show badge")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!Look.gradient, { Look.gradient = false }, { Text("Solid", color = Color.White) })
                    FilterChip(Look.gradient, { Look.gradient = true }, { Text("Gradient", color = Color.White) })
                }
                if (badge != null) {
                    val clipboard = LocalClipboardManager.current
                    var copied by remember { mutableStateOf(false) }
                    TextButton({
                        val number = Membership.founderNumber()?.let { " #$it" } ?: ""
                        clipboard.setText(
                            AnnotatedString("${Look.name} · $badge$number on Alfred by Batcave. https://alfred-music.vercel.app/"),
                        )
                        copied = true
                    }) { Text(if (copied) "Copied. Paste it anywhere." else "Copy my supporter card") }
                }
                TextButton(onDismiss) { Text("Done") }
        },
    )
    if (plans) AlfredSupportDialog(onDismiss = { plans = false })
}

@Composable
fun CustomizeButton(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    var tools by remember { mutableStateOf(false) }
    Column(modifier) {
        TextButton({ tools = true }) { Text("🧰 Alfred tools") }
        TextButton({ open = true }, Modifier.guideTarget("customize")) { Text("Customize your look") }
    }
    if (tools) ToolsDialog(onDismiss = { tools = false })
    if (open) CustomizeDialog(onDismiss = { open = false })
}
