package com.mosstis.movierx.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProviderListResponse(
    @SerialName("results") val providerList : List<ProvidersResponse>
)
@Serializable
data class ProvidersResponse(
    @SerialName("id") val id : Int,
    @SerialName("name") val nameKo : String,
    @SerialName("name_en") val nameEn : String,
    @SerialName("logo") val logo : String,
    @SerialName("count") val count : Int,
)