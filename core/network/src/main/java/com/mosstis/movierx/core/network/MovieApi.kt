package com.mosstis.movierx.core.network

import com.mosstis.movierx.core.network.model.DataBaseStateResponse
import com.mosstis.movierx.core.network.model.HealthResponse
import com.mosstis.movierx.core.network.model.MovieDetailResponse
import com.mosstis.movierx.core.network.model.ProviderListResponse
import com.mosstis.movierx.core.network.model.RandomMovieResponse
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

    @GET("api/movies/random")
    suspend fun getRecommendMovie(
        @Query("count") count : Int,
        @Query("genre") genre : String,
        @Query("provider") provider : String?, // null이면 파라미터 생략 → 전체 OTT
        @Query("available") available : Boolean,
        @Query("ko_title") koTitle : Boolean,
        @Query("min_rating") minRating : Int,
        @Query("max_runtime") maxRuntime : Int?, // null이면 파라미터 생략 → 시간 제한 없음
    ) : RandomMovieResponse // 추천영화 가져오기

    @GET("api/movies/{movie_id}")
    suspend fun getMovieDetail(@Path("movie_id") movieId : Int) : MovieDetailResponse
}