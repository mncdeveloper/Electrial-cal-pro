package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Stable
class ScreenInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val isCompact: Boolean,
    val isMedium: Boolean,
    val isExpanded: Boolean,
) {
    val isLandscape: Boolean get() = widthDp > heightDp
    val horizontalPadding: Dp get() = when {
        isExpanded -> 48.dp
        isMedium -> 32.dp
        else -> 20.dp
    }
    val contentSpacing: Dp get() = when {
        isExpanded -> 20.dp
        else -> 14.dp
    }
    val cardMinHeight: Dp get() = when {
        isCompact -> 130.dp
        else -> 142.dp
    }
    val gridColumns: Int get() = when {
        isExpanded -> 4
        isMedium -> 3
        else -> 2
    }
    val drawerWidth: Dp get() = when {
        isExpanded -> 360.dp
        else -> 300.dp
    }
    val quickActionCardWidth: Dp get() = when {
        isExpanded -> 180.dp
        else -> 140.dp
    }
}

@Composable
fun rememberScreenInfo(): ScreenInfo {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.dp
    return ScreenInfo(
        widthDp = width,
        heightDp = config.screenHeightDp.dp,
        isCompact = width < 600.dp,
        isMedium = width in 600.dp..839.dp,
        isExpanded = width >= 840.dp
    )
}

@Composable
fun Modifier.systemBarsPaddingSafe(): Modifier {
    val insets = WindowInsets.systemBars.asPaddingValues()
    return this.padding(insets)
}
