package com.mncdev.electricalcalculatorpro

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rateUsStore: DataStore<Preferences> by preferencesDataStore(name = "voltcalc_rate_us")

data class RateUsState(
    val completed: Boolean = false,
    val lastDismissedMs: Long = 0L,
    val visitedRoutes: Set<String> = emptySet(),
    val accumulatedUsageMs: Long = 0L
)

class RateUsPreferences(private val context: Context) {
    private val completedKey = booleanPreferencesKey("completed")
    private val lastDismissedMsKey = longPreferencesKey("last_dismissed_ms")
    private val visitedRoutesKey = stringSetPreferencesKey("visited_routes")
    private val accumulatedUsageMsKey = longPreferencesKey("accumulated_usage_ms")

    val stateFlow: Flow<RateUsState> = context.rateUsStore.data.map { prefs ->
        RateUsState(
            completed = prefs[completedKey] ?: false,
            lastDismissedMs = prefs[lastDismissedMsKey] ?: 0L,
            visitedRoutes = prefs[visitedRoutesKey] ?: emptySet(),
            accumulatedUsageMs = prefs[accumulatedUsageMsKey] ?: 0L
        )
    }

    suspend fun recordCalculatorVisit(route: String) {
        context.rateUsStore.edit { prefs ->
            val currentSet = prefs[visitedRoutesKey] ?: emptySet()
            if (route !in currentSet) {
                prefs[visitedRoutesKey] = currentSet + route
            }
        }
    }

    suspend fun addUsageTime(durationMs: Long) {
        if (durationMs <= 0L) return
        context.rateUsStore.edit { prefs ->
            val current = prefs[accumulatedUsageMsKey] ?: 0L
            prefs[accumulatedUsageMsKey] = current + durationMs
        }
    }

    suspend fun setDismissedTimestamp(timestampMs: Long) {
        context.rateUsStore.edit { prefs ->
            prefs[lastDismissedMsKey] = timestampMs
        }
    }

    suspend fun setCompleted(completed: Boolean = true) {
        context.rateUsStore.edit { prefs ->
            prefs[completedKey] = completed
        }
    }
}
