package com.mosstis.movierx.data.movie.repository

import com.mosstis.movierx.core.network.MovieApi
import com.mosstis.movierx.core.network.safeApiCall
import com.mosstis.movierx.data.movie.mapper.toDomain
import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.RecommendMovieData
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi
) : MovieRepository {
    override suspend fun getRecommendMovie(req : RequestRecommendMovie): RecommendMovieData {
        return safeApiCall {
            movieApi.getRecommendMovie(
                count = req.count,
                genre = req.genreIds.joinToString(","),
                provider = req.provider.joinToString(",").ifEmpty { null },
                available = req.available,
                koTitle = req.koTitle,
                minRating = req.minRating,
                maxRuntime = req.maxRuntime,
            )
        }.toDomain()
    }

    override suspend fun getMovieDetail(movieId: Int): MovieDetail {
        return safeApiCall {
            movieApi.getMovieDetail(movieId).toDomain()
        }
    }
}
