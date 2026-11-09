package com.mosstis.movierx.feature.splash

import com.mosstis.movierx.domain.provider.model.ProviderData
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import com.mosstis.movierx.domain.system.model.DataBaseStateData
import com.mosstis.movierx.domain.system.model.HealthData
import com.mosstis.movierx.domain.system.repository.SystemRepository

class FakeSystemRepository : SystemRepository {
    var health = HealthData(ok = true, syncing = false, movies = 100)
    var database = DataBaseStateData(
        movies = 100,
        providers = 10,
        lastStarted = null,
        lastFinished = null,
    )
    var error: Throwable? = null

    override suspend fun getHealthCheck(): HealthData {
        error?.let { throw it }
        return health
    }

    override suspend fun getDataBaseCheck(): DataBaseStateData {
        error?.let { throw it }
        return database
    }
}

class FakeProviderRepository : ProviderRepository {
    var ottSelectCompleted = false
    var ottSelectCompletedError: Throwable? = null

    override suspend fun getProviders(): ProviderData = ProviderData(providers = emptyList())

    override suspend fun saveProviders(ids: Set<String>) = Unit

    override suspend fun getDataStoreProvider(): Set<String> = emptySet()

    override suspend fun isOttSelectCompleted(): Boolean {
        ottSelectCompletedError?.let { throw it }
        return ottSelectCompleted
    }
}
