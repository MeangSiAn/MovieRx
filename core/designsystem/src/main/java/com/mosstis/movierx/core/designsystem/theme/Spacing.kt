package com.mosstis.movierx.core.designsystem.theme

import androidx.compose.ui.unit.dp

object MovieSpacing {

    // 기본 단위
    val space2 = 2.dp
    val space4 = 4.dp
    val space8 = 8.dp
    val space12 = 12.dp
    val space16 = 16.dp
    val space20 = 20.dp
    val space24 = 24.dp
    val space32 = 32.dp

    // 용도별 — 화면 코드에서는 이 값을 사용한다
    val screenHorizontal = space20      // 화면 좌우 여백
    val sectionGap = 28.dp              // 섹션 사이 (기본 단위에 없는 값, 디자인 확정 대기)
    val groupGapSmall = space8          // 같은 그룹 안 (좁게)
    val groupGap = space12              // 같은 그룹 안 (기본)
    val bottomButtonToTabBar = space12  // 하단 고정 버튼과 탭바 사이
}
