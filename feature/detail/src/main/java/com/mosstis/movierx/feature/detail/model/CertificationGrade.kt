package com.mosstis.movierx.feature.detail.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.mosstis.movierx.feature.detail.R

/** 관람 등급 배지: 배지 글자(15+) + 옆 문구(15세이상). */
enum class CertificationGrade(
    val badgeText: String,
    @StringRes val labelRes: Int,
) {
    ALL(badgeText = "ALL", labelRes = R.string.detail_cert_all),
    AGE_12(badgeText = "12+", labelRes = R.string.detail_cert_12),
    AGE_15(badgeText = "15+", labelRes = R.string.detail_cert_15),
    ADULT(badgeText = "19+", labelRes = R.string.detail_cert_adult),
    ;

    companion object {
        /** 서버 관람 등급(ALL / 12 / 15 / 18 / 19 / R) → 등급. 값이 없거나 모르는 값이면 null(배지 숨김) **/
        fun from(certification: String): CertificationGrade? = when (certification.trim().uppercase()) {
            "ALL" -> ALL
            "12" -> AGE_12
            "15" -> AGE_15
            "18", "19", "R" -> ADULT
            else -> null
        }
    }
}

/** 배지 색 (국내 등급 표기 관례: 전체 초록 / 12 노랑 / 15 주황 / 청불 빨강). Compose Color라서 enum 밖에 둔다. */
val CertificationGrade.color: Color
    get() = when (this) {
        CertificationGrade.ALL -> Color(0xFF2E9E4F)
        CertificationGrade.AGE_12 -> Color(0xFFE0A800)
        CertificationGrade.AGE_15 -> Color(0xFFF07D1A)
        CertificationGrade.ADULT -> Color(0xFFD9363E)
    }
