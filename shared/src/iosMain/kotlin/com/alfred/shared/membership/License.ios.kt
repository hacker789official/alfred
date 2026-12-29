package com.alfred.shared.membership

// Paid unlocking is not offered on iOS.
actual fun verifyRsa(publicKey: ByteArray, data: ByteArray, signature: ByteArray): Boolean = false
