package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.stringCacheDataStore by preferencesDataStore(name = "string_cache")

object DS {
    private lateinit var dataStore: DataStore<Preferences>

    internal fun init(context: Context) {
        dataStore = context.applicationContext.stringCacheDataStore
    }

    suspend fun setString(key: String, value: String) {
        val preferenceKey = stringPreferencesKey(key)
        dataStore.edit { preferences ->
            preferences[preferenceKey] = value
        }
    }

    suspend fun getString(key: String, defaultValue: String? = null): String? =
        dataStore.data.first()[stringPreferencesKey(key)] ?: defaultValue
}
