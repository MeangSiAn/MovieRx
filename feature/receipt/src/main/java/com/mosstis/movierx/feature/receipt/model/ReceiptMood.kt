package com.mosstis.movierx.feature.receipt.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.R

/**
 * 문진표 1번 질문(처방받고 싶은 종류) 선택지. 화면에 나오는 순서대로 선언한다.
 * [genreIds]는 서버 장르 id(`/api/genres`)로, 처방 요청 시 이 종류에 맞는 장르로 쓴다. (비어 있으면 장르 제한 없음)
 */
enum class ReceiptMood(
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val directionRes: Int, // 처방 결과의 '처방 방향' 문구
    val genreIds: List<Int>,
) {
    TIRED(
        labelRes = R.string.receipt_mood_tired,
        descriptionRes = R.string.receipt_mood_tired_desc,
        directionRes = R.string.receipt_mood_tired_direction,
        genreIds = listOf(35), // 코미디
    ),
    GLOOMY(
        labelRes = R.string.receipt_mood_gloomy,
        descriptionRes = R.string.receipt_mood_gloomy_desc,
        directionRes = R.string.receipt_mood_gloomy_direction,
        genreIds = listOf(10749), // 로맨스
    ),
    ANXIOUS(
        labelRes = R.string.receipt_mood_anxious,
        descriptionRes = R.string.receipt_mood_anxious_desc,
        directionRes = R.string.receipt_mood_anxious_direction,
        genreIds = listOf(27, 53, 80), // 공포, 스릴러, 범죄
    ),
    EXCITED(
        labelRes = R.string.receipt_mood_excited,
        descriptionRes = R.string.receipt_mood_excited_desc,
        directionRes = R.string.receipt_mood_excited_direction,
        genreIds = listOf(16), // 애니메이션
    ),
    FRUSTRATED(
        labelRes = R.string.receipt_mood_frustrated,
        descriptionRes = R.string.receipt_mood_frustrated_desc,
        directionRes = R.string.receipt_mood_frustrated_direction,
        genreIds = listOf(14, 878), // 판타지, SF
    ),
    BORED(
        labelRes = R.string.receipt_mood_bored,
        descriptionRes = R.string.receipt_mood_bored_desc,
        directionRes = R.string.receipt_mood_bored_direction,
        genreIds = listOf(28, 80), // 액션, 범죄
    ),
    HISTORY(
        labelRes = R.string.receipt_mood_history,
        descriptionRes = R.string.receipt_mood_history_desc,
        directionRes = R.string.receipt_mood_history_direction,
        genreIds = listOf(36, 10752), // 역사, 전쟁
    ),
    DOCUMENTARY(
        labelRes = R.string.receipt_mood_documentary,
        descriptionRes = R.string.receipt_mood_documentary_desc,
        directionRes = R.string.receipt_mood_documentary_direction,
        genreIds = listOf(99), // 다큐멘터리
    ),
    RANDOM(
        labelRes = R.string.receipt_mood_random,
        descriptionRes = R.string.receipt_mood_random_desc,
        directionRes = R.string.receipt_mood_random_direction,
        genreIds = emptyList(), // 장르 제한 없음
    ),
}

/** 카드의 점 색상. 테마 색은 Composable 안에서만 읽을 수 있어서 enum 밖에 둔다. */
val ReceiptMood.color: Color
    @Composable
    @ReadOnlyComposable
    get() {
        val colors = MovieTheme.colors
        return when (this) {
            ReceiptMood.TIRED -> colors.moodTired
            ReceiptMood.GLOOMY -> colors.moodGloomy
            ReceiptMood.ANXIOUS -> colors.moodAnxious
            ReceiptMood.EXCITED -> colors.moodExcited
            ReceiptMood.FRUSTRATED -> colors.moodFrustrated
            ReceiptMood.BORED -> colors.moodBored
            ReceiptMood.HISTORY -> colors.moodHistory
            ReceiptMood.DOCUMENTARY -> colors.moodDocumentary
            ReceiptMood.RANDOM -> colors.moodRandom
        }
    }
