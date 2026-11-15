package com.mosstis.movierx.feature.receipt.model

import androidx.annotation.StringRes
import com.mosstis.movierx.domain.movie.model.RequestMovie
import com.mosstis.movierx.feature.receipt.R

/**
 * 문진표 3번 질문(국내/해외) 선택지. 화면에 나오는 순서대로 선언한다.
 * [origin]은 처방 요청의 origin 쿼리 값이고, null이면 국내 + 해외 모두.
 */
enum class ReceiptNation(
    @StringRes val labelRes: Int,
    val origin: String?,
) {
    KOREAN(
        labelRes = R.string.receipt_nation_korean,
        origin = RequestMovie.ORIGIN_KOREAN,
    ),
    FOREIGN(
        labelRes = R.string.receipt_nation_foreign,
        origin = RequestMovie.ORIGIN_FOREIGN,
    ),
    ANY(
        labelRes = R.string.receipt_nation_any,
        origin = null,
    ),
}
