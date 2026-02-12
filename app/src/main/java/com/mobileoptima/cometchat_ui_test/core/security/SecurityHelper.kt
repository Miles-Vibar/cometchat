package com.mobileoptima.calldialer.core.security

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class SecurityHelper(secretKey: ByteArray) {
    private val algorithm = "AES/CBC/PKCS5Padding"
    private val key = SecretKeySpec(secretKey, "AES")
    private val ivSpec = IvParameterSpec(ByteArray(16))

    fun decrypt(cipherArray: ByteArray): String {
        val cipher = Cipher.getInstance(algorithm)
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec)
        val plainText = cipher.doFinal(Base64.getDecoder().decode(cipherArray))
        return String(plainText)
    }

    fun encrypt(inputText: String): ByteArray {
        val cipher = Cipher.getInstance(algorithm)
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec)
        val cipherText = cipher.doFinal(inputText.toByteArray())
        return Base64.getEncoder().encodeToString(cipherText).let {
            println("Cipher Text: $it")
            println("Bytes: ${it.toByteArray().contentToString()}")
            it.toByteArray()
        }
    }
}