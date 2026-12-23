package tech.techouse.kaibuild.auth.data.model.request


import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import tech.techouse.kaibuild.auth.domain.validation.AuthRules
import tech.techouse.kaibuild.core.data.datasource.remote.request.IRequestValidation
import tech.techouse.kaibuild.core.data.datasource.remote.request.NetworkHeaders
import tech.techouse.kaibuild.core.data.datasource.remote.request.RemoteRequest
import tech.techouse.kaibuild.core.data.datasource.remote.request.RequestContractType
import tech.techouse.kaibuild.core.data.datasource.remote.request.noAuthHeaders
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.FieldValidation

@Serializable
class LoginRequest(
    val email: String,
    private val password: String,
) : IRequestValidation {

    override fun isInitialState() = false

    @Transient
    override val remoteMap = RemoteRequest(
        requestHeaders = noAuthHeaders(),
        requestBody = hashMapOf(
            EMAIL to email.trim(),
            PASSWORD to password,
        ),
    )

    override fun getRequestContracts() = hashMapOf(
        RequestContractType.HEADERS to hashMapOf(
            NetworkHeaders.NO_AUTH to true,
        ),
        RequestContractType.BODY to hashMapOf(
            EMAIL to true,
            PASSWORD to true,
        ),
    )

    override fun validateValues() {
        val fields = mapOf(
            EMAIL to FieldValidation.fromIssues(
                AuthRules.validateEmail(email),
            ),
            PASSWORD to FieldValidation.fromIssues(
                AuthRules.validateLoginPassword(password),
            ),
        )

        if (fields.values.any { !it.isValid }) {
            throw AppException.Business.InputValidation(
                requestClass = this::class,
                reason = "LoginRequest values failed validation.",
                fields = fields,
            )
        }
        Log.d("ISLAM", fields.toString())

    }

    override fun toString() =
        "LoginRequest(email=$email, password=***)"

    private companion object {
        const val EMAIL = "email"
        const val PASSWORD = "password"
    }
}