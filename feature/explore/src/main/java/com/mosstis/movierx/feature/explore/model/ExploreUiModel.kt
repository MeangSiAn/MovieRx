package com.mosstis.movierx.feature.explore.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.TitleSummary
import com.mosstis.movierx.domain.provider.model.Provider

/** 상단 배너 한 장. 백오피스에서 운영자가 설정한 큐레이션. */
@Immutable
data class ExploreBannerUiModel(
    val id: Int,
    val mediaType: String,   // 상세 이동 시 Detail(mediaType, itemId)에 필요
    val label: String,       // 처방전 PICK
    val subtitle: String,    // 세 자매와 막내의 사계절
    val title: String,       // 바닷마을 다이어리
    val backdropUrl: String,
    val ottName: String,     // 티빙
    val ottLogoUrl: String,
    val metaText: String,    // 2015 · 드라마 · ★ 7.9
)

/** OTT 바로가기 한 칸. */
@Immutable
data class ExploreOttUiModel(
    val id: Int,
    val name: String,        // 넷플릭스
    val logoUrl: String,
)

/** TOP 10 한 칸. */
@Immutable
data class ExploreRankUiModel(
    val rank: Int,           // 1 ~ 10
    val id: Int,
    val mediaType: String,
    val title: String,
    val posterUrl: String,
    val ottLogoUrl: String,
)

/**
 * 작품 요약 → 배너. [label]은 배너 왼쪽 위 뱃지 문구(예: 처방전 PICK)로, 문자열 리소스라 화면에서 받아 넘긴다.
 * 줄거리를 부제로 쓰고, OTT는 첫 번째 것만 보여준다.
 */
fun TitleSummary.toBannerUiModel(label: String): ExploreBannerUiModel {
    val ott = ottList.firstOrNull()
    return ExploreBannerUiModel(
        id = id,
        mediaType = mediaType,
        label = label,
        subtitle = content,
        title = title,
        backdropUrl = backdrop.ifEmpty { largePoster }, // 배경이 없는 작품은 포스터로 대신
        ottName = ott?.name.orEmpty(),
        ottLogoUrl = ott?.logoImg.orEmpty(),
        // 2015 · 드라마 · ★ 7.9 (빈 값은 빠진다)
        metaText = listOf(
            year,
            genres.firstOrNull()?.name.orEmpty(),
            if (point > 0f) "★ %.1f".format(point) else "",
        ).filter { it.isNotBlank() }.joinToString(" · "),
    )
}

fun Provider.toOttUiModel() : ExploreOttUiModel {
    return ExploreOttUiModel(
        id = this.id.toInt(),
        name = this.ottNameKo,
        logoUrl = this.logoImg
    )
}

/**
 * 작품 요약 → TOP 10 한 칸. 순위는 리스트 순서로 매긴다.
 * [selectedOttId]가 있으면 그 OTT 로고를, 없으면 첫 번째 OTT 로고를 보여준다.
 */
fun TitleSummary.toRankUiModel(rank: Int, selectedOttId: Int): ExploreRankUiModel {
    val ott = ottList.firstOrNull { it.id == selectedOttId } ?: ottList.firstOrNull()
    return ExploreRankUiModel(
        rank = rank,
        id = id,
        mediaType = mediaType,
        title = title,
        posterUrl = smallPoster.ifEmpty { largePoster },
        ottLogoUrl = ott?.logoImg.orEmpty(),
    )
}

fun List<TitleSummary>.toRankUiModels(selectedOttId: Int): List<ExploreRankUiModel> =
    take(10).mapIndexed { index, item -> item.toRankUiModel(rank = index + 1, selectedOttId = selectedOttId) }

fun List<TitleSummary>.toBannerUiModels(label: String): List<ExploreBannerUiModel> =
    map { it.toBannerUiModel(label) }

fun List<Provider>.toProviderUiModel() : List<ExploreOttUiModel> =
    map { it.toOttUiModel() }