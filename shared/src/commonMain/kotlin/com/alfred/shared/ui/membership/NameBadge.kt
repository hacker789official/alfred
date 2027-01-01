package com.alfred.shared.ui.membership

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.alfred.shared.membership.Membership
import com.alfred.shared.membership.MembershipTier
import com.alfred.shared.settings.Settings

/** The person's name with the plan badge underneath. Founders glow and may add their own title. */
@Composable
fun NameBadge(modifier: Modifier = Modifier) {
    val name = Look.name.ifBlank { Settings.shared.accountName }
    if (name.isBlank()) return
    val tier = Membership.tier()
    val glow = rememberInfiniteTransition().animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
    )
    Column(modifier) {
        val base = MaterialTheme.typography.labelLarge
        val shine = tier == MembershipTier.LUXURY && Look.shine
        Text(
            name,
            style = if (shine) base.copy(brush = Brush.horizontalGradient(listOf(Look.accent, Color.White))) else base,
            maxLines = 1,
        )
        val badge = supporterBadge(tier)
        if (Look.badge && badge != null) {
            val founder = tier == MembershipTier.LUXURY
            val own = if (founder && Look.title.isNotBlank()) " · ${Look.title}" else ""
            val number = Membership.founderNumber()?.let { " #$it" } ?: ""
            val shown = if (founder && Look.symbol.isNotEmpty()) "${Look.symbol} Founder" else badge
            Text(
                shown + number + own,
                // Read in the layer block, so the glow redraws without recomposing every frame.
                modifier = if (founder) Modifier.graphicsLayer { alpha = glow.value } else Modifier,
                color = Look.accent,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}
