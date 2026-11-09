package com.mosstis.movierx.data.provider.mapper

import com.mosstis.movierx.core.network.model.ProviderListResponse
import com.mosstis.movierx.core.network.model.ProvidersResponse
import com.mosstis.movierx.domain.provider.model.Provider
import com.mosstis.movierx.domain.provider.model.ProviderData

internal fun ProviderListResponse.toDomain() : ProviderData {
    return ProviderData(
        providers = this.providerList.map { it.toDomain() }
    )
}

internal fun ProvidersResponse.toDomain() : Provider {
    return Provider(
        id = this.id.toString(),
        ottNameKo = this.nameKo,
        ottNameEn = this.nameEn,
        logoImg = this.logo,
        totalCount = this.count
    )
}
