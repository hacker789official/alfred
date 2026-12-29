package com.alfred.shared.membership

data class PaymentClaim(
    val account: String,
    val payerUpi: String,
    val utr: String,
    val tier: MembershipTier,
    val cycle: BillingCycle,
    val seatCount: Int,
)

/**
 * Implemented by a server-backed client. The server receives the Razorpay or Cashfree webhook,
 * checks the payment, and returns a signed licence. Signing keys stay on the server.
 */
interface LicenseClient {
    suspend fun redeem(key: String, account: String, deviceId: String): Result<String>
}

/** Until a server exists, claims are emailed and checked by hand. */
fun claimMailto(claim: PaymentClaim): String {
    val price = Pricing.price(claim.cycle, claim.seatCount).rupees
    val body =
        "Account: ${claim.account.trim()}\nPaid from UPI ID: ${claim.payerUpi.trim()}\nUTR: ${claim.utr.trim()}\n" +
            "Plan: ${claim.tier} ${claim.cycle} ${claim.seatCount}P\nAmount: Rs $price\n\nATTACH YOUR PAYMENT SCREENSHOT TO THIS EMAIL."
    return "mailto:${Payee.EMAIL}?subject=Alfred%20payment%20claim&body=${encode(body)}"
}

private fun encode(text: String): String =
    text.encodeToByteArray().joinToString("") { byte ->
        val c = byte.toInt().toChar()
        if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9') {
            c.toString()
        } else {
            "%" + (byte.toInt() and 0xFF).toString(16).padStart(2, '0').uppercase()
        }
    }
