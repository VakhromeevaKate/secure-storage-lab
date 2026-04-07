package com.example.securestoragelab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securestoragelab.storage.DataStoreManager
import com.example.securestoragelab.storage.SharedPrefsManager
import com.example.securestoragelab.storage.TinkEncryptionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.security.GeneralSecurityException

class StorageViewModel : ViewModel() {

    val emailFlow: Flow<String?> = DataStoreManager.getEmailFlow()

    // SharedPreferences (синхронно)
    fun saveUsernameSharedPrefs(username: String) {
        SharedPrefsManager.saveUsername(username)
    }

    fun loadUsernameSharedPrefs(): String? {
        return SharedPrefsManager.getUsername()
    }

    // DataStore (асинхронно)
    fun saveEmailDataStore(email: String) {
        viewModelScope.launch {
            DataStoreManager.saveEmail(email)
        }
    }

    // Tink шифрование
    fun encryptData(plainText: String): String {
        return try {
            TinkEncryptionManager.encrypt(plainText)
        } catch (e: GeneralSecurityException) {
            e.printStackTrace()
            "Ошибка шифрования: ${e.message}"
        }
    }

    fun decryptData(cipherText: String): String {
        return try {
            TinkEncryptionManager.decrypt(cipherText)
        } catch (e: GeneralSecurityException) {
            e.printStackTrace()
            "Ошибка дешифрования: ${e.message}"
        }
    }
}