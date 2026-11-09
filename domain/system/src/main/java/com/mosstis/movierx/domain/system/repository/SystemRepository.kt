package com.mosstis.movierx.domain.system.repository

import com.mosstis.movierx.domain.system.model.DataBaseStateData
import com.mosstis.movierx.domain.system.model.HealthData

interface SystemRepository {
    suspend fun getHealthCheck() : HealthData
    suspend fun getDataBaseCheck() : DataBaseStateData
}