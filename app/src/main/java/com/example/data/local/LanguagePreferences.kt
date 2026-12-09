package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(name = "mobile_bazar_settings")

class LanguagePreferences(private val context: Context) {
    private val keyPreferredLanguage = stringPreferencesKey("preferred_language")

    val languageFlow: Flow<AppLanguage> = context.languageDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            AppLanguage.fromRaw(prefs[keyPreferredLanguage])
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.languageDataStore.edit { prefs ->
            prefs[keyPreferredLanguage] = language.code
        }
    }
}
