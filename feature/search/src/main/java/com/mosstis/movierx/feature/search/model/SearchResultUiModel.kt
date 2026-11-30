package com.mosstis.movierx.feature.search.model

/** 검색 결과 한 줄. */
data class SearchResultUiModel(
    val id: Int,
    val mediaType: String,  // movie / tv
    val title: String,
    val posterUrl: String,
    val year: String,       // 2018
    val ottName: String?,   // 내 OTT 중 볼 수 있는 곳. null이면 "내 OTT에 없음"
)
