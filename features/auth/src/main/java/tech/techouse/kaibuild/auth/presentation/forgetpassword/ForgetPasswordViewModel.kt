package tech.techouse.kaibuild.auth.presentation.forgetpassword


import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordEffect
import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordIntent
import tech.techouse.kaibuild.auth.presentation.forgetpassword.contracts.ForgetPasswordState
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel

class ForgetPasswordViewModel :
    MVIViewModel<ForgetPasswordState, ForgetPasswordIntent, ForgetPasswordEffect>(
        initialState = ForgetPasswordState(),
    ) {

    override suspend fun handleIntent(intent: ForgetPasswordIntent) {
        when (intent) {
            is ForgetPasswordIntent.EmailChanged ->
                updateState { copy(email = intent.value) }

            ForgetPasswordIntent.Submit -> submit()
        }
    }

    private fun submit() {
        if (!currentState.canSubmit) return
        // TODO: call your forgot password use case with email.trim(). Set isLoading
        // while it runs, then sendEffect(ForgetPasswordEffect.TemporaryPasswordSent).
    }
}