package com.mosstis.movierx.domain.provider.repository

import com.mosstis.movierx.domain.provider.model.ProviderData

interface ProviderRepository {
    suspend fun getProviders() : ProviderData
    suspend fun saveProviders(ids : Set<String>)
    suspend fun getDataStoreProvider() : Set<String>
    suspend fun isOttSelectCompleted() : Boolean
}
