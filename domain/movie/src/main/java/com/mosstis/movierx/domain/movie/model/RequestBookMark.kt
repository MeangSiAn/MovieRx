package com.mosstis.movierx.domain.movie.model

data class RequestBookMark(
    val id : Int,
    val mediaType : String,
    val poster : String,
    val title : String,
    val overView : String,
    val savedAt : Long
)
