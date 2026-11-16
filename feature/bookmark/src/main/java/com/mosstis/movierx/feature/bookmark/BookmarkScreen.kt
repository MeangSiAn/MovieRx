package com.mosstis.movierx.feature.bookmark

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.bookmark.model.BookmarkMovieUiModel
import com.mosstis.movierx.feature.bookmark.model.BookmarkPrescriptionUiModel

private val CardShape = RoundedCornerShape(16.dp)
private val PosterShape = RoundedCornerShape(6.dp)
private val PosterWidth = 64.dp
private val PosterHeight = 92.dp // 2:3 포스터 비율
private val MoodDotSize = 8.dp

@Composable
fun BookmarkScreen(
    uiState: BookmarkContract.State,
    onAction: (BookmarkContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    BookmarkContent(
        totalCount = 0,
        prescriptions = emptyList(),
        modifier = modifier,
    )
}

/** 보관함 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun BookmarkContent(
    totalCount: Int,                                     // 처방 12건
    prescriptions: List<BookmarkPrescriptionUiModel>,    // 처방 카드 목록 (최신순)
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
            .padding(horizontal = MovieSpacing.screenHorizontal),
    ) {
        BookmarkHeader(totalCount = totalCount)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = MovieSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap),
        ) {
            items(items = prescriptions, key = { it.issueNumber }) { prescription ->
                PrescriptionCard(prescription = prescription)
            }
        }
    }
}

/** "보관함" 제목 + 오른쪽 "처방 12건". */
@Composable
private fun BookmarkHeader(totalCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MovieSpacing.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.bookmark_title),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.largeTitle,
            color = MovieTheme.colors.white,
        )
        Text(
            text = stringResource(R.string.bookmark_total_count, totalCount),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
        )
    }
}

/** 처방 한 건 카드: 날짜/교부번호 → 점선 → 기분·복용 → 영화 목록. */
@Composable
private fun PrescriptionCard(prescription: BookmarkPrescriptionUiModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MovieTheme.colors.cardBg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MovieSpacing.space16, vertical = MovieSpacing.space16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = prescription.title,
                modifier = Modifier.weight(1f),
                style = MovieTheme.typography.sectionTitle,
                color = MovieTheme.colors.white,
            )
            Text(
                text = prescription.issueNumber,
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
            )
        }

        DashedDivider()

        Column(
            modifier = Modifier.padding(MovieSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap),
        ) {
            MoodAndTakenRow(
                moodLabel = prescription.moodLabel,
                moodColor = prescription.moodColor,
                takenTitle = prescription.takenTitle,
            )
            prescription.movies.forEach { movie ->
                BookmarkMovieRow(movie = movie)
            }
        }
    }
}

/** 카드 머리와 본문 사이 점선. 영수증 절취선 느낌. */
@Composable
private fun DashedDivider() {
    val color = MovieTheme.colors.selectedBg
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
        )
    }
}

/** 왼쪽 "● 지쳤어요", 오른쪽 "복용 리틀 포레스트"(제목만 흰색 굵게) 또는 "복용 안 함". */
@Composable
private fun MoodAndTakenRow(
    moodLabel: String,
    moodColor: Color,
    takenTitle: String?,
) {
    val colors = MovieTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(MoodDotSize)
                .background(moodColor, CircleShape),
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        Text(
            text = moodLabel,
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.meta,
            color = colors.subText,
        )

        if (takenTitle == null) {
            Text(
                text = stringResource(R.string.bookmark_not_taken),
                style = MovieTheme.typography.meta,
                color = colors.subText,
            )
        } else {
            val takenLabel = stringResource(R.string.bookmark_taken)
            Text(
                text = buildAnnotatedString {
                    append(takenLabel)
                    append(" ")
                    withStyle(SpanStyle(color = colors.white, fontWeight = FontWeight.Bold)) {
                        append(takenTitle)
                    }
                },
                style = MovieTheme.typography.meta,
                color = colors.subText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 영화 한 줄: 왼쪽 포스터, 오른쪽 제목(1줄) + 줄거리(2줄). */
@Composable
private fun BookmarkMovieRow(movie: BookmarkMovieUiModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = movie.poster,
            contentDescription = null, // 옆 제목이 같은 의미를 전달한다
            modifier = Modifier
                .width(PosterWidth)
                .height(PosterHeight)
                .clip(PosterShape)
                .background(MovieTheme.colors.chipBg), // 로딩 중 / 이미지 없을 때
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space12))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.title,
                style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
                color = MovieTheme.colors.white,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space4))
            Text(
                text = movie.overview,
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun BookmarkContentPreview() {
    MovieTheme {
        val movies = listOf(
            BookmarkMovieUiModel(1, "리틀 포레스트", "도시에서 지친 혜원은 고향 집으로 내려와 직접 기른 작물로 사계절 밥을 지어 먹는다.", ""),
            BookmarkMovieUiModel(2, "카모메 식당", "헬싱키 골목의 작은 일본 식당, 손님 없는 가게에 하나둘 사람들이 모여든다.", ""),
            BookmarkMovieUiModel(3, "패터슨", "버스 운전사 패터슨의 평범한 일주일, 그리고 그가 매일 쓰는 시.", ""),
        )
        BookmarkContent(
            totalCount = 12,
            prescriptions = listOf(
                BookmarkPrescriptionUiModel("1102-0031", "11월 2일 저녁분", "지쳤어요", MovieTheme.colors.moodTired, "리틀 포레스트", movies),
                BookmarkPrescriptionUiModel("1101-0012", "11월 1일 밤분", "심심해요", MovieTheme.colors.moodBored, "나이브스 아웃", movies),
                BookmarkPrescriptionUiModel("1029-0004", "10월 29일 새벽분", "불안해요", MovieTheme.colors.moodAnxious, null, movies),
            ),
        )
    }
}
