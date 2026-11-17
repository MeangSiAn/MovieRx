package com.mosstis.movierx.domain.movie.model

data class ResponseBookMark(
    val id : Int,
    val mediaType : String,
    val poster : String,
    val title : String,
    val overView : String,
    val savedAt : Long
)
