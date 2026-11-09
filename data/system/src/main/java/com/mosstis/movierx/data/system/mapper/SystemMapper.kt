package com.mosstis.movierx.data.system.mapper

import com.mosstis.movierx.core.network.model.DataBaseStateResponse
import com.mosstis.movierx.core.network.model.HealthResponse
import com.mosstis.movierx.domain.system.model.DataBaseStateData
import com.mosstis.movierx.domain.system.model.HealthData
import kotlin.String

internal fun HealthResponse.toDomain() : HealthData {
    return HealthData(
        ok = this.isOk,
        syncing = this.syncing,
        movies = this.moviesCount
    )
}

internal fun DataBaseStateResponse.toDomain() : DataBaseStateData {
    return DataBaseStateData(
        movies = this.moviesCount,
        providers = this.providersCount,
        lastStarted = this.sync.lastStarted,
        lastFinished = this.sync.lastFinished
    )
}