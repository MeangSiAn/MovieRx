package com.mosstis.movierx.domain.movie.repository

import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.RecommendMovieData
import com.mosstis.movierx.domain.movie.model.RequestBookMark
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie
import com.mosstis.movierx.domain.movie.model.ResponseBookMark
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getRecommendMovie(req : RequestRecommendMovie) : RecommendMovieData
    suspend fun getMovieDetail(mediaType : String, itemId : Int) : MovieDetail
    suspend fun getConnectionMovie(req : RequestConnectionMovie) : RecommendMovieData

    suspend fun saveBookMark(req : RequestBookMark)
    suspend fun deleteBookMark(itemId : Int, mediaType: String)
    fun getTargetBookMark(itemId : Int, mediaType: String) : Flow<ResponseBookMark?> // 특정 북마크 정보 가져오기
    fun getBookMarkList() : Flow<List<ResponseBookMark>> // 모든 북마크 들고오기
    suspend fun deleteAllBookmark()
}
