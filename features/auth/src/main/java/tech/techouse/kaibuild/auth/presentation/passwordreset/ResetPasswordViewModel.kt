package tech.techouse.kaibuild.auth.presentation.passwordreset


import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordEffect
import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordIntent
import tech.techouse.kaibuild.auth.presentation.passwordreset.contracts.ResetPasswordState
import tech.techouse.kaibuild.core.presentation.base.mvi.MVIViewModel

class ResetPasswordViewModel :
    MVIViewModel<ResetPasswordState, ResetPasswordIntent, ResetPasswordEffect>(
        initialState = ResetPasswordState(),
    ) {

    override suspend fun handleIntent(intent: ResetPasswordIntent) {
        when (intent) {
            is ResetPasswordIntent.PasswordChanged ->
                updateState { copy(password = intent.value) }

            is ResetPasswordIntent.ConfirmPasswordChanged ->
                updateState { copy(confirmPassword = intent.value) }

            ResetPasswordIntent.Submit -> submit()
        }
    }

    private fun submit() {
        if (!currentState.canSubmit) return
        // TODO: call your reset password use case. Set isLoading while it runs,
        // then sendEffect(ResetPasswordEffect.PasswordUpdated) on success.
    }
}