package com.mosstis.movierx.core.network

import com.mosstis.movierx.core.network.model.DataBaseStateResponse
import com.mosstis.movierx.core.network.model.HealthResponse
import com.mosstis.movierx.core.network.model.MovieDetailResponse
import com.mosstis.movierx.core.network.model.ProviderListResponse
import com.mosstis.movierx.core.network.model.TitleListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface MovieApi {
    @GET("health")
    suspend fun getHealthCheck() : HealthResponse // Server 상태 체크

    @GET("api/status")
    suspend fun getDataBaseState() : DataBaseStateResponse // 서버 DB 상태체크

    @GET("api/providers")
    suspend fun getProviders() : ProviderListResponse // OTT 리스트 가져오기

    // 작품 목록 가져오기 (sort로 최신/인기/평점 정렬)
    @GET("api/titles")
    suspend fun getTitles(
        @Query("limit") count : Int,
        @Query("media_type") mediaType : String, // movie / tv / all
        @Query("provider") providerId: Int?,   // null이면 파라미터 생략 → 전체 OTT
        @Query("sort") sort : String, // 정렬
        @Query("origin") origin : String?,     // null이면 파라미터 생략 → 국내 + 해외
        @Query("available") available : Boolean,
        @Query("ko_title") koTitle : Boolean,
    ) : TitleListResponse

    // 랜덤 영화 가져오기
    @GET("api/titles/random")
    suspend fun getRecommendMovie(
        @Query("media_type") mediaType : String, // movie / tv / all
        @Query("count") count : Int,
        @Query("genre") genre : String?,     // | = OR, null이면 파라미터 생략 → 장르 제한 없음
        @Query("provider") provider : String?, // null이면 파라미터 생략 → 전체 OTT
        @Query("origin") origin : String?,     // null이면 파라미터 생략 → 국내 + 해외
        @Query("available") available : Boolean,
        @Query("ko_title") koTitle : Boolean,
        @Query("min_rating") minRating : Int,
        @Query("max_runtime") maxRuntime : Int?, // null이면 파라미터 생략 → 시간 제한 없음
        @Query("year_from") yearFrom : Int?,     // null이면 파라미터 생략 → 연도 제한 없음
    ) : TitleListResponse // 추천영화 가져오기

    @GET("api/titles/{media_type}/{item_id}")
    suspend fun getMovieDetail(
        @Path("media_type") mediaType : String,
        @Path("item_id") itemId : Int,
    ) : MovieDetailResponse

    // 서버는 개수를 count가 아니라 limit으로 받는다
    @GET("api/titles/{media_type}/{item_id}/recommendations")
    suspend fun getConnectionMovie(
        @Path("media_type") mediaType : String,
        @Path("item_id") itemId : Int,
        @Query("limit") count : Int,
        @Query("provider") provider : String?, // null이면 파라미터 생략 → 전체 OTT
    ) : TitleListResponse // 연관영화 가져오기

    // 영화 검색
    @GET("api/titles/search")
    suspend fun getSearchMovies(
        @Query("keyword") keyWord : String,
        @Query("page") page : Int,             // 1부터 시작
        @Query("media_type") mediaType : String,
        @Query("limit") count : Int,
        @Query("available") available : Boolean,
        @Query("ko_title") koTitle : Boolean
    ) : TitleListResponse
}