package com.alfred.shared.ui.membership

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.FilterChip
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
import com.alfred.shared.generated.resources.upi_qr
import com.alfred.shared.membership.BillingCycle
import com.alfred.shared.membership.MembershipTier
import com.alfred.shared.membership.Payee
import com.alfred.shared.membership.PaymentClaim
import com.alfred.shared.membership.Pricing
import com.alfred.shared.membership.SALES_OPEN
import com.alfred.shared.membership.claimMailto
import com.alfred.shared.membership.isValidUtr
import org.jetbrains.compose.resources.painterResource

private val Gold = Color(0xFFF59E0B)
private val Indigo = Color(0xFF6366F1)

private data class Plan(val tier: MembershipTier, val cycle: BillingCycle)

@Composable
fun AlfredSupportDialog(currentTier: MembershipTier, onDismiss: () -> Unit) {
    var seats by remember { mutableStateOf(1) }
    var chosen by remember { mutableStateOf<Plan?>(null) }
    var account by remember { mutableStateOf("") }
    var utr by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val uri = LocalUriHandler.current

    fun open(link: String, fallback: String) {
        message = runCatching { uri.openUri(link) }.fold({ "" }, { fallback })
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color(0xF2101018), contentColor = Color.White) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Support Alfred", style = MaterialTheme.typography.headlineSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                    Pricing.seats.forEach { count ->
                        FilterChip(seats == count, { seats = count }, { Text("${count}P", color = Color.White) })
                    }
                }
                val plans =
                    buildList {
                        if (currentTier == MembershipTier.FREE) {
                            add(Plan(MembershipTier.PREMIUM, BillingCycle.MONTHLY))
                            add(Plan(MembershipTier.PREMIUM, BillingCycle.YEARLY))
                        }
                        add(Plan(MembershipTier.LUXURY, BillingCycle.LIFETIME))
                    }
                plans.forEach { plan ->
                    val price = Pricing.price(plan.cycle, seats)
                    val luxury = plan.tier == MembershipTier.LUXURY
                    Surface(
                        onClick = { if (SALES_OPEN) chosen = plan },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (chosen == plan) Color(0x33FFFFFF) else Color(0x14FFFFFF),
                        contentColor = Color.White,
                        border = BorderStroke(1.dp, if (luxury) Gold else Indigo),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(if (luxury) "Founder Lifetime" else "Alfred Plus, ${plan.cycle.name.lowercase()}")
                            Text("₹${price.rupees}", style = MaterialTheme.typography.titleLarge)
                            price.anchor?.let { Text("Was ₹$it · save ₹${it - price.rupees}", color = Gold) }
                        }
                    }
                }
                if (!SALES_OPEN) {
                    Text("Paid plans are coming soon. Support is voluntary and unlocks nothing yet.", color = Gold)
                    Image(painterResource(Res.drawable.upi_qr), "UPI QR code", Modifier.size(220.dp))
                    Text("${Payee.NAME}\n${Payee.UPI_ID}")
                    Button({ open("upi://pay?pa=${Payee.UPI_ID}&cu=INR", "No UPI app found. Scan the QR with your phone.") }) {
                        Text("Open UPI app")
                    }
                }
                chosen?.let { plan ->
                    val amount = Pricing.price(plan.cycle, seats).rupees
                    Image(painterResource(Res.drawable.upi_qr), "UPI QR code", Modifier.size(220.dp))
                    Text("Pay ₹$amount to ${Payee.NAME}\n${Payee.UPI_ID}")
                    Button({ open(Payee.upiUri(amount), "No UPI app found. Scan the QR with your phone.") }) {
                        Text("Open UPI app")
                    }
                    OutlinedTextField(account, { account = it }, label = { Text("Your email") }, singleLine = true)
                    OutlinedTextField(utr, { utr = it }, label = { Text("12-digit UTR") }, singleLine = true)
                    Button(
                        onClick = {
                            val claim = PaymentClaim(account, utr, plan.tier, plan.cycle, seats)
                            open(claimMailto(claim), "Email your UTR and plan to ${Payee.EMAIL}")
                        },
                        enabled = "@" in account && isValidUtr(utr),
                    ) { Text("I've paid: email my claim") }
                }
                if (message.isNotEmpty()) Text(message, color = Gold)
                TextButton(onDismiss) { Text("Maybe later") }
            }
        }
    }
}
