package com.mosstis.movierx.data.provider.repository

import com.mosstis.movierx.core.datastore.datasource.MovieRxPreferencesDataSource
import com.mosstis.movierx.core.network.MovieApi
import com.mosstis.movierx.core.network.safeApiCall
import com.mosstis.movierx.data.provider.mapper.toDomain
import com.mosstis.movierx.domain.provider.model.ProviderData
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import javax.inject.Inject

class ProviderRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi,
    private val prefDataSource : MovieRxPreferencesDataSource
) : ProviderRepository {
    override suspend fun getProviders(): ProviderData {
        return safeApiCall { movieApi.getProviders() }.toDomain()
    }

    override suspend fun saveProviders(ids: Set<String>) {
        prefDataSource.saveSelectedProviders(ids)
    }

    override suspend fun getDataStoreProvider() : Set<String> {
        return prefDataSource.getSelectedProviders()
    }

    override suspend fun isOttSelectCompleted(): Boolean {
        return prefDataSource.isOttSelectCompleted()
    }
}
