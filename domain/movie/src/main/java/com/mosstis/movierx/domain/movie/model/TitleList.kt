package com.mosstis.movierx.domain.movie.model

data class TitleList(
    val page : Int,
    val limit : Int,
    val total : Int,
    val totalPage : Int,
    val movies : List<TitleSummary>
)

data class TitleSummary(
    val id : Int,
    val mediaType : String,    // movie / tv — 상세 조회 경로에 필요
    val title : String,
    val content : String,
    val year : String,
    val point : Float,
    val runningTime : Int,
    val smallPoster : String,
    val largePoster : String,
    val backdrop : String,     // 가로 배경 이미지 (둘러보기 배너)
    val genres : List<MovieGenre>,
    val ottList : List<Otts>
)
