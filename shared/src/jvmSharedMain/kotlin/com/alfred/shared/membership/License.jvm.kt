package com.alfred.shared.membership

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

actual fun verifyRsa(publicKey: ByteArray, data: ByteArray, signature: ByteArray): Boolean =
    Signature.getInstance("SHA256withRSA").run {
        initVerify(KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(publicKey)))
        update(data)
        verify(signature)
    }
