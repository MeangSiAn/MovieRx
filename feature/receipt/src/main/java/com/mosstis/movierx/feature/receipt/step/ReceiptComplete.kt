package com.mosstis.movierx.feature.receipt.step

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.R
import com.mosstis.movierx.feature.receipt.model.ReceiptMood
import com.mosstis.movierx.feature.receipt.model.ReceiptMovieUiModel
import com.mosstis.movierx.feature.receipt.model.ReceiptTime
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val PosterWidth = 30.dp
private val PosterHeight = 44.dp
private val PosterShape = RoundedCornerShape(2.dp)
private val ProviderChipShape = RoundedCornerShape(4.dp)
private val EmptyBackButtonShape = RoundedCornerShape(6.dp)

/** 처방 step3: 조제가 끝난 처방전(추천 영화 목록) 화면. */
@Composable
internal fun ReceiptComplete(
    issueNumber: String,             // 1103-0042
    issuedAt: String,                // 2026. 11. 03. 21:42
    mood: ReceiptMood,
    time: ReceiptTime,
    movies: List<ReceiptMovieUiModel>,
    onItemClick: (movieId: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ResultTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(MovieSpacing.space8))
        PrescriptionPaper {
            PaperHeader(
                issueNumberText = stringResource(R.string.receipt_complete_issue_number, issueNumber),
                issuedAt = issuedAt,
            )
            PaperLabelRow(
                label = stringResource(R.string.receipt_paper_symptom),
                value = "${stringResource(mood.labelRes)} · ${stringResource(time.labelRes)}",
            )
            PaperLabelRow(
                label = stringResource(R.string.receipt_complete_direction),
                value = stringResource(mood.directionRes),
            )
            PaperMovieColumnHeader()
            if(movies.isEmpty()) {
                ReceiptEmptyView(onBackClick = onBackClick)
            } else {
                movies.forEach { movie ->
                    MovieRow(
                        movie = movie,
                        onClick = { onItemClick(movie.id) },
                    )
                    if (movie.reason != null) {
                        MovieReason(reason = movie.reason)
                    }
                    PaperDivider()
                }
                PaperLabelRow(
                    label = stringResource(R.string.receipt_complete_usage),
                    value = stringResource(R.string.receipt_complete_usage_value),
                    showDivider = false,
                )
            }

        }
    }
}

/** 왼쪽 뒤로가기 + 가운데 "처방 결과" 제목. */
@Composable
private fun ResultTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = -MovieSpacing.space12), // 터치 영역(48dp) 안의 아이콘을 화면 여백 선에 맞춘다
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.receipt_complete_back),
                tint = MovieTheme.colors.white,
            )
        }
        Text(
            text = stringResource(R.string.receipt_complete_title),
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
            color = MovieTheme.colors.subText,
        )
    }
}

@Composable
private fun MovieRow(
    movie: ReceiptMovieUiModel,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = MovieSpacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier
                .size(width = PosterWidth, height = PosterHeight)
                .clip(PosterShape)
                .background(SkeletonColor), // 로딩 중이거나 posterUrl이 없을 때 보이는 자리
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.title,
                style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
                color = PaperText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space4))
            Text(
                text = stringResource(R.string.receipt_complete_movie_meta, movie.year, movie.rating),
                style = MovieTheme.typography.smallText,
                color = PaperSubText,
            )
        }
        Text(
            text = stringResource(R.string.receipt_complete_runtime, movie.runtimeMinutes),
            modifier = Modifier.width(ColumnDoseWidth),
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
            color = PaperText,
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier.width(ColumnProviderWidth),
            contentAlignment = Alignment.CenterEnd,
        ) {
            ProviderChip(providers = movie.providersName)
        }
    }
}

/**
 * 조제처 칩. 1곳이면 이름만, 여러 곳이면 두 줄로 "넷플릭스 / 외 2곳".
 * 줄을 따로 그려서 이름이 길어 말줄임돼도 "외 N곳"은 항상 보인다. 볼 수 있는 곳이 없으면 그리지 않는다.
 */
