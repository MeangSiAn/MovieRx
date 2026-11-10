package com.mosstis.movierx.feature.receipt.step

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.R

/*
 * 처방전 종이 UI 공통 부품. 조제 중(ReceiptMaking)과 처방 결과(ReceiptComplete)가 함께 쓴다.
 */

// 처방전 종이 색. 이 화면에서만 쓰는 밝은 종이 톤이라 일단 여기 둔다. (디자인 토큰 확정 시 MovieColor로 이동)
internal val PaperBg = Color(0xFFEDEDEB)
internal val PaperText = Color(0xFF111111)
internal val PaperSubText = Color(0xFF6B6B6B)
internal val PaperLine = Color(0xFFD6D6D3)
internal val SkeletonColor = Color(0xFFD9D9D6)

// 영화 표의 오른쪽 두 칸(1회 복용 / 조제처) 폭. 헤더와 각 행이 같은 값을 써야 열이 맞는다.
internal val ColumnDoseWidth = 56.dp
internal val ColumnProviderWidth = 64.dp

private val PaperLabelWidth = 56.dp
private val ZigzagHeight = 6.dp
private val ZigzagWidth = 8.dp

/** 아래쪽이 톱니 모양인 처방전 종이. 내용은 content에 위에서부터 쌓는다. */
@Composable
internal fun PrescriptionPaper(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // clip(ZigzagBottomShape)으로 내용 전체를 자르면 Android 9 일부 기기(LG G7/V40 등)에서
            // 복잡한 Path clip 안의 텍스트 일부가 그려지지 않는 렌더링 문제가 있었다.
            // 내용은 아래 여백(ZigzagHeight 포함) 덕분에 톱니 영역까지 내려가지 않으므로,
            // 자르지 않고 배경만 톱니 모양으로 그린다. 보이는 모양은 같다.
            .background(PaperBg, ZigzagBottomShape)
            .padding(
                start = MovieSpacing.space12,
                end = MovieSpacing.space12,
                top = MovieSpacing.space12,
                bottom = MovieSpacing.space16 + ZigzagHeight,
            ),
        content = content,
    )
}

/** "처 방 전" 제목 + 오른쪽 교부번호/발급 시각. 아래 굵은 구분선까지 포함한다. */
@Composable
internal fun PaperHeader(
    issueNumberText: String,     // 교부번호 발급 중 / 교부번호 1103-0042
    issuedAt: String? = null,    // null이면 발급 시각 줄을 그리지 않는다 (조제 중)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.receipt_paper_title),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.largeTitle.copy(letterSpacing = 0.4.em, fontSize = 18.sp),
            color = PaperText,
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = issueNumberText,
                style = MovieTheme.typography.smallText,
                color = PaperSubText,
            )
            if (issuedAt != null) {
                Text(
                    text = issuedAt,
                    style = MovieTheme.typography.smallText,
                    color = PaperSubText,
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(MovieSpacing.space8))
    HorizontalDivider(thickness = 2.dp, color = PaperText)
}

/** 왼쪽 작은 라벨 + 오른쪽 굵은 값 한 줄 (증상, 처방 방향, 용법). 아래 구분선 포함. */
@Composable
internal fun PaperLabelRow(
    label: String,
    value: String,
    showDivider: Boolean = true,
) {
    Row(
        modifier = Modifier.padding(vertical = MovieSpacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(PaperLabelWidth),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
        )
        Text(
            text = value,
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
            color = PaperText,
        )
    }
    if (showDivider) PaperDivider()
}

/** 영화 표 헤더: 처방 영화 / 1회 복용 / 조제처. 아래 구분선 포함. */
@Composable
internal fun PaperMovieColumnHeader() {
    Row(
        modifier = Modifier.padding(vertical = MovieSpacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.receipt_paper_column_movie),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
        )
        Text(
            text = stringResource(R.string.receipt_paper_column_dose),
            modifier = Modifier.width(ColumnDoseWidth),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.receipt_paper_column_provider),
            modifier = Modifier.width(ColumnProviderWidth),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
            textAlign = TextAlign.End,
        )
    }
    PaperDivider()
}

@Composable
internal fun PaperDivider() {
    HorizontalDivider(thickness = 1.dp, color = PaperLine)
}

/** 영수증처럼 아래쪽 가장자리가 톱니 모양인 Shape. dp → px 변환에 Density가 필요해서 Shape를 직접 구현한다. */
private object ZigzagBottomShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val toothWidth = with(density) { ZigzagWidth.toPx() }
        val toothHeight = with(density) { ZigzagHeight.toPx() }
        val bottom = size.height
        val teeth = (size.width / toothWidth).toInt().coerceAtLeast(1)
        val step = size.width / teeth

        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, bottom - toothHeight)
            for (i in teeth downTo 1) {
                val right = step * i
                lineTo(right - step / 2, bottom)
                lineTo(right - step, bottom - toothHeight)
            }
            close()
        }
        return Outline.Generic(path)
    }
}
