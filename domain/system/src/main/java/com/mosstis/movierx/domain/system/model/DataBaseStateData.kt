package com.mosstis.movierx.domain.system.model

data class DataBaseStateData(
    val movies : Int,
    val providers : Int,
    val lastStarted : String?,
    val lastFinished : String?
)
