package com.mncdev.electricalcalculatorpro

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "voltcalc_prefs")

enum class ThemeMode { LIGHT, DARK, SYSTEM }

class ThemeManager(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")

    val themeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[themeKey]) {
            "dark" -> ThemeMode.DARK
            "system" -> ThemeMode.SYSTEM
            else -> ThemeMode.LIGHT
        }
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeKey] = mode.name.lowercase() }
    }
}

private val FallbackAmber = Color(0xFFE7A900)
private val FallbackBlue = Color(0xFF0B57D0)
private val FallbackDarkAmber = Color(0xFFFFC42E)

@Composable
fun ElectricalCalculatorTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val darkTheme = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = try {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } catch (_: Exception) {
        if (darkTheme) darkColorScheme(
            primary = FallbackDarkAmber,
            secondary = FallbackBlue,
            surface = Color(0xFF121212)
        ) else lightColorScheme(
            primary = FallbackAmber,
            secondary = FallbackBlue,
            background = Color(0xFFF6F7F8),
            surface = Color.White
        )
    }
    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp)
    )
    MaterialTheme(colorScheme = scheme, typography = Typography(), shapes = shapes, content = content)
}
