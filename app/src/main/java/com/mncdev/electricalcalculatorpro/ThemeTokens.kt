package com.mncdev.electricalcalculatorpro

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── 1. Brand Palette Tokens ────────────────────────────────────────────────
object PremiumBrandColors {
    val ElectricalBlue = Color(0xFF0B57D0)
    val ElectricCyan = Color(0xFF00A8E8)
    val EngineeringAmber = Color(0xFFF5A900)
    val WarmGold = Color(0xFFFFB800)
    val SuccessGreen = Color(0xFF20A464)
    val WarningAmber = Color(0xFFF59E0B)
    val ErrorRed = Color(0xFFDC4C4C)
}

// ─── 2. Light Theme Colors ──────────────────────────────────────────────────
object PremiumLightColors {
    val Background = Color(0xFFF5F8FC)
    val Surface = Color(0xFFFFFFFF)
    val SoftBlueSurface = Color(0xFFEEF5FF)
    val ElevatedSurface = Color(0xFFFFFFFF)
    val PrimaryText = Color(0xFF102033)
    val SecondaryText = Color(0xFF536579)
    val TertiaryText = Color(0xFF718096)
    val Border = Color(0xFFD0E1F9)
    val GlassSurface = Color(0xCCFFFFFF)
    val GlassBorder = Color(0x400B57D0)
}

// ─── 3. Dark Theme Colors ───────────────────────────────────────────────────
object PremiumDarkColors {
    val Background = Color(0xFF07111F)
    val Surface = Color(0xFF0D1B2A)
    val SoftBlueSurface = Color(0xFF102C45)
    val ElevatedSurface = Color(0xFF11263A)
    val PrimaryText = Color(0xFFF5F9FF)
    val SecondaryText = Color(0xFFB6C4D4)
    val TertiaryText = Color(0xFF8193A7)
    val Border = Color(0xFF1A385C)
    val GlassSurface = Color(0xCC0D1B2A)
    val GlassBorder = Color(0x4000A8E8)
}

// ─── 4. Reusable Gradients ─────────────────────────────────────────────────
object PremiumGradients {
    val Primary = Brush.linearGradient(
        colors = listOf(PremiumBrandColors.ElectricalBlue, PremiumBrandColors.ElectricCyan)
    )
    val Secondary = Brush.linearGradient(
        colors = listOf(PremiumBrandColors.EngineeringAmber, PremiumBrandColors.WarmGold)
    )
    val DarkHero = Brush.linearGradient(
        colors = listOf(
            Color(0xFF07111F),
            PremiumBrandColors.ElectricalBlue,
            Color(0x3300A8E8)
        )
    )
}

// ─── 5. Spacing Scale ──────────────────────────────────────────────────────
object PremiumSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

// ─── 6. Corner Radii Scale ─────────────────────────────────────────────────
object PremiumRadius {
    val small: Dp = 12.dp
    val standard: Dp = 18.dp
    val elevated: Dp = 20.dp
    val hero: Dp = 24.dp
    val major: Dp = 28.dp
}

// ─── 7. Elevation Tokens ───────────────────────────────────────────────────
object PremiumElevation {
    val Level0: Dp = 0.dp
    val Level1: Dp = 2.dp
    val Level2: Dp = 4.dp
    val Level3: Dp = 8.dp
}

// ─── 8. Glass Tokens ───────────────────────────────────────────────────────
@Immutable
data class GlassTokens(
    val surfaceColor: Color,
    val borderColor: Color,
    val borderWidth: Dp = 1.dp,
    val elevation: Dp = PremiumElevation.Level1,
    val fillAlpha: Float = 0.8f
)

// ─── 9. Semantic Status Tokens ─────────────────────────────────────────────
@Immutable
data class SemanticStatus(
    val passColor: Color = PremiumBrandColors.SuccessGreen,
    val warningColor: Color = PremiumBrandColors.WarningAmber,
    val errorColor: Color = PremiumBrandColors.ErrorRed
)

// ─── 10. Semantic Premium Colors Container ─────────────────────────────────
@Immutable
data class PremiumColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val softBlueSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val border: Color,
    val primary: Color = PremiumBrandColors.ElectricalBlue,
    val secondary: Color = PremiumBrandColors.ElectricCyan,
    val accent: Color = PremiumBrandColors.EngineeringAmber,
    val glass: GlassTokens,
    val status: SemanticStatus = SemanticStatus()
)

// ─── 11. Custom Typography Roles ───────────────────────────────────────────
@Immutable
data class PremiumTypographyTokens(
    val display: TextStyle = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold, lineHeight = 44.sp),
    val headline: TextStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    val title: TextStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
    val body: TextStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp),
    val label: TextStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp),
    val numericResult: TextStyle = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold, lineHeight = 44.sp),
    val formula: TextStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp),
    val technicalCaption: TextStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp)
)

// ─── 12. Composition Locals ────────────────────────────────────────────────
val LocalPremiumColors = staticCompositionLocalOf {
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
        glass = GlassTokens(PremiumLightColors.GlassSurface, PremiumLightColors.GlassBorder)
    )
}

val LocalPremiumTypography = staticCompositionLocalOf { PremiumTypographyTokens() }

// Convenient accessor object
object PremiumTheme {
    val colors: PremiumColors
        @androidx.compose.runtime.Composable
        @ReadOnlyComposable
        get() = LocalPremiumColors.current

    val typography: PremiumTypographyTokens
        @androidx.compose.runtime.Composable
        @ReadOnlyComposable
        get() = LocalPremiumTypography.current

    val spacing: PremiumSpacing get() = PremiumSpacing
    val radius: PremiumRadius get() = PremiumRadius
    val elevation: PremiumElevation get() = PremiumElevation
    val gradients: PremiumGradients get() = PremiumGradients
}
