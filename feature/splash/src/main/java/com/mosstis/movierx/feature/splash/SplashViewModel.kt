package com.mosstis.movierx.feature.splash

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import com.mosstis.movierx.domain.system.usecase.CheckAppReadinessUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val checkAppReadiness: CheckAppReadinessUseCase,
    private val providerRepository: ProviderRepository
) :
    BaseViewModel<
        SplashContract.State,
        SplashContract.Action,
        SplashContract.Effect,
    >(
        initialState = SplashContract.State.Start,
    ) {

    init {
        checkReadiness()
    }

    override fun handleAction(action: SplashContract.Action) {
        when (action) {
            SplashContract.Action.Retry -> checkReadiness()
        }
    }

    private fun checkReadiness() {
        if (currentState is SplashContract.State.Checking) return
        setState(SplashContract.State.Checking)

        launchCatching(
            onError = {
                setState(SplashContract.State.Failed)
            }
        ) {
            if (checkAppReadiness()) {
                val isOttSelectComplete = providerRepository.isOttSelectCompleted()
                setState(SplashContract.State.Ready(isOttSelectCompleted = isOttSelectComplete))
            } else {
                setState(SplashContract.State.Failed)
            }
        }
    }
}
