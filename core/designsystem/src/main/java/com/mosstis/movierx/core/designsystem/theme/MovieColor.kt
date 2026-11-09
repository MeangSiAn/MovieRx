package com.mosstis.movierx.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class MovieColor (
    val mainBg : Color,
    val black : Color,
    val white : Color,
    val cardBg : Color,
    val chipBg : Color,
    val selectedBg : Color,
    val sheetBg : Color,
    val subText : Color,
    val moodTired : Color = Color(0xFF8FA9C9),      // 지쳤어요
    val moodGloomy : Color = Color(0xFF7C8CC4),     // 울적해요
    val moodAnxious : Color = Color(0xFF7FC4A0),    // 불안해요
    val moodExcited : Color = Color(0xFFF09AB0),    // 설레요
    val moodFrustrated : Color = Color(0xFFE87A5D), // 답답해요
    val moodBored : Color = Color(0xFFE9C45A),      // 심심해요
)

val BlackBgColors = MovieColor(
    mainBg = Color(0xFF0A0B0D),
    black = Color(0xFF000000),
    white = Color(0xFFFFFFFF),
    cardBg = Color(0xFF171A1F),
    chipBg = Color(0xFF20242B),
    selectedBg = Color(0xFF2A2F38),
    sheetBg = Color(0xFF1A1D22),
    subText = Color(0xFF9097A3),
)