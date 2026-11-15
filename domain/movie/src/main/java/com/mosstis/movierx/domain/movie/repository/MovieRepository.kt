package com.mosstis.movierx.domain.movie.repository

import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.RecommendMovieData
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie

interface MovieRepository {
    suspend fun getRecommendMovie(req : RequestRecommendMovie) : RecommendMovieData
    suspend fun getMovieDetail(mediaType : String, itemId : Int) : MovieDetail
    suspend fun getConnectionMovie(req : RequestConnectionMovie) : RecommendMovieData
}
