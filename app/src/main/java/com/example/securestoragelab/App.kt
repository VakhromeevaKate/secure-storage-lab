package com.example.securestoragelab

import android.app.Application
import com.example.securestoragelab.storage.DataStoreManager
import com.example.securestoragelab.storage.SharedPrefsManager
import com.example.securestoragelab.storage.TinkEncryptionManager
import java.security.GeneralSecurityException

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPrefsManager.init(this)
        DataStoreManager.init(this)
        try {
            TinkEncryptionManager.init(this)
        } catch (e: GeneralSecurityException) {
            e.printStackTrace()
            // В реальном приложении можно показать ошибку
        }
    }
}