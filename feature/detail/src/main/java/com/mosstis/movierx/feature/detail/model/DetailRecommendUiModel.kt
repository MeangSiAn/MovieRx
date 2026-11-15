package com.mosstis.movierx.feature.detail.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.RecommendMovie

@Immutable
data class DetailRecommendUiModel(
    val id : Int,
    val mediaType : String,
    val title : String,
    val point : Float,
    val poster : String,
)
fun List<RecommendMovie>.toUiModels() : List<DetailRecommendUiModel> = map {
    DetailRecommendUiModel(it.id, it.mediaType, it.title, it.point, it.largePoster)
}
