package com.mosstis.movierx.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mosstis.movierx.R
import com.mosstis.movierx.core.designsystem.component.MovieBottomBar
import com.mosstis.movierx.core.designsystem.component.MovieBottomBarItem
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

/** 하단 탭. 탭을 추가할 때는 여기와 [MainTabLayout]의 탭바에 함께 넣는다. */
enum class MainTab {
    PRESCRIPTION, // 처방 (Receipt)
    EXPLORE,      // 둘러보기 (Explore)
    BOOKMARK,     // 보관함 (Bookmark)
    SETTING,      // 설정 (Setting)
}

/**
 * 탭 화면 공통 레이아웃: 위에 탭 화면([content]), 아래에 하단 탭바.
 * 탭바가 feature 안에 있으면 다른 탭(다른 feature)으로 이동할 수 없으므로 :app에 둔다.
 * 시스템 내비게이션 바 인셋은 MovieBottomBar가 처리한다.
 */
@Composable
fun MainTabLayout(
    selectedTab: MainTab,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        MovieBottomBar {
            MovieBottomBarItem(
                selected = selectedTab == MainTab.PRESCRIPTION,
                onClick = { onTabClick(MainTab.PRESCRIPTION) },
                icon = painterResource(DesignSystemR.drawable.ic_tab_prescription),
                label = stringResource(R.string.tab_prescription),
            )
            MovieBottomBarItem(
                selected = selectedTab == MainTab.EXPLORE,
                onClick = { onTabClick(MainTab.EXPLORE) },
                icon = painterResource(DesignSystemR.drawable.ic_tab_explore),
                label = stringResource(R.string.tab_explore),
            )
            MovieBottomBarItem(
                selected = selectedTab == MainTab.BOOKMARK,
                onClick = { onTabClick(MainTab.BOOKMARK) },
                icon = painterResource(DesignSystemR.drawable.ic_tab_bookmark),
                label = stringResource(R.string.tab_bookmark),
            )
            MovieBottomBarItem(
                selected = selectedTab == MainTab.SETTING,
                onClick = { onTabClick(MainTab.SETTING) },
                icon = painterResource(DesignSystemR.drawable.ic_person),
                label = stringResource(R.string.tab_setting),
            )
        }
    }
}
