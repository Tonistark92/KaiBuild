package tech.techouse.kaibuild.core.data.model.base

import kotlinx.serialization.Serializable

/**
 * Result of calls that return no data (forgot password, complete profile).
 * The server message arrives through the inherited BaseDomain fields.
 */
@Serializable
data class OperationResult(
    val success: Boolean,
    val message: String,
    val statusCode: Int,
)


typealias OperationResponseDto = BaseResponse<Unit>