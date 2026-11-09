package com.mosstis.movierx.domain.provider.model

data class ProviderData(
    val providers : List<Provider>
)

data class Provider(
    val id : String,
    val ottNameKo : String,
    val ottNameEn : String,
    val logoImg : String,
    val totalCount : Int
)