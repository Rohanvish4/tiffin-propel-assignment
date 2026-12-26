package com.tiffin.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.tiffin.app.R

val Forest = Color(0xFF164C39)
val Paper = Color(0xFFFAF8F2)
val Ink = Color(0xFF202820)
val Muted = Color(0xFF61665E)
val Sage = Color(0xFFE2EDDF)
val Clay = Color(0xFFA73D16)
val Line = Color(0xFFE1DFD5)

private val palette =
    lightColorScheme(
        primary = Forest,
        onPrimary = Color.White,
        background = Paper,
        onBackground = Ink,
        surface = Paper,
        onSurface = Ink,
        onSurfaceVariant = Muted,
        outlineVariant = Line,
        primaryContainer = Sage,
    )

private val serif = FontFamily(Font(R.font.dm_serif_display))
private val type =
    Typography(
        headlineLarge = TextStyle(fontFamily = serif, fontSize = 34.sp, lineHeight = 39.sp),
        headlineMedium = TextStyle(fontFamily = serif, fontSize = 28.sp, lineHeight = 33.sp),
        titleLarge = TextStyle(fontFamily = serif, fontSize = 23.sp, lineHeight = 28.sp),
    )

@Composable
fun TiffinTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = palette, typography = type, content = content)
}
