package com.example.securestoragelab.storage

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AeadKeyTemplates
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.security.GeneralSecurityException

object TinkEncryptionManager {
    private const val MASTER_KEY_URI = "android-keystore://my_tink_master_key"
    private const val KEYSET_NAME = "my_tink_keyset"
    private lateinit var aead: Aead

    @Throws(GeneralSecurityException::class)
    fun init(context: Context) {
        // Регистрируем все стандартные типы Aead (AES-GCM)
        AeadConfig.register()

        // Создаём менеджер ключей, который хранит ключ шифрования в Android Keystore
        val keysetManager = AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, context.packageName)
            .withKeyTemplate(AeadKeyTemplates.AES256_GCM)  // AES-256 GCM
            .withMasterKeyUri(MASTER_KEY_URI)   // используем Keystore
            .build()

        // Получаем Aead-примитив для шифрования/дешифрования
        val handle: KeysetHandle = keysetManager.keysetHandle
        aead = handle.getPrimitive(Aead::class.java)
    }

    @Throws(GeneralSecurityException::class)
    fun encrypt(plaintext: String, associatedData: String = ""): String {
        val plaintextBytes = plaintext.toByteArray(Charsets.UTF_8)
        val associatedDataBytes = associatedData.toByteArray(Charsets.UTF_8)
        val ciphertext = aead.encrypt(plaintextBytes, associatedDataBytes)
        return android.util.Base64.encodeToString(ciphertext, android.util.Base64.DEFAULT)
    }

    @Throws(GeneralSecurityException::class)
    fun decrypt(ciphertextBase64: String, associatedData: String = ""): String {
        val ciphertext = android.util.Base64.decode(ciphertextBase64, android.util.Base64.DEFAULT)
        val plaintextBytes = aead.decrypt(ciphertext, associatedData.toByteArray(Charsets.UTF_8))
        return String(plaintextBytes, Charsets.UTF_8)
    }
}