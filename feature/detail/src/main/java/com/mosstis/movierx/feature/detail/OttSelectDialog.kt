package com.mosstis.movierx.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.detail.model.DetailWatchProviderUiModel
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val DialogShape = RoundedCornerShape(20.dp)
private val ItemShape = RoundedCornerShape(12.dp)
private val LogoShape = RoundedCornerShape(8.dp)
private val BadgeShape = RoundedCornerShape(50)
private val ListMaxHeight = 320.dp // OTT가 많아도 팝업이 화면을 넘지 않게

/** 시청할 OTT를 고르는 팝업. OTT를 누르면 [onSelect]로 그 OTT의 링크를 넘긴다. */
@Composable
fun OttSelectDialog(
    providers: List<DetailWatchProviderUiModel>,
    onSelect: (link: String) -> Unit,
    onDismiss: () -> Unit,
) {
    // 구독 중인 OTT를 위로 올린다. (sortedBy는 같은 값끼리 원래 순서를 유지)
    val sortedProviders = remember(providers) { providers.sortedByDescending { it.isSubscribed } }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DialogShape)
                .background(MovieTheme.colors.sheetBg)
                .padding(
                    start = MovieSpacing.space20,
                    end = MovieSpacing.space20,
                    top = MovieSpacing.space24,
                    bottom = MovieSpacing.space8,
                ),
        ) {
            Text(
                text = stringResource(R.string.detail_ott_select_title),
                style = MovieTheme.typography.screenTitle,
                color = MovieTheme.colors.white,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space4))
            Text(
                text = stringResource(R.string.detail_ott_select_desc),
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space20))

            Column(
                modifier = Modifier
                    .heightIn(max = ListMaxHeight)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MovieSpacing.space8),
            ) {
                sortedProviders.forEach { provider ->
                    OttSelectItem(
                        provider = provider,
                        onClick = { onSelect(provider.link) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(MovieSpacing.space8))
            Text(
                text = stringResource(R.string.detail_ott_select_cancel),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ItemShape)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(vertical = MovieSpacing.space16),
                style = MovieTheme.typography.body,
                color = MovieTheme.colors.subText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** OTT 한 칸: 로고 + 이름 + (구독 중 배지) + 이동 화살표. 칸 전체가 클릭 영역. */
@Composable
private fun OttSelectItem(
    provider: DetailWatchProviderUiModel,
    onClick: () -> Unit,
) {
    val colors = MovieTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ItemShape)
            .background(colors.cardBg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = MovieSpacing.space16, vertical = MovieSpacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = provider.imgLogo,
            contentDescription = null, // 옆 텍스트(OTT 이름)가 같은 의미를 전달한다
            modifier = Modifier
                .size(36.dp)
                .clip(LogoShape)
                .background(colors.chipBg), // 로딩 중 / 이미지 없을 때
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space12))
        Text(
            text = provider.name,
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
            color = colors.white,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (provider.isSubscribed) {
            Spacer(modifier = Modifier.width(MovieSpacing.space8))
            SubscribedBadge()
        }
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        // 뒤로가기 아이콘을 뒤집어 '이동' 화살표로 쓴다
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_arrow_back),
            contentDescription = null,
            modifier = Modifier
                .size(16.dp)
                .rotate(180f),
            tint = colors.subText,
        )
    }
}

/** "구독 중" 배지. 흰 바탕 + 검은 글씨로 어두운 카드 위에서 바로 눈에 띄게 한다. */
@Composable
private fun SubscribedBadge() {
    Text(
        text = stringResource(R.string.detail_subscribed),
        modifier = Modifier
            .clip(BadgeShape)
            .background(MovieTheme.colors.white)
            .padding(horizontal = MovieSpacing.space8, vertical = MovieSpacing.space2),
        style = MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold),
        color = MovieTheme.colors.black,
    )
}

@Preview
@Composable
private fun OttSelectDialogPreview() {
    MovieTheme {
        OttSelectDialog(
            providers = listOf(
                DetailWatchProviderUiModel(2, "왓챠", isSubscribed = false, imgLogo = "", link = ""),
                DetailWatchProviderUiModel(1, "넷플릭스", isSubscribed = true, imgLogo = "", link = ""),
                DetailWatchProviderUiModel(3, "쿠팡플레이", isSubscribed = false, imgLogo = "", link = ""),
            ),
            onSelect = {},
            onDismiss = {},
        )
    }
}
