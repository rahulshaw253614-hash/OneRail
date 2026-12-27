package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.oneRailDataStore: DataStore<Preferences> by preferencesDataStore(name = "onerail_prefs")

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "EN"),
    HINDI("hi", "हिं");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == HINDI.code) HINDI else ENGLISH
    }
}

class LanguagePreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")

    val languageFlow: Flow<AppLanguage> = context.oneRailDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.oneRailDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }
}
