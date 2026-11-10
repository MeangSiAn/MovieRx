package com.mosstis.movierx.feature.receipt.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.RecommendMovie

/** 처방 결과 화면의 영화 한 줄. */
@Immutable
data class ReceiptMovieUiModel(
    val id: Int,
    val title: String,           // 리틀 포레스트
    val posterUrl: String?,      // null이면 회색 포스터 자리만 보여준다
    val year: String,            // 2018
    val rating: Float,           // 7.4
    val runtimeMinutes: Int,     // 103
    val providersName: List<String>,    // 넷플릭스
    val reason: String? = null,  // 처방 사유. 값이 있는 영화만 아래에 사유 블록을 펼쳐 보여준다
)

/**
 * 서버 추천 결과 → 처방 결과 화면 모델.
 * 디자인상 처방 사유는 첫 번째(대표) 영화에만 보여주므로 [showReason]이 true일 때만 content를 사유로 쓴다.
 */
fun RecommendMovie.toReceiptMovieUiModel(showReason: Boolean): ReceiptMovieUiModel =
    ReceiptMovieUiModel(
        id = id,
        title = title,
        posterUrl = smallPoster, // 도메인 모델에 포스터 필드가 아직 없음
        year = year,
        rating = point,
        runtimeMinutes = runningTime,
        providersName = ottList.map { it.ottName }.toList(),
        reason = content.takeIf { showReason && it.isNotBlank() },
    )
