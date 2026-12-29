package com.alfred.shared.ui.membership

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alfred.shared.generated.resources.Res
import com.alfred.shared.generated.resources.theme_crimson
import com.alfred.shared.generated.resources.theme_emerald
import com.alfred.shared.generated.resources.theme_gold
import com.alfred.shared.generated.resources.theme_midnight
import com.alfred.shared.generated.resources.theme_violet
import com.alfred.shared.generated.resources.upi_qr
import com.alfred.shared.membership.AlfredTheme
import com.alfred.shared.membership.BillingCycle
import com.alfred.shared.membership.Membership
import com.alfred.shared.membership.Creator
import com.alfred.shared.membership.MembershipTier
import com.alfred.shared.membership.Payee
import com.alfred.shared.membership.PaymentClaim
import com.alfred.shared.membership.Pricing
import com.alfred.shared.membership.SALES_OPEN
import com.alfred.shared.membership.claimMailto
import com.alfred.shared.membership.isValidUtr
import com.alfred.shared.settings.Settings
import org.jetbrains.compose.resources.painterResource

private val Gold = Color(0xFFF59E0B)

fun supporterBadge(tier: MembershipTier): String? =
    when (tier) {
        MembershipTier.FREE -> null
        MembershipTier.PREMIUM -> "✦ Supporter"
        MembershipTier.LUXURY -> "★ Founder"
    }

@Composable
fun AlfredSupportDialog(onDismiss: () -> Unit) {
    var cycle by remember { mutableStateOf(BillingCycle.YEARLY) }
    var paying by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var payer by remember { mutableStateOf("") }
    var utr by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf(Membership.tier()) }
    val uri = LocalUriHandler.current
    fun open(link: String, fallback: String) {
        message = runCatching { uri.openUri(link) }.fold({ "" }, { fallback })
    }
    val lifetime = cycle == BillingCycle.LIFETIME
    val plan = if (lifetime) MembershipTier.LUXURY else MembershipTier.PREMIUM
    val price = Pricing.price(cycle, 1).rupees

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFF0B0B10), contentColor = Color.White) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Alfred Premium", style = MaterialTheme.typography.headlineSmall)
                supporterBadge(tier)?.let { Text(it, color = Gold) }
                Text("Pick your plan", style = MaterialTheme.typography.titleMedium)
                BillingCycle.entries.forEach { option ->
                    val founder = option == BillingCycle.LIFETIME
                    val accent = if (founder) Gold else if (option == BillingCycle.YEARLY) Color(0xFF9B7BFF) else Color(0xFF4DA3FF)
                    val cost = Pricing.price(option, 1).rupees
                    Column(
                        Modifier.fillMaxWidth().background(Color(0xFF1C1C22), RoundedCornerShape(12.dp)).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            if (founder) "Founder" else "Plus ${option.name.lowercase().replaceFirstChar { it.uppercase() }}",
                            color = accent,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        val period = if (founder) " once" else if (option == BillingCycle.MONTHLY) " for 31 days" else " for 1 year"
                        Text("₹$cost$period")
                        Text(if (founder) "• All five themes\n• Founder badge" else "• Violet, Midnight and Emerald themes\n• Supporter badge")
                        Text("• One person. No automatic renewal.")
                        if (SALES_OPEN) {
                            Button(
                                onClick = { cycle = option; paying = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            ) { Text(if (founder) "Get Founder" else "Get Plus") }
                        }
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
                    AlfredTheme.entries.forEach { theme ->
                        val art =
                            when (theme) {
                                AlfredTheme.VIOLET -> Res.drawable.theme_violet
                                AlfredTheme.MIDNIGHT -> Res.drawable.theme_midnight
                                AlfredTheme.EMERALD -> Res.drawable.theme_emerald
                                AlfredTheme.CRIMSON -> Res.drawable.theme_crimson
                                AlfredTheme.FOUNDER_GOLD -> Res.drawable.theme_gold
                            }
                        Column(
                            Modifier.clickable {
                                if (Membership.allows(theme)) {
                                    Settings.shared.dynamicTheme = false
                                    Settings.shared.selectedThemeColor = theme.color
                                } else {
                                    message = "${theme.title} is locked"
                                }
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(painterResource(art), theme.title, Modifier.size(84.dp))
                            Text(theme.title, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (!SALES_OPEN) Text("Sales open soon.", color = Gold)
                if (SALES_OPEN && paying) {
                    Image(painterResource(Res.drawable.upi_qr), "UPI QR code", Modifier.size(200.dp))
                    Text("Pay ₹$price to ${Payee.NAME}\n${Payee.UPI_ID}")
                    Button({ open(Payee.upiUri(price), "Scan the QR with your phone.") }) { Text("Open UPI app") }
                    OutlinedTextField(email, { email = it }, label = { Text("Your email") }, singleLine = true)
                    OutlinedTextField(payer, { payer = it }, label = { Text("UPI ID you paid from") }, singleLine = true)
                    OutlinedTextField(utr, { utr = it }, label = { Text("12-digit UTR") }, singleLine = true)
                    Button(
                        onClick = {
                            val claim = PaymentClaim(email, payer, utr, plan, cycle, 1)
                            open(claimMailto(claim), "Email your UTR to ${Payee.EMAIL}")
                        },
                        enabled = "@" in email && "@" in payer && isValidUtr(utr),
                    ) { Text("Email my screenshot and UPI ID") }
                }
                OutlinedTextField(key, { key = it }, label = { Text("Have a key? Paste it") }, singleLine = true)
                TextButton({
                    message = if (Membership.activate(key)) "Unlocked. Thank you!" else "That key is invalid or expired"
                    tier = Membership.tier()
                }) { Text("Activate") }
                if (message.isNotEmpty()) Text(message, color = Gold)
                TextButton({ open(Creator.GITHUB, Creator.GITHUB) }) { Text("Created by ${Creator.NAME} · GitHub") }
                TextButton(onDismiss) { Text("Close") }
            }
        }
    }
}
