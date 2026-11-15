package com.mosstis.movierx.feature.receipt.model

import androidx.annotation.StringRes
import com.mosstis.movierx.feature.receipt.R

/**
 * 문진표 2번 질문(개봉 기간) 선택지. 화면에 나오는 순서대로 선언한다.
 * [yearsAgo]는 올해로부터 몇 년 전까지 볼지이고, null이면 기간 제한 없음.
 * 처방 요청 시 year_from = 올해 - yearsAgo 로 바꿔 보낸다.
 */
enum class ReceiptPeriod(
    @StringRes val labelRes: Int,
    val yearsAgo: Int?,
) {
    ANY(
        labelRes = R.string.receipt_period_any,
        yearsAgo = null,
    ),
    WITHIN_5_YEARS(
        labelRes = R.string.receipt_period_within_5,
        yearsAgo = 5,
    ),
    WITHIN_1_YEAR(
        labelRes = R.string.receipt_period_within_1,
        yearsAgo = 1,
    ),
}
