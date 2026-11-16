package com.mosstis.movierx.data.movie.mapper

import com.mosstis.movierx.core.network.model.MovieDetailResponse
import com.mosstis.movierx.core.network.model.MovieGenreResponse
import com.mosstis.movierx.core.network.model.MovieOttResponse
import com.mosstis.movierx.core.network.model.MoviePersonResponse
import com.mosstis.movierx.core.network.model.MovieProvidersResponse
import com.mosstis.movierx.core.network.model.MovieTrailerResponse
import com.mosstis.movierx.domain.movie.model.MovieAttribution
import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.MovieGenre
import com.mosstis.movierx.domain.movie.model.MoviePerson
import com.mosstis.movierx.domain.movie.model.MovieProviders
import com.mosstis.movierx.domain.movie.model.MovieTrailer
import com.mosstis.movierx.domain.movie.model.Otts

/** DTO에서 비어 있을 수 있는 값은 domain이 non-null이라 기본값으로 채운다. */
internal fun MovieDetailResponse.toDomain() : MovieDetail {
    return MovieDetail(
        id = this.id,
        title = this.movieTitle,
        originalTitle = this.originalTitle.orEmpty(),
        content = this.overview.orEmpty(),
        releaseDate = this.releaseDate.orEmpty(),
        year = this.year?.toString().orEmpty(),
        runningTime = this.runtime ?: 0,
        certification = this.certification.orEmpty(),
        point = this.rating?.toFloat() ?: 0f,
        voteCount = this.voteCount ?: 0,
        poster = this.poster.orEmpty(),
        backdrop = this.backdrop.orEmpty(),
        genres = this.genres.map { it.toDomain() },
        otts = this.ottList.map { it.toDomain() },
        directors = this.directors.map { it.toDomain() },
        cast = this.cast.map { it.toDomain() },
        providers = this.providers?.toDomain() ?: MovieProviders(
            flatrate = emptyList(),
            free = emptyList(),
            ads = emptyList(),
            rent = emptyList(),
            buy = emptyList(),
        ),
        watchLink = this.watchLink.orEmpty(),
        attribution = MovieAttribution(
            tmdb = this.attribution?.tmdb.orEmpty(),
            ott = this.attribution?.ott.orEmpty(),
        ),
        // 시리즈 전용 값은 null 자체가 "없음"이라는 의미라 기본값으로 채우지 않는다
        seasons = this.seasons,
        episodes = this.episodes,
        status = this.status,
        arrivedAt = this.arrivedAt,
        trailer = this.trailer?.toDomain(),
    )
}

internal fun MovieTrailerResponse.toDomain() : MovieTrailer {
    return MovieTrailer(
        key = this.key.orEmpty(),
        name = this.name.orEmpty(),
        language = this.language.orEmpty(),
        url = this.url.orEmpty(),
        embedUrl = this.embedUrl.orEmpty(),
    )
}

internal fun MovieGenreResponse.toDomain() : MovieGenre {
    return MovieGenre(
        id = this.id,
        name = this.name,
    )
}

internal fun MovieOttResponse.toDomain() : Otts {
    return Otts(
        id = this.id,
        name = this.nameKo,
        nameEn = this.nameEn,
        logoImg = this.logo,
        link = this.link
    )
}

internal fun MoviePersonResponse.toDomain() : MoviePerson {
    return MoviePerson(
        id = this.id,
        name = this.name,
        character = this.character.orEmpty(),
        profileImg = this.profile.orEmpty(),
    )
}

internal fun MovieProvidersResponse.toDomain() : MovieProviders {
    return MovieProviders(
        flatrate = this.flatrate.map { it.toDomain() },
        free = this.free.map { it.toDomain() },
        ads = this.ads.map { it.toDomain() },
        rent = this.rent.map { it.toDomain() },
        buy = this.buy.map { it.toDomain() },
    )
}
