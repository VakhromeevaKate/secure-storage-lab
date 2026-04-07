package com.example.securestoragelab.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "my_datastore")

object DataStoreManager {
    private lateinit var context: Context
    private val KEY_EMAIL = stringPreferencesKey("email")

    fun init(ctx: Context) {
        context = ctx.applicationContext
    }

    suspend fun saveEmail(email: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_EMAIL] = email
        }
    }

    fun getEmailFlow(): Flow<String?> {
        return context.dataStore.data.map { prefs ->
            prefs[KEY_EMAIL]
        }
    }
}