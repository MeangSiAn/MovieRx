package com.mosstis.movierx.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    @SerialName("ok") val isOk : Boolean,
    @SerialName("syncing") val syncing : Boolean,
    @SerialName("movies") val moviesCount : Int,
)
