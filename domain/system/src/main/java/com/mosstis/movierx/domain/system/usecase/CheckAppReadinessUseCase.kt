package com.mosstis.movierx.domain.system.usecase

import com.mosstis.movierx.domain.system.repository.SystemRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

/** 서버가 정상이고 수집된 영화가 있으면 앱에 진입할 수 있다. 수집 중이어도 영화가 있으면 통과한다. */
class CheckAppReadinessUseCase @Inject constructor(
    private val repository: SystemRepository
) {
    suspend operator fun invoke(): Boolean = coroutineScope {
        val health = async { repository.getHealthCheck() }
        val database = async { repository.getDataBaseCheck() }
        health.await().ok && database.await().movies > 0
    }
}
