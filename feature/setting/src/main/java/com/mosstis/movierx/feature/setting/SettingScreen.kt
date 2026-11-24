package com.mosstis.movierx.feature.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.component.MovieLoading
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val GroupShape = RoundedCornerShape(12.dp)

@Composable
fun SettingScreen(
    uiState: SettingContract.State,
    onAction: (SettingContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    if(uiState.isLoading) {
        MovieLoading()
    }
    SettingContent(
        myOttText = "",
        versionName = uiState.versionName,
        onMyOttClick = {
            onAction(SettingContract.Action.OnSelectOtt)
        },
        onClearHistoryClick = {
            onAction(SettingContract.Action.OnDeleteBookMark)
        },
        onContactClick = {
            onAction(SettingContract.Action.OnContactOpen)
        },
        onTermsClick = {
            onAction(SettingContract.Action.OnTermsOpen)
        },
        onPrivacyClick = {
            onAction(SettingContract.Action.OnPrivacyOpen)
        },
        onDataSourceClick = {},
        modifier = modifier,
    )
}

/** 설정 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun SettingContent(
    myOttText: String,                 // 넷플릭스, 티빙
    versionName: String,               // 1.0.0
    onMyOttClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    onContactClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onDataSourceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg)
            // 하단 인셋은 :app의 하단 탭바가 처리하므로 위/좌우만 적용한다.
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MovieSpacing.screenHorizontal),
    ) {
        Text(
            text = stringResource(R.string.setting_title),
            modifier = Modifier.padding(top = MovieSpacing.space16),
            style = MovieTheme.typography.largeTitle,
            color = MovieTheme.colors.white,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space24))

        Column(verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap)) {
            // 1. 내 OTT
            SettingGroup {
                SettingRow(
                    title = stringResource(R.string.setting_my_ott),
                    value = myOttText,
                    onClick = onMyOttClick,
                )
            }

            // 2. 기록 관리
            SettingGroup {
                SettingRow(
                    title = stringResource(R.string.setting_clear_history),
                    onClick = onClearHistoryClick,
                )
            }

            // 3. 안내
            SettingGroup {
                SettingRow(
                    title = stringResource(R.string.setting_contact),
                    onClick = onContactClick,
                )
                SettingDivider()
                SettingRow(
                    title = stringResource(R.string.setting_terms),
                    onClick = onTermsClick,
                )
                SettingDivider()
                SettingRow(
                    title = stringResource(R.string.setting_privacy),
                    onClick = onPrivacyClick,
                )
                SettingDivider()
                SettingRow(
                    title = stringResource(R.string.setting_data_source),
                    value = stringResource(R.string.setting_data_source_value),
                    onClick = onDataSourceClick,
                    isShowArrow = false
                )
            }
        }

        // 4. 버전
        Text(
            text = stringResource(R.string.setting_version, versionName),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MovieSpacing.space20),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
            textAlign = TextAlign.Center,
        )
    }
}

/** 설정 항목 묶음 카드. 안에 SettingRow를 넣는다. */
@Composable
private fun SettingGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GroupShape)
            .background(MovieTheme.colors.cardBg),
        content = content,
    )
}

/** 설정 한 줄: 왼쪽 제목, 오른쪽 값(선택) + 화살표. 줄 전체가 클릭 영역. */
@Composable
private fun SettingRow(
    title: String,
    onClick: () -> Unit,
    value: String? = null,
    isShowArrow : Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = MovieSpacing.space16, vertical = MovieSpacing.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MovieTheme.typography.body,
            color = MovieTheme.colors.white,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space12))
        // 값이 길면(OTT 여러 개) 제목은 지키고 값 쪽을 말줄임한다
        Text(
            text = value.orEmpty(),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space4))
        // 뒤로가기 아이콘을 뒤집어 '이동' 화살표로 쓴다
        if(isShowArrow) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_arrow_back),
                contentDescription = null,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(180f),
                tint = MovieTheme.colors.subText,
            )
        }
    }
}

/** 카드 안 항목 사이 구분선. */
@Composable
private fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = MovieSpacing.space16),
        thickness = 1.dp,
        color = MovieTheme.colors.chipBg,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D, heightDp = 700)
@Composable
private fun SettingContentPreview() {
    MovieTheme {
        SettingContent(
            myOttText = "넷플릭스, 티빙",
            versionName = "1.0.0",
            onMyOttClick = {},
            onClearHistoryClick = {},
            onContactClick = {},
            onTermsClick = {},
            onPrivacyClick = {},
            onDataSourceClick = {},
        )
    }
}
