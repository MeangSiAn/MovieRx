package com.mosstis.movierx.feature.detail.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.Otts

/** 상세 화면 '볼 수 있는 곳'의 OTT 한 줄. */
@Immutable
data class DetailWatchProviderUiModel(
    val id: Int,
    val name: String,          // 넷플릭스
    val isSubscribed: Boolean, // true: "구독 중"(흰색 굵게) / false: "구독 안 함"
    val imgLogo : String,
    val link : String
)

/** 영화의 OTT 목록을 내가 구독 중인 OTT id와 비교해 화면용 목록으로 만든다. */
fun List<Otts>.toUiModels(subscribedIds: Set<Int>): List<DetailWatchProviderUiModel> =
    map { ott ->
        DetailWatchProviderUiModel(
            id = ott.id,
            name = ott.name,
            isSubscribed = ott.id in subscribedIds,
            imgLogo = ott.logoImg,
            link = ott.link
        )
    }
