package com.mosstis.movierx.feature.detail.model

import androidx.compose.runtime.Immutable

/** 상세 화면 '볼 수 있는 곳'의 OTT 한 줄. */
@Immutable
data class DetailWatchProviderUiModel(
    val id: Int,
    val name: String,          // 넷플릭스
    val statusText: String,    // 구독 중 / 구독 · 구독 안 함 / 대여
    val isSubscribed: Boolean, // true면 상태 문구를 강조(흰색 굵게)
)
