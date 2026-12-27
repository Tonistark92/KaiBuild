package tech.techouse.kaibuild.auth.data.model.response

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
class ResendOtpDto(
    val userId: String,
) : IRequestValidation {

    override fun isInitialState() = false

    @Transient
    override val remoteMap = RemoteRequest(
        requestHeaders = noAuthHeaders(),
        requestBody = hashMapOf(
            USER_ID to userId.trim(),
        ),
    )

    override fun getRequestContracts() = hashMapOf(
        RequestContractType.HEADERS to hashMapOf(
            NetworkHeaders.NO_AUTH to true,
        ),
        RequestContractType.BODY to hashMapOf(
            USER_ID to true,
        ),
    )

    override fun validateValues() {
        val fields = mapOf(
            USER_ID to FieldValidation.fromIssues(
                AuthRules.validateUserId(userId),
            ),
        )

        if (fields.values.any { !it.isValid }) {
            throw AppException.Business.InputValidation(
                requestClass = this::class,
                reason = "ResendOtpDto values failed validation.",
                fields = fields,
            )
        }
    }

    override fun toString() =
        "ResendOtpDto(userId=$userId)"

    private companion object {
        const val USER_ID = "userId"
    }
}