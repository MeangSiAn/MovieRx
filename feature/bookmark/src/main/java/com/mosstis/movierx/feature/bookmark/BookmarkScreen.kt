package com.mosstis.movierx.feature.bookmark

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.bookmark.model.BookmarkDayUiModel
import com.mosstis.movierx.feature.bookmark.model.BookmarkMovieUiModel
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val EmptyIconSize = 48.dp
private val CardShape = RoundedCornerShape(16.dp)
private val PosterShape = RoundedCornerShape(6.dp)
private val PosterWidth = 64.dp
private val PosterHeight = 92.dp // 2:3 포스터 비율

@Composable
fun BookmarkScreen(
    uiState: BookmarkContract.State,
    onAction: (BookmarkContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    BookmarkContent(
        totalCount = uiState.totalCount,
        days = uiState.days,
        // Contract(Action)를 아는 곳은 여기 한 곳. 아래로는 "클릭됐다" 콜백만 내려준다
        onMovieClick = { movie ->
            onAction(BookmarkContract.Action.ClickMovie(mediaType = movie.mediaType, itemId = movie.id))
        },
        modifier = modifier,
    )
}

/** 보관함 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun BookmarkContent(
    totalCount: Int,                     // 총 12편
    days: List<BookmarkDayUiModel>,      // 날짜별 카드 목록 (최신순)
    onMovieClick: (BookmarkMovieUiModel) -> Unit,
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

        if(days.isEmpty()) {
            BookmarkEmpty(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = MovieSpacing.space16),
                verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap),
            ) {
                items(items = days, key = { it.dayKey }) { day ->
                    BookmarkDayCard(
                        day = day,
                        onMovieClick = onMovieClick,
                    )
                }
            }
        }
    }
}

/** 저장한 영화가 하나도 없을 때. 헤더 아래 남은 공간 가운데에 아이콘 + 안내 문구. */
@Composable
private fun BookmarkEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_bookmark),
            contentDescription = null,
            modifier = Modifier.size(EmptyIconSize),
            tint = MovieTheme.colors.subText,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space16))
        Text(
            text = stringResource(R.string.bookmark_empty_title),
            style = MovieTheme.typography.sectionTitle,
            color = MovieTheme.colors.white,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space8))
        Text(
            text = stringResource(R.string.bookmark_empty_desc),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
            textAlign = TextAlign.Center,
        )
    }
}

/** "보관함" 제목 + 오른쪽 "총 12편". */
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

/** 하루치 카드: 날짜/편수 → 점선 → 그날 저장한 영화 목록. */
@Composable
private fun BookmarkDayCard(
    day: BookmarkDayUiModel,
    onMovieClick : (BookmarkMovieUiModel) -> Unit
) {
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
                text = if (day.showYear) {
                    stringResource(R.string.bookmark_day_title_with_year, day.year, day.month, day.day)
                } else {
                    stringResource(R.string.bookmark_day_title, day.month, day.day)
                },
                modifier = Modifier.weight(1f),
                style = MovieTheme.typography.sectionTitle,
                color = MovieTheme.colors.white,
            )
            Text(
                text = stringResource(R.string.bookmark_day_count, day.movies.size),
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
            )
        }

        DashedDivider()

        Column(
            modifier = Modifier.padding(MovieSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap),
        ) {
            day.movies.forEach { movie ->
                BookmarkMovieRow(
                    movie = movie,
                    onClick = { onMovieClick(movie) },
                )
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

/** 영화 한 줄: 왼쪽 포스터, 오른쪽 제목(1줄) + 줄거리(2줄). */
@Composable
private fun BookmarkMovieRow(
    movie: BookmarkMovieUiModel,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
            BookmarkMovieUiModel(1, "리틀 포레스트", "도시에서 지친 혜원은 고향 집으로 내려와 직접 기른 작물로 사계절 밥을 지어 먹는다.", "", "movie"),
            BookmarkMovieUiModel(2, "카모메 식당", "헬싱키 골목의 작은 일본 식당, 손님 없는 가게에 하나둘 사람들이 모여든다.", "", "movie"),
            BookmarkMovieUiModel(3, "패터슨", "버스 운전사 패터슨의 평범한 일주일, 그리고 그가 매일 쓰는 시.", "", "movie"),
        )
        BookmarkContent(
            totalCount = 6,
            days = listOf(
                BookmarkDayUiModel(20261117, 2026, 11, 17, showYear = false, movies = movies),
                BookmarkDayUiModel(20261102, 2026, 11, 2, showYear = false, movies = movies.take(2)),
                BookmarkDayUiModel(20251229, 2025, 12, 29, showYear = true, movies = movies.take(1)),
            ),
            onMovieClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun BookmarkEmptyPreview() {
    MovieTheme {
        BookmarkContent(
            totalCount = 0,
            days = emptyList(),
            onMovieClick = {},
        )
    }
}
