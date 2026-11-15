package com.mosstis.movierx.data.movie.repository

import com.mosstis.movierx.core.network.MovieApi
import com.mosstis.movierx.core.network.safeApiCall
import com.mosstis.movierx.data.movie.mapper.toDomain
import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.RecommendMovieData
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi
) : MovieRepository {
    override suspend fun getRecommendMovie(req : RequestRecommendMovie): RecommendMovieData {
        return safeApiCall {
            movieApi.getRecommendMovie(
                mediaType = req.mediaType,
                count = req.count,
                genre = req.genreIds.joinToString("|").ifEmpty { null }, // | = OR (, 는 AND라 결과가 거의 안 나옴)
                provider = req.provider.joinToString(",").ifEmpty { null },
                origin = req.origin,
                available = req.available,
                koTitle = req.koTitle,
                minRating = req.minRating,
                maxRuntime = req.maxRuntime,
                yearFrom = req.yearFrom,
            )
        }.toDomain()
    }

    override suspend fun getMovieDetail(mediaType: String, itemId: Int): MovieDetail {
        return safeApiCall {
            movieApi.getMovieDetail(mediaType, itemId).toDomain()
        }
    }

    override suspend fun getConnectionMovie(req : RequestConnectionMovie): RecommendMovieData {
        return safeApiCall {
            movieApi.getConnectionMovie(
                mediaType = req.mediaType,
                itemId = req.itemId,
                count = req.count,
                provider = req.provider.joinToString(",").ifEmpty { null },
            )
        }.toDomain()
    }
}
