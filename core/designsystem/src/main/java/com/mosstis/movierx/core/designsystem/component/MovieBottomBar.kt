package com.mosstis.movierx.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.R
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

private val BottomBarHeight = 56.dp
private val BottomBarIconSize = 22.dp

/**
 * 하단 탭바. 탭은 [MovieBottomBarItem]을 content에 넣어 구성한다.
 * 시스템 내비게이션 바 영역까지 배경을 깔고, 탭은 그 위에 배치한다.
 */
@Composable
fun MovieBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MovieTheme.colors.mainBg),
    ) {
        HorizontalDivider(thickness = 1.dp, color = MovieTheme.colors.chipBg)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(BottomBarHeight),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun RowScope.MovieBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) MovieTheme.colors.white else MovieTheme.colors.subText

    Column(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = icon,
            contentDescription = null, // 아래 라벨이 같은 의미를 전달한다
            modifier = Modifier.size(BottomBarIconSize),
            tint = color,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space4))
        Text(
            text = label,
            style = if (selected) {
                MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold)
            } else {
                MovieTheme.typography.meta
            },
            color = color,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun MovieBottomBarPreview() {
    MovieTheme {
        MovieBottomBar {
            MovieBottomBarItem(
                selected = true,
                onClick = {},
                icon = painterResource(R.drawable.ic_tab_prescription),
                label = "처방",
            )
        }
    }
}
