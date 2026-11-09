package com.mosstis.movierx.domain.system.model

data class HealthData(
    val ok : Boolean,
    val syncing : Boolean,
    val movies : Int
)