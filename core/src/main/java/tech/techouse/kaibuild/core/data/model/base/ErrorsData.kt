package tech.techouse.kaibuild.core.data.model.base


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Errors(
    @SerialName("email")
    val email: List<String?>? = null,
    @SerialName("general")
    val general: List<String?>? = null,
    @SerialName("Password")
    val password: List<String?>? = null,
    @SerialName("FirstName")
    val firstName: List<String?>? = null,
    @SerialName("MiddleName")
    val middleName: List<String?>? = null,
    @SerialName("fullName")
    val fullName: List<String?>? = null,
    @SerialName("LastName")
    val lastName: List<String?>? = null,
    @SerialName("username")
    val userName: List<String?>? = null,
    @SerialName("NewPassword")
    val NewPassword: List<String?>? = null,
    @SerialName("phoneNumber")
    val phoneNumber: List<String?>? = null,
    @SerialName("whatsappNumber")
    val whatsappNumber: List<String?>? = null,
    @SerialName("cityId")
    val cityId: List<String?>? = null,
    @SerialName("linkedInProfile")
    val linkedInProfile: List<String?>? = null,
    @SerialName("graduationYear")
    val graduationYear: List<String?>? = null,
    @SerialName("PageNumber")
    val pageNumber: List<String?>? = null,
    @SerialName("PageSize")
    val pageSize: List<String?>? = null,
    @SerialName("id")
    val id: List<String?>? = null,
)

@Serializable
data class ErrorMessages(
    val general: String? = null,
    val email: String? = null,
    val password: String? = null,
    val fullname: String? = null,
    val firstName: String? = null,
    val middleName: String? = null,
    val lastName: String? = null,
    val userName: String? = null,
    val phoneNumber: String? = null,
    val whatsappNumber: String? = null,
    val newPassword: String? = null,
    val cityId: String? = null,
    val linkedInProfile: String? = null,
    val graduationYear: String? = null,
    val pageNumber: String? = null,
    val pageSize: String? = null,
    val id: String? = null
)

fun Errors.getErrorMessages(): ErrorMessages {
    return ErrorMessages(
        general = general?.firstOrNull(),
        pageNumber = pageNumber?.firstOrNull(),
        pageSize = pageSize?.firstOrNull(),
        password = password?.firstOrNull(),
        newPassword = NewPassword?.firstOrNull(),
        email = email?.firstOrNull(),
        fullname = fullName?.firstOrNull(),
        firstName = firstName?.firstOrNull(),
        middleName = middleName?.firstOrNull(),
        lastName = lastName?.firstOrNull(),
        userName = userName?.firstOrNull(),
        phoneNumber = phoneNumber?.firstOrNull(),
        whatsappNumber = whatsappNumber?.firstOrNull(),
        cityId = cityId?.firstOrNull(),
        linkedInProfile = linkedInProfile?.firstOrNull(),
        graduationYear = graduationYear?.firstOrNull(),
        id = id?.firstOrNull(),
    )
}