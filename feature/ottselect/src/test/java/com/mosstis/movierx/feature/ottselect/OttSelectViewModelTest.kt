package com.mosstis.movierx.feature.ottselect

import com.mosstis.movierx.core.common.error.AppError
import com.mosstis.movierx.core.common.error.AppException
import com.mosstis.movierx.domain.provider.model.Provider
import com.mosstis.movierx.domain.provider.model.ProviderData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OttSelectViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProviderRepository()

    private fun createViewModel() = OttSelectViewModel(repository)

    @Test
    fun `초기화하면 OTT 목록을 불러온다`() {
        repository.providerData = ProviderData(providers = listOf(netflix, tving))

        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertEquals(listOf(netflix, tving), state.providers)
        assertFalse(state.isLoading)
    }

    @Test
    fun `목록 조회가 실패하면 빈 목록으로 로딩을 끝낸다`() {
        repository.getProvidersError = AppException(AppError.Network)

        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertTrue(state.providers.isEmpty())
        assertFalse(state.isLoading)
    }

    @Test
    fun `OTT를 선택하면 선택 목록과 개수에 반영된다`() {
        val viewModel = createViewModel()

        viewModel.onAction(OttSelectContract.Action.SelectOtt("8"))
        viewModel.onAction(OttSelectContract.Action.SelectOtt("1883"))

        val state = viewModel.uiState.value
        assertEquals(setOf("8", "1883"), state.selectedIds)
        assertEquals(2, state.selectProviderCount)
    }

    @Test
    fun `선택한 OTT를 다시 누르면 선택이 해제된다`() {
        val viewModel = createViewModel()

        viewModel.onAction(OttSelectContract.Action.SelectOtt("8"))
        viewModel.onAction(OttSelectContract.Action.SelectOtt("8"))

        val state = viewModel.uiState.value
        assertTrue(state.selectedIds.isEmpty())
        assertEquals(0, state.selectProviderCount)
    }

    @Test
    fun `저장하면 선택 목록을 저장하고 다음 화면 이동 Effect를 보낸다`() = runTest {
        val viewModel = createViewModel()
        viewModel.onAction(OttSelectContract.Action.SelectOtt("8"))
        viewModel.onAction(OttSelectContract.Action.SelectOtt("1883"))

        viewModel.onAction(OttSelectContract.Action.SaveOtt)

        assertEquals(listOf(setOf("8", "1883")), repository.savedIds)
        assertEquals(OttSelectContract.Effect.NavigateToReceipt, viewModel.uiEffect.first())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `아무것도 선택하지 않고 저장하면 빈 목록을 저장한다`() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(OttSelectContract.Action.SaveOtt)

        assertEquals(listOf(emptySet<String>()), repository.savedIds)
        assertEquals(OttSelectContract.Effect.NavigateToReceipt, viewModel.uiEffect.first())
    }

    @Test
    fun `저장이 실패하면 로딩을 끝내고 다음 화면으로 이동하지 않는다`() = runTest {
        repository.saveError = AppException(AppError.Unknown)
        val viewModel = createViewModel()
        viewModel.onAction(OttSelectContract.Action.SelectOtt("8"))

        viewModel.onAction(OttSelectContract.Action.SaveOtt)

        assertTrue(repository.savedIds.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(withTimeoutOrNull(1_000) { viewModel.uiEffect.first() })
    }

    private companion object {
        val netflix = Provider(
            id = "8",
            ottNameKo = "넷플릭스",
            ottNameEn = "Netflix",
            logoImg ="https://image.tmdb.org/netflix.png",
            totalCount = 5284,
        )
        val tving = Provider(
            id = "1883",
            ottNameKo = "티빙",
            ottNameEn = "TVING",
            logoImg ="https://image.tmdb.org/tving.png",
            totalCount = 6500,
        )
    }
}
