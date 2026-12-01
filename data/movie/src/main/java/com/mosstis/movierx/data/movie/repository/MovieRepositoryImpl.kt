package com.mosstis.movierx.data.movie.repository

import com.mosstis.movierx.core.database.dao.BookmarkDao
import com.mosstis.movierx.core.network.MovieApi
import com.mosstis.movierx.core.network.safeApiCall
import com.mosstis.movierx.data.movie.mapper.toDomain
import com.mosstis.movierx.data.movie.mapper.toEntity
import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.TitleList
import com.mosstis.movierx.domain.movie.model.RequestBookMark
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie
import com.mosstis.movierx.domain.movie.model.RequestTitles
import com.mosstis.movierx.domain.movie.model.ResponseBookMark
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi,
    private val movieDao : BookmarkDao
) : MovieRepository {

    /** 작품 목록 조회 (정렬 기준별) **/
    override suspend fun getTitles(req: RequestTitles): TitleList {
        return safeApiCall {
            movieApi.getTitles(
                count = req.count,
                mediaType = req.mediaType,
                providerId = req.providerId,
                sort = req.sort,
                origin = req.origin,
                available = req.available,
                koTitle = req.koTitle
            ).toDomain()
        }
    }

    /** 추천 영화 조회 **/
    override suspend fun getRecommendMovie(req : RequestRecommendMovie): TitleList {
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

    /** 영화 상세 조회 **/
    override suspend fun getMovieDetail(mediaType: String, itemId: Int): MovieDetail {
        return safeApiCall {
            movieApi.getMovieDetail(mediaType, itemId).toDomain()
        }
    }

    /** 연관 영화 조회 **/
    override suspend fun getConnectionMovie(req : RequestConnectionMovie): TitleList {
        return safeApiCall {
            movieApi.getConnectionMovie(
                mediaType = req.mediaType,
                itemId = req.itemId ?: -1,
                count = req.count,
                provider = req.provider.joinToString(",").ifEmpty { null },
            )
        }.toDomain()
    }

    /** 영화 검색 **/
    override suspend fun getSearchMovies(req: RequestConnectionMovie): TitleList {
        return safeApiCall {
            movieApi.getSearchMovies(
                keyWord = req.keyWord,
                page = req.page,
                mediaType = req.mediaType,
                count = req.count,
                available = req.available,
                koTitle = req.koTitle,
            )
        }.toDomain()
    }


    /** BookMark 저장 (Room) **/
    override suspend fun saveBookMark(req: RequestBookMark) {
        movieDao.upsert(req.toEntity())
    }

    /** BookMark 제거 (Room) **/
    override suspend fun deleteBookMark(itemId: Int, mediaType: String) {
        movieDao.delete(itemId, mediaType)
    }

    /** 특정 북마크 정보 가져오기 (Room) **/
    override fun getTargetBookMark(itemId: Int, mediaType: String) : Flow<ResponseBookMark?> {
        val result = movieDao.getTargetBookMark(itemId, mediaType).map {
            it?.toDomain()
        }
        return result
    }

    /** 모든 북마크 가져오기 **/
    override fun getBookMarkList(): Flow<List<ResponseBookMark>> {
        val result = movieDao.getBookMarkList().map { entities ->
            entities.map { it.toDomain() }
        }
        return result
    }

    /** 모든 북마크 삭제 **/
    override suspend fun deleteAllBookmark() {
        movieDao.deleteAll()
    }
}
