package com.mosstis.movierx.feature.splash

import com.mosstis.movierx.core.common.error.AppError
import com.mosstis.movierx.core.common.error.AppException
import com.mosstis.movierx.domain.system.usecase.CheckAppReadinessUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SplashViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val systemRepository = FakeSystemRepository()
    private val providerRepository = FakeProviderRepository()

    private fun createViewModel() = SplashViewModel(
        checkAppReadiness = CheckAppReadinessUseCase(systemRepository),
        providerRepository = providerRepository,
    )

    @Test
    fun `서버가 정상이고 OTT 선택 전이면 Ready(false)가 된다`() {
        providerRepository.ottSelectCompleted = false

        val viewModel = createViewModel()

        assertEquals(
            SplashContract.State.Ready(isOttSelectCompleted = false),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `서버가 정상이고 OTT 선택을 마쳤으면 Ready(true)가 된다`() {
        providerRepository.ottSelectCompleted = true

        val viewModel = createViewModel()

        assertEquals(
            SplashContract.State.Ready(isOttSelectCompleted = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `서버 health가 비정상이면 Failed가 된다`() {
        systemRepository.health = systemRepository.health.copy(ok = false)

        val viewModel = createViewModel()

        assertEquals(SplashContract.State.Failed, viewModel.uiState.value)
    }

    @Test
    fun `수집된 영화가 없으면 Failed가 된다`() {
        systemRepository.database = systemRepository.database.copy(movies = 0)

        val viewModel = createViewModel()

        assertEquals(SplashContract.State.Failed, viewModel.uiState.value)
    }

    @Test
    fun `서버 호출이 실패하면 Failed가 된다`() {
        systemRepository.error = AppException(AppError.Network)

        val viewModel = createViewModel()

        assertEquals(SplashContract.State.Failed, viewModel.uiState.value)
    }

    @Test
    fun `OTT 선택 여부 조회가 실패하면 Failed가 된다`() {
        providerRepository.ottSelectCompletedError = AppException(AppError.Unknown)

        val viewModel = createViewModel()

        assertEquals(SplashContract.State.Failed, viewModel.uiState.value)
    }

    @Test
    fun `실패 후 Retry하면 다시 체크해서 Ready가 된다`() {
        systemRepository.error = AppException(AppError.Network)
        val viewModel = createViewModel()
        assertEquals(SplashContract.State.Failed, viewModel.uiState.value)

        systemRepository.error = null
        viewModel.onAction(SplashContract.Action.Retry)

        assertEquals(
            SplashContract.State.Ready(isOttSelectCompleted = false),
            viewModel.uiState.value,
        )
    }
}
