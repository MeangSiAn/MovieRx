package com.mosstis.movierx.feature.search.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.TitleSummary

/** 검색 결과 한 줄. */
@Immutable
data class SearchResultUiModel(
    val id: Int,
    val mediaType: String,  // movie / tv
    val title: String,
    val posterUrl: String,
    val year: String,       // 2018
    val ottName: String?,   // 내 OTT 중 볼 수 있는 곳. null이면 "내 OTT에 없음"
)

/** 작품 요약 → 검색 결과 한 줄. OTT는 첫 번째 것만 보여주고, 없으면 null("내 OTT에 없음"). */
fun TitleSummary.toSearchResultUiModel(): SearchResultUiModel =
    SearchResultUiModel(
        id = id,
        mediaType = mediaType,
        title = title,
        posterUrl = smallPoster.ifEmpty { largePoster }, // 목록용 작은 포스터, 없으면 큰 포스터
        year = year,
        ottName = ottList.firstOrNull()?.name,
    )

fun List<TitleSummary>.toSearchResultUiModels(): List<SearchResultUiModel> =
    map { it.toSearchResultUiModel() }
