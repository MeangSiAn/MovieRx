package com.mosstis.movierx.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

enum class MovieThemeType {
    BLACK;
}

val LocalBgColor = staticCompositionLocalOf { BlackBgColors }
val LocalTypography = staticCompositionLocalOf { DefaultTypography }

@Composable
fun MovieTheme(
    theme: MovieThemeType = MovieThemeType.BLACK,
    content : @Composable () -> Unit
) {
    val color = BlackBgColors
    val typography = DefaultTypography

    CompositionLocalProvider(
        LocalBgColor provides color,
        LocalTypography provides typography
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color.mainBg),
        ) {
            content()
        }
    }
}

object MovieTheme {
    val colors : MovieColor
        @Composable @ReadOnlyComposable get() = LocalBgColor.current
    val typography : MovieTypography
        @Composable @ReadOnlyComposable get() = LocalTypography.current
}