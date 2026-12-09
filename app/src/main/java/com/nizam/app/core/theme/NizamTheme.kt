package com.nizam.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

val NizamPrimary = Color(0xFF1F6F5B)
val NizamOnPrimary = Color(0xFFFFFFFF)
val NizamPrimaryContainer = Color(0xFFD5EFE7)
val NizamOnPrimaryContainer = Color(0xFF0A2E25)
val NizamSecondary = Color(0xFF3A7CA5)
val NizamSecondaryContainer = Color(0xFFD9ECF7)
val NizamBackground = Color(0xFFF6F8F7)
val NizamSurface = Color(0xFFFFFFFF)
val NizamSurfaceVariant = Color(0xFFEAF0ED)
val NizamOutline = Color(0xFFC4D1CB)

private val NizamLightColorScheme = lightColorScheme(
    primary = NizamPrimary,
    onPrimary = NizamOnPrimary,
    primaryContainer = NizamPrimaryContainer,
    onPrimaryContainer = NizamOnPrimaryContainer,
    secondary = NizamSecondary,
    secondaryContainer = NizamSecondaryContainer,
    background = NizamBackground,
    surface = NizamSurface,
    surfaceVariant = NizamSurfaceVariant,
    outline = NizamOutline
)

private val NizamTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp
    )
)

@Composable
fun NizamTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = NizamLightColorScheme,
            typography = NizamTypography,
            content = content
        )
    }
}
