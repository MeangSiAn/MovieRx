package com.mosstis.movierx.feature.detail.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.MoviePerson

@Immutable
data class DetailCastUiModel(
    val id : Int,
    val name : String,
    val character : String,
    val castImg : String
)

fun List<MoviePerson>.toUiModels() : List<DetailCastUiModel> {
    return this.map { data ->
        DetailCastUiModel(
            id = data.id,
            name = data.name,
            character = data.character,
            castImg = data.profileImg
        )
    }
}
