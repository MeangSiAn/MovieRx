package com.mosstis.movierx.feature.bookmark.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** 보관함 카드 하나 = 처방 한 건. */
@Immutable
data class BookmarkPrescriptionUiModel(
    val issueNumber: String,             // 1102-0031 (카드 key로도 쓴다)
    val title: String,                   // 11월 2일 저녁분
    val moodLabel: String,               // 지쳤어요
    val moodColor: Color,                // 기분 점 색
    val takenTitle: String?,             // 복용한 영화 제목. null이면 "복용 안 함"
    val movies: List<BookmarkMovieUiModel>,
)

/** 처방 카드 안의 영화 한 줄: 왼쪽 포스터, 오른쪽 제목 + 줄거리. */
@Immutable
data class BookmarkMovieUiModel(
    val id: Int,
    val title: String,
    val overview: String,
    val poster: String,
)
