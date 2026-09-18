package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun RateUsDialog(
    onOkay: () -> Unit,
    onMaybeLater: () -> Unit
) {
    val screenInfo = rememberScreenInfo()
    val isLandscape = screenInfo.isLandscape
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    val dialogPadding = if (isLandscape) 12.dp else 24.dp
    val contentPadding = if (isLandscape) 16.dp else 24.dp
    val starBadgeSize = if (isLandscape) 48.dp else 64.dp
    val starIconSize = if (isLandscape) 28.dp else 36.dp
    val maxDialogWidth = if (isLandscape) 520.dp else 420.dp

    Dialog(
        onDismissRequest = onMaybeLater,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(dialogPadding)
                .fillMaxWidth(0.92f)
                .widthIn(max = maxDialogWidth)
                .heightIn(max = screenHeight * 0.88f),
            shape = RoundedCornerShape(24.dp),
            color = PremiumTheme.colors.surface,
            border = BorderStroke(1.dp, PremiumTheme.colors.border),
            shadowElevation = PremiumElevation.Level3
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Scrollable Content Region
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Gold Star Glow Badge
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                        modifier = Modifier.size(starBadgeSize)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(starBadgeSize * 0.75f)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFFFD700).copy(alpha = 0.4f),
                                                Color.Transparent
                                            )
                                        ),
                                        shape = CircleShape
                                    )
                            )
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF57F17),
                                modifier = Modifier.size(starIconSize)
                            )
                        }
                    }

                    Spacer(Modifier.height(if (isLandscape) 10.dp else 18.dp))

                    // Title
                    Text(
                        text = stringResource(R.string.rate_us_title),
                        style = PremiumTheme.typography.title.copy(fontSize = if (isLandscape) 17.sp else 19.sp),
                        fontWeight = FontWeight.Bold,
                        color = PremiumTheme.colors.primaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(if (isLandscape) 6.dp else 10.dp))

                    // Description
                    Text(
                        text = stringResource(R.string.rate_us_description),
                        style = PremiumTheme.typography.body.copy(fontSize = 13.sp, lineHeight = 19.sp),
                        color = PremiumTheme.colors.secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(Modifier.height(if (isLandscape) 14.dp else 24.dp))

                // Action Buttons Region
                if (isLandscape) {
                    // Landscape Row layout: [ Maybe Later ] [ Rate Us ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Maybe Later Button
                        OutlinedButton(
                            onClick = onMaybeLater,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PremiumTheme.colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PremiumTheme.colors.secondaryText
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.rate_us_action_later),
                                style = PremiumTheme.typography.label.copy(fontSize = 13.sp),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        // Rate Us / Okay Button
                        Button(
                            onClick = onOkay,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PremiumBrandColors.ElectricalBlue,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.rate_us_action_ok),
                                style = PremiumTheme.typography.label.copy(fontSize = 14.sp),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    // Portrait Column layout: [ Rate Us ] above [ Maybe Later ]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Rate Us / Okay Button
                        Button(
                            onClick = onOkay,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PremiumBrandColors.ElectricalBlue,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.rate_us_action_ok),
                                style = PremiumTheme.typography.label.copy(fontSize = 15.sp),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Maybe Later Button
                        OutlinedButton(
                            onClick = onMaybeLater,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PremiumTheme.colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PremiumTheme.colors.secondaryText
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.rate_us_action_later),
                                style = PremiumTheme.typography.label.copy(fontSize = 14.sp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
