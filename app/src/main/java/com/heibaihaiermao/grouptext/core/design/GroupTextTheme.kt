package com.heibaihaiermao.grouptext.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GroupTextColors {
    val Brand = Color(0xFF105C57)
    val BrandStrong = Color(0xFF0B514D)
    val BrandSoft = Color(0xFFEAF5F3)
    val MainText = Color(0xFF17212B)
    val SecondaryText = Color(0xFF667485)
    val Border = Color(0xFFE3E9EC)
    val Page = Color(0xFFFFFFFF)
    val SoftSurface = Color(0xFFF7F9FA)
    val Success = Color(0xFF18844A)
    val Error = Color(0xFFD64545)
}

private val LightColors = lightColorScheme(
    primary = GroupTextColors.Brand,
    onPrimary = Color.White,
    secondary = GroupTextColors.BrandStrong,
    onSecondary = Color.White,
    background = GroupTextColors.Page,
    onBackground = GroupTextColors.MainText,
    surface = GroupTextColors.Page,
    onSurface = GroupTextColors.MainText,
    surfaceVariant = GroupTextColors.SoftSurface,
    onSurfaceVariant = GroupTextColors.SecondaryText,
    outline = GroupTextColors.Border,
    error = GroupTextColors.Error
)

@Composable
fun GroupTextTheme(content: @Composable () -> Unit) {
    // Intentionally fixed to the approved light appearance; dynamic/dark themes are out of scope.
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
