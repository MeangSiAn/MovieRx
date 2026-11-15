package com.mosstis.movierx.feature.receipt.model

import androidx.annotation.StringRes
import com.mosstis.movierx.feature.receipt.R

/**
 * 문진표 4번 질문(볼 수 있는 시간) 선택지. 화면에 나오는 순서대로 선언한다.
 * [maxRuntimeMinutes]는 처방 요청 시 상영 시간 상한으로 쓰고, null이면 제한 없음.
 */
enum class ReceiptTime(
    @StringRes val labelRes: Int,
    val maxRuntimeMinutes: Int?,
) {
    WITHIN_100(
        labelRes = R.string.receipt_time_within_100,
        maxRuntimeMinutes = 100,
    ),
    WITHIN_120(
        labelRes = R.string.receipt_time_within_120,
        maxRuntimeMinutes = 120,
    ),
    ANY(
        labelRes = R.string.receipt_time_any,
        maxRuntimeMinutes = null,
    ),
}
