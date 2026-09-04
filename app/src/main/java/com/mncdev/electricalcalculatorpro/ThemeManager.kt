package com.mncdev.electricalcalculatorpro

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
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

// ─── Authoritative Premium UI 2.0 Material 3 Color Schemes ─────────────────

private val PremiumLightColorScheme = lightColorScheme(
    primary = PremiumBrandColors.ElectricalBlue,
    onPrimary = Color.White,
    primaryContainer = PremiumLightColors.SoftBlueSurface,
    onPrimaryContainer = PremiumLightColors.PrimaryText,
    secondary = PremiumBrandColors.ElectricCyan,
    onSecondary = Color.White,
    secondaryContainer = PremiumLightColors.SoftBlueSurface,
    onSecondaryContainer = PremiumLightColors.PrimaryText,
    tertiary = PremiumBrandColors.EngineeringAmber,
    onTertiary = PremiumLightColors.PrimaryText,
    tertiaryContainer = Color(0xFFFFF7E6),
    onTertiaryContainer = PremiumLightColors.PrimaryText,
    background = PremiumLightColors.Background,
    onBackground = PremiumLightColors.PrimaryText,
    surface = PremiumLightColors.Surface,
    onSurface = PremiumLightColors.PrimaryText,
    surfaceVariant = PremiumLightColors.SoftBlueSurface,
    onSurfaceVariant = PremiumLightColors.SecondaryText,
    outline = PremiumLightColors.Border,
    outlineVariant = PremiumLightColors.TertiaryText,
    error = PremiumBrandColors.ErrorRed
)

private val PremiumDarkColorScheme = darkColorScheme(
    primary = PremiumBrandColors.ElectricCyan,
    onPrimary = Color(0xFF07111F),
    primaryContainer = PremiumDarkColors.SoftBlueSurface,
    onPrimaryContainer = PremiumDarkColors.PrimaryText,
    secondary = PremiumBrandColors.ElectricalBlue,
    onSecondary = Color.White,
    secondaryContainer = PremiumDarkColors.ElevatedSurface,
    onSecondaryContainer = PremiumDarkColors.PrimaryText,
    tertiary = PremiumBrandColors.EngineeringAmber,
    onTertiary = Color(0xFF07111F),
    tertiaryContainer = Color(0xFF2E2200),
    onTertiaryContainer = PremiumDarkColors.PrimaryText,
    background = PremiumDarkColors.Background,
    onBackground = PremiumDarkColors.PrimaryText,
    surface = PremiumDarkColors.Surface,
    onSurface = PremiumDarkColors.PrimaryText,
    surfaceVariant = PremiumDarkColors.SoftBlueSurface,
    onSurfaceVariant = PremiumDarkColors.SecondaryText,
    outline = PremiumDarkColors.Border,
    outlineVariant = PremiumDarkColors.TertiaryText,
    error = PremiumBrandColors.ErrorRed
)

@Composable
fun ElectricalCalculatorTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val darkTheme = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) PremiumDarkColorScheme else PremiumLightColorScheme

    val premiumColors = if (darkTheme) {
        PremiumColors(
            isDark = true,
            background = PremiumDarkColors.Background,
            surface = PremiumDarkColors.Surface,
            elevatedSurface = PremiumDarkColors.ElevatedSurface,
            softBlueSurface = PremiumDarkColors.SoftBlueSurface,
            primaryText = PremiumDarkColors.PrimaryText,
            secondaryText = PremiumDarkColors.SecondaryText,
            tertiaryText = PremiumDarkColors.TertiaryText,
            border = PremiumDarkColors.Border,
            glass = GlassTokens(
                surfaceColor = PremiumDarkColors.GlassSurface,
                borderColor = PremiumDarkColors.GlassBorder,
                borderWidth = 1.dp,
                elevation = PremiumElevation.Level1
            )
        )
    } else {
        PremiumColors(
            isDark = false,
            background = PremiumLightColors.Background,
            surface = PremiumLightColors.Surface,
            elevatedSurface = PremiumLightColors.ElevatedSurface,
            softBlueSurface = PremiumLightColors.SoftBlueSurface,
            primaryText = PremiumLightColors.PrimaryText,
            secondaryText = PremiumLightColors.SecondaryText,
            tertiaryText = PremiumLightColors.TertiaryText,
            border = PremiumLightColors.Border,
            glass = GlassTokens(
                surfaceColor = PremiumLightColors.GlassSurface,
                borderColor = PremiumLightColors.GlassBorder,
                borderWidth = 1.dp,
                elevation = PremiumElevation.Level1
            )
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape(PremiumRadius.small),
        medium = RoundedCornerShape(PremiumRadius.standard),
        large = RoundedCornerShape(PremiumRadius.elevated),
        extraLarge = RoundedCornerShape(PremiumRadius.hero)
    )

    val typographyTokens = PremiumTypographyTokens()

    CompositionLocalProvider(
        LocalPremiumColors provides premiumColors,
        LocalPremiumTypography provides typographyTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            shapes = shapes,
            content = content
        )
    }
}
