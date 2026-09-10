package com.mncdev.electricalcalculatorpro

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.userStore: DataStore<Preferences> by preferencesDataStore(name = "voltcalc_user")

class UserPreferences(private val context: Context) {
    private val pinnedKey = stringPreferencesKey("pinned")
    private val languageKey = stringPreferencesKey("app_language")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")

    val pinnedFlow: Flow<List<String>> = context.userStore.data.map { prefs ->
        val json = prefs[pinnedKey] ?: "[]"
        val arr = JSONArray(json)
        (0 until arr.length()).map { arr.getString(it) }
    }

    val languageFlow: Flow<String> = context.userStore.data.map { prefs ->
        prefs[languageKey] ?: ""
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.userStore.data.map { prefs ->
        prefs[onboardingCompletedKey] ?: false
    }

    suspend fun togglePinned(screenName: String) {
        context.userStore.edit { prefs ->
            val existing = prefs[pinnedKey] ?: "[]"
            val arr = JSONArray(existing)
            val idx = (0 until arr.length()).indexOfFirst { arr.getString(it) == screenName }
            if (idx >= 0) arr.remove(idx) else arr.put(screenName)
            prefs[pinnedKey] = arr.toString()
        }
    }

    suspend fun setLanguage(tag: String) {
        context.userStore.edit { prefs ->
            if (tag.isBlank()) {
                prefs.remove(languageKey)
            } else {
                prefs[languageKey] = tag
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        context.userStore.edit { prefs ->
            prefs[onboardingCompletedKey] = completed
        }
    }
}
