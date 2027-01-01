@file:OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class, kotlin.time.ExperimentalTime::class)

package com.alfred.shared.membership

import com.alfred.shared.settings.Settings
import kotlin.io.encoding.Base64
import kotlin.time.Clock

expect fun verifyRsa(publicKey: ByteArray, data: ByteArray, signature: ByteArray): Boolean

private val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

/** Key format: ALF1.payload.signature, payload being "TIER|expiresAtMillis or 0|email". */
fun readLicense(key: String, publicKey: String = LICENSE_PUBLIC_KEY): Subscription? =
    runCatching {
        val parts = key.trim().split(".")
        require(parts.size == 3 && parts[0] == "ALF1" && publicKey.isNotEmpty())
        val payload = base64.decode(parts[1])
        require(verifyRsa(Base64.decode(publicKey), payload, base64.decode(parts[2])))
        val fields = payload.decodeToString().split("|")
        val expires = fields[1].toLong()
        Subscription(MembershipTier.valueOf(fields[0]), if (expires == 0L) null else expires)
    }.getOrNull()

object Membership {
    /** The number signed into a Founder key, or null if it has none. */
    fun founderNumber(): Int? {
        if (tier() != MembershipTier.LUXURY) return null
        return runCatching {
            base64.decode(Settings.shared.licenseKey.split(".")[1]).decodeToString().split("|")[3].toInt()
        }.getOrNull()
    }

    /** Writes nothing, so composition and background threads can both call it. */
    fun tier(): MembershipTier {
        val now = Clock.System.now().toEpochMilliseconds()
        val seen = maxOf(now, Settings.shared.licenseLastSeen)
        return readLicense(Settings.shared.licenseKey)?.activeTier(now, seen) ?: MembershipTier.FREE
    }

    /** Remembers the latest time seen. Call on the UI thread, never during composition. */
    private fun recordSeen() {
        val now = Clock.System.now().toEpochMilliseconds()
        if (now > Settings.shared.licenseLastSeen) Settings.shared.licenseLastSeen = now
    }

    fun allows(theme: AlfredTheme) = tier().ordinal >= theme.tier.ordinal

    fun activate(key: String): Boolean {
        if (readLicense(key) == null) return false
        Settings.shared.licenseKey = key.trim()
        recordSeen()
        return tier() != MembershipTier.FREE
    }

    /** Removes a paid theme once it is no longer covered. */
    fun enforce() {
        recordSeen()
        if (Settings.shared.selectedThemeColor == Settings.shared.founderColor && tier() != MembershipTier.LUXURY) {
            if (Settings.shared.founderColor != 0L) Settings.shared.selectedThemeColor = 0L
        }
        val active = AlfredTheme.entries.firstOrNull { it.color == Settings.shared.selectedThemeColor }
        if (active != null && !allows(active)) Settings.shared.selectedThemeColor = 0L
    }
}