@Composable
private fun ProviderChip(providers: List<String>) {
    val first = providers.firstOrNull() ?: return
    val textStyle = MovieTheme.typography.smallText.copy(fontWeight = FontWeight.Bold)

    Column(
        modifier = Modifier
            .clip(ProviderChipShape)
            .background(PaperText)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = first,
            style = textStyle,
            color = PaperBg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (providers.size > 1) {
            Text(
                text = stringResource(R.string.receipt_complete_provider_more, providers.size - 1),
                style = textStyle,
                color = PaperBg,
                maxLines = 1,
            )
        }
    }
}

/** 영화 아래 펼쳐지는 처방 사유. 포스터 오른쪽 텍스트 시작선에 맞춰 들여쓴다. */
@Composable
private fun MovieReason(reason: String) {
    Column(
        modifier = Modifier.padding(
            start = PosterWidth + MovieSpacing.space8,
            bottom = MovieSpacing.space12,
        ),
        verticalArrangement = Arrangement.spacedBy(MovieSpacing.space4),
    ) {
        Text(
            text = stringResource(R.string.receipt_complete_reason),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
        )
        Text(
            text = reason,
            style = MovieTheme.typography.body,
            color = PaperText,
        )
    }
}

/** 조회된 영화가 없는 경우 사용할 화면. 처방전 종이 안에 들어가므로 종이 색(PaperText/PaperSubText)을 쓴다. **/
@Composable
fun ReceiptEmptyView(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MovieSpacing.space32),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_tab_prescription),
            contentDescription = null, // 아래 문구가 내용을 설명하므로 장식용
            modifier = Modifier.size(32.dp),
            tint = PaperSubText,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space12))
        Text(
            text = stringResource(R.string.receipt_empty_title),
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
            color = PaperText,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space4))
        Text(
            text = stringResource(R.string.receipt_empty_description),
            style = MovieTheme.typography.smallText,
            color = PaperSubText,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space16))
        // 조건을 바꾸러 문진표로 돌아가는 작은 버튼. 종이 위라 조제처 칩과 같은 진한 배경 + 밝은 글자로 맞춘다.
        Text(
            text = stringResource(R.string.receipt_empty_back),
            modifier = Modifier
                .clip(EmptyBackButtonShape)
                .background(PaperText)
                .clickable(role = Role.Button, onClick = onBackClick)
                .padding(horizontal = MovieSpacing.space12, vertical = 6.dp),
            style = MovieTheme.typography.smallText.copy(fontWeight = FontWeight.Bold),
            color = PaperBg,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D)
@Composable
private fun ReceiptCompleteEmptyPreview() {
    MovieTheme {
        ReceiptComplete(
            issueNumber = "1103-0042",
            issuedAt = "2026. 11. 03. 21:42",
            mood = ReceiptMood.TIRED,
            time = ReceiptTime.WITHIN_100,
            movies = emptyList(),
            onItemClick = {},
            onBackClick = {},
            modifier = Modifier.padding(MovieSpacing.screenHorizontal),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D)
@Composable
private fun ReceiptCompletePreview() {
    MovieTheme {
        ReceiptComplete(
            issueNumber = "1103-0042",
            issuedAt = "2026. 11. 03. 21:42",
            mood = ReceiptMood.TIRED,
            time = ReceiptTime.WITHIN_120,
            movies = listOf(
                ReceiptMovieUiModel(
                    id = 1,
                    title = "리틀 포레스트",
                    posterUrl = null,
                    year = "2018",
                    rating = 7.4f,
                    runtimeMinutes = 103,
                    providersName = listOf("넷플릭스","왓챠"),
                    reason = "큰 사건 없이 계절이 지나가고 밥 짓는 장면이 길어요. 집중하지 않아도 따라갈 수 있어요.",
                ),
                ReceiptMovieUiModel(2, "패딩턴 2", null, "2017", 7.2f, 103, listOf("넷플릭스")),
                ReceiptMovieUiModel(3, "카모메 식당", null, "2006", 7.6f, 102, listOf("티빙")),
            ),
            onItemClick = {},
            onBackClick = {},
            modifier = Modifier.padding(MovieSpacing.screenHorizontal),
        )
    }
}
