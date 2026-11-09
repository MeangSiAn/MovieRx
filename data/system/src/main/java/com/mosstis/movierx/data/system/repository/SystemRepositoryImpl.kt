package com.mosstis.movierx.data.system.repository

import com.mosstis.movierx.core.network.MovieApi
import com.mosstis.movierx.core.network.safeApiCall
import com.mosstis.movierx.data.system.mapper.toDomain
import com.mosstis.movierx.domain.system.model.DataBaseStateData
import com.mosstis.movierx.domain.system.model.HealthData
import com.mosstis.movierx.domain.system.repository.SystemRepository
import javax.inject.Inject

class SystemRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi
) : SystemRepository {
    override suspend fun getHealthCheck() : HealthData {
        return safeApiCall { movieApi.getHealthCheck() }.toDomain()
    }

    override suspend fun getDataBaseCheck() : DataBaseStateData {
        return safeApiCall { movieApi.getDataBaseState() }.toDomain()
    }

}