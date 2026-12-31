package com.alfred.shared.membership

enum class MembershipTier { FREE, PREMIUM, LUXURY }

enum class BillingCycle { MONTHLY, YEARLY, LIFETIME }

data class Price(val rupees: Int, val anchor: Int? = null)

object Pricing {
    val seats = 1..6
    private val monthly = listOf(49, 99, 149, 199, 249, 299)
    private val yearly = listOf(499, 999, 1499, 1899, 2399, 2899)
    private val lifetime = listOf(3499, 6499, 9499, 11899, 14899, 17899)

    fun price(cycle: BillingCycle, seatCount: Int): Price {
        require(seatCount in seats)
        val table =
            when (cycle) {
                BillingCycle.MONTHLY -> monthly
                BillingCycle.YEARLY -> yearly
                BillingCycle.LIFETIME -> lifetime
            }
        val rupees = table[seatCount - 1]
        val discounted = cycle != BillingCycle.MONTHLY && seatCount >= 4
        return Price(rupees, if (discounted) rupees + 600 else null)
    }
}

data class Entitlements(val tier: MembershipTier = MembershipTier.FREE, val seatCount: Int = 1) {
    val paid get() = tier != MembershipTier.FREE
    val luxury get() = tier == MembershipTier.LUXURY
    val downloadLimit: Int?
        get() =
            when (tier) {
                MembershipTier.FREE -> FREE_DOWNLOAD_LIMIT
                MembershipTier.PREMIUM -> PREMIUM_DOWNLOAD_LIMIT
                MembershipTier.LUXURY -> null
            }
    val batchPlaylistDownload get() = luxury
    val canHostListenTogether get() = paid
    val customRoomCodes get() = luxury

    /** The larger of the stored counter and the files on disk wins, so resetting one is not enough. */
    fun canDownload(counter: Int, filesOnDisk: Int): Boolean = downloadLimit?.let { maxOf(counter, filesOnDisk) < it } ?: true

    companion object {
        const val FREE_DOWNLOAD_LIMIT = 20
        const val PREMIUM_DOWNLOAD_LIMIT = 200
    }
}

fun isMilestone(songsPlayed: Int): Boolean = songsPlayed == 10 || (songsPlayed >= 100 && songsPlayed % 100 == 0)

/** Call between tracks. */
fun shouldShowMilestone(songsPlayed: Int, lastShown: Int, tier: MembershipTier): Boolean =
    tier != MembershipTier.LUXURY && songsPlayed != lastShown && isMilestone(songsPlayed)

/** Keep false until a buyer can actually unlock what they paid for. */
val SALES_OPEN = LICENSE_PUBLIC_KEY.isNotEmpty()

object Payee {
    const val UPI_ID = "coolboy25.arnav@fam"
    const val NAME = "Arnav Amit Rana"
    const val EMAIL = "arnavrana.dev@gmail.com"

    fun upiUri(rupees: Int) = "upi://pay?pa=$UPI_ID&pn=Arnav%20Amit%20Rana&cu=INR&am=$rupees"
}

private val utrPattern = Regex("\\d{12}")
private val licensePattern = Regex("ALF(-[A-Z0-9]{4}){3}")

fun isValidUtr(value: String) = utrPattern.matches(value.trim())

fun isValidLicenseKey(value: String) = licensePattern.matches(value.trim().uppercase())
