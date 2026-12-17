package com.dirzaaulia.loottrack.auth

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val SESSION_KEY = "loottrack-auth-session"
private const val KEYSTORE = "AndroidKeyStore"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val TAG_BITS = 128
private const val KEY_BITS = 256
private const val IV_BYTES = 12

internal fun encryptSession(value: ByteArray): ByteArray {
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, sessionKey())
    require(cipher.iv.size == IV_BYTES)
    return cipher.iv + cipher.doFinal(value)
}

internal fun decryptSession(value: ByteArray): ByteArray {
    require(value.size > IV_BYTES)
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, sessionKey(), GCMParameterSpec(TAG_BITS, value.copyOfRange(0, IV_BYTES)))
    return cipher.doFinal(value.copyOfRange(IV_BYTES, value.size))
}

private fun sessionKey(): SecretKey {
    val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
    (store.getKey(SESSION_KEY, null) as? SecretKey)?.let { return it }
    return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(
            KeyGenParameterSpec.Builder(
                SESSION_KEY,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_BITS).build(),
        )
    }.generateKey()
}
