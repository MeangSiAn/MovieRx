package com.mosstis.movierx.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class MovieTypography(
    val largeBigTitle : TextStyle, // 스플래시용 큰 앱 제목
    val largeTitle: TextStyle,   // 큰 제목 — 보관함
    val screenTitle: TextStyle,  // 화면 제목, 질문 — 머리 비우고 볼 수 있는 영화 세 편이에요
    val sectionTitle: TextStyle, // 섹션 제목 — 이번 주 많이 처방된 영화
    val smallText : TextStyle,   // 앱에서 가장 작은 안내용 텍스트 스타이
    val body: TextStyle,         // 본문, 처방 이유
    val meta: TextStyle,         // 메타 정보, 탭 라벨 — 2018 · 103분
    val rankNumber: TextStyle,   // 랭킹 숫자 — 1 2 3 (외곽선)
)

val DefaultTypography = MovieTypography(
    largeBigTitle = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.035).em,
    ),
    largeTitle = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.035).em,
    ),
    screenTitle = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
    ),
    sectionTitle = TextStyle(
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Bold,
    ),
    smallText = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Normal,
    ),
    body = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
    ),
    meta = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
    ),
    rankNumber = TextStyle(
        fontSize = 58.sp,
        fontWeight = FontWeight.ExtraBold,
    ),
)
