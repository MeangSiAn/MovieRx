package com.mosstis.movierx.feature.ottselect

import com.mosstis.movierx.domain.provider.model.ProviderData
import com.mosstis.movierx.domain.provider.repository.ProviderRepository

class FakeProviderRepository : ProviderRepository {
    var providerData = ProviderData(providers = emptyList())
    var getProvidersError: Throwable? = null
    var saveError: Throwable? = null
    var ottSelectCompleted = false

    val savedIds = mutableListOf<Set<String>>()

    override suspend fun getProviders(): ProviderData {
        getProvidersError?.let { throw it }
        return providerData
    }

    override suspend fun saveProviders(ids: Set<String>) {
        saveError?.let { throw it }
        savedIds += ids
    }

    /** 실제 DataStore처럼 마지막으로 저장한 값을 돌려준다. 저장한 적이 없으면 빈 Set. */
    override suspend fun getDataStoreProvider(): Set<String> =
        savedIds.lastOrNull() ?: emptySet()

    override suspend fun isOttSelectCompleted(): Boolean = ottSelectCompleted
}
