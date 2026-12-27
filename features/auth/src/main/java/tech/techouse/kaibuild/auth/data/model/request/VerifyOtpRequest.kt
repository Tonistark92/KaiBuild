package tech.techouse.kaibuild.auth.data.model.request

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
class VerifyOtpRequest(
    val userId: String,
    private val otpCode: String,
) : IRequestValidation {

    override fun isInitialState() = false

    @Transient
    override val remoteMap = RemoteRequest(
        requestHeaders = noAuthHeaders().apply {
            put(CAPTURE_REFRESH_COOKIE, "true")
        },
        requestBody = hashMapOf(
            USER_ID to userId.trim(),
            OTP_CODE to otpCode.trim(),
        ),
    )

    override fun getRequestContracts() = hashMapOf(
        RequestContractType.HEADERS to hashMapOf(
            NetworkHeaders.NO_AUTH to true,
            CAPTURE_REFRESH_COOKIE to true,
        ),
        RequestContractType.BODY to hashMapOf(
            USER_ID to true,
            OTP_CODE to true,
        ),
    )

    override fun validateValues() {
        val fields = mapOf(
            USER_ID to FieldValidation.fromIssues(
                AuthRules.validateUserId(userId),
            ),
//            OTP_CODE to FieldValidation.fromIssues(
//                AuthRules.validateOtpCode(otpCode),
//            ),
        )

        if (fields.values.any { !it.isValid }) {
            throw AppException.Business.InputValidation(
                requestClass = this::class,
                reason = "VerifyOtpRequest values failed validation.",
                fields = fields,
            )
        }
    }

    override fun toString() =
        "VerifyOtpRequest(userId=$userId, otpCode=***)"

    private companion object {
        const val USER_ID = "userId"
        const val OTP_CODE = "otpCode"

        const val CAPTURE_REFRESH_COOKIE =
            "X-Capture-Refresh-Cookie"
    }
}