package com.mosstis.movierx.feature.bookmark.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.ResponseBookMark
import java.util.Calendar

/** 보관함 카드 하나 = 같은 날 저장한 영화 묶음. */
@Immutable
data class BookmarkDayUiModel(
    val dayKey: Int,                     // 20261117 (카드 key로 쓴다)
    val year: Int,
    val month: Int,                      // 1~12
    val day: Int,
    val showYear: Boolean,               // 올해가 아니면 연도까지 표시
    val movies: List<BookmarkMovieUiModel>,
)

/** 카드 안의 영화 한 줄: 왼쪽 포스터, 오른쪽 제목 + 줄거리. */
@Immutable
data class BookmarkMovieUiModel(
    val id: Int,
    val title: String,
    val overview: String,
    val poster: String,
    val mediaType: String,   // 상세 이동 시 Detail(mediaType, itemId)에 필요
)

fun ResponseBookMark.toUiModel(): BookmarkMovieUiModel = BookmarkMovieUiModel(
    id = id,
    title = title,
    overview = overView,
    poster = poster,
    mediaType = mediaType,
)

/**
 * 저장 시각(savedAt)의 날짜(기기 시간대 기준)로 묶는다.
 * 입력이 최신 저장순이면 groupBy가 처음 나온 순서를 유지하므로 카드도, 카드 안 영화도 최신순이 된다.
 * minSdk 24라 java.time 대신 Calendar를 쓴다.
 */
fun List<ResponseBookMark>.toDayUiModels(): List<BookmarkDayUiModel> {
    val calendar = Calendar.getInstance()
    val currentYear = calendar.get(Calendar.YEAR)

    return groupBy { bookmark ->
        calendar.timeInMillis = bookmark.savedAt
        calendar.get(Calendar.YEAR) * 10_000 +
            (calendar.get(Calendar.MONTH) + 1) * 100 +
            calendar.get(Calendar.DAY_OF_MONTH)
    }.map { (dayKey, bookmarks) ->
        val year = dayKey / 10_000
        BookmarkDayUiModel(
            dayKey = dayKey,
            year = year,
            month = dayKey / 100 % 100,
            day = dayKey % 100,
            showYear = year != currentYear,
            movies = bookmarks.map { it.toUiModel() },
        )
    }
}
