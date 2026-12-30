
package tech.techouse.kaibuild.auth.domain.validation

import tech.techouse.kaibuild.core.domain.model.error.FieldError
import tech.techouse.kaibuild.core.domain.model.error.FieldIssue

object AuthRules {

    const val MIN_PASSWORD_LENGTH = 8

    private const val MIN_USERNAME_LENGTH = 3
    private const val MAX_USERNAME_LENGTH = 25

    private val EMAIL =
        Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    private val USERNAME =
        Regex("""^[A-Za-z0-9._]+$""")

    private val PHONE =
        Regex("""^\+?[0-9]{8,15}$""")

    private val PHONE_SEPARATORS =
        Regex("""[\s().-]""")

    private val NAME_PART =
        Regex("""^[\p{L}]+(?:[ '\-][\p{L}]+)*$""")

    // --------------------------------------------------
    // Email
    // --------------------------------------------------

    fun validateEmail(value: String): List<FieldIssue> = buildList {
        val email = value.trim()

        if (email.isBlank()) {
            add(FieldIssue(FieldError.Required))
            return@buildList
        }

        if (!EMAIL.matches(email)) {
            add(FieldIssue(FieldError.Invalid))
        }
    }

    fun isValidEmail(value: String): Boolean =
        validateEmail(value).isEmpty()

    // --------------------------------------------------
    // Password - Login
    // --------------------------------------------------

    fun validateLoginPassword(value: String): List<FieldIssue> =
        buildList {
            if (value.isBlank()) {
                add(FieldIssue(FieldError.Required))
            }
        }

    // --------------------------------------------------
    // Password - Creation / Registration
    // --------------------------------------------------

    fun validateNewPassword(value: String): List<FieldIssue> =
        buildList {
            if (value.isBlank()) {
                add(FieldIssue(FieldError.Required))
                return@buildList
            }

            if (value.length < MIN_PASSWORD_LENGTH) {
                add(
                    FieldIssue(
                        code = FieldError.TooShort,
                        arguments = listOf(MIN_PASSWORD_LENGTH),
                    ),
                )
            }

            if (value.none(Char::isLetter)) {
                add(FieldIssue(FieldError.MissingLetter))
            }

            if (value.none(Char::isDigit)) {
                add(FieldIssue(FieldError.MissingNumber))
            }

            if (value.none {
                    !it.isLetterOrDigit() && !it.isWhitespace()
                }
            ) {
                add(FieldIssue(FieldError.MissingSpecialCharacter))
            }
        }

    fun isValidNewPassword(value: String): Boolean =
        validateNewPassword(value).isEmpty()

    // --------------------------------------------------
    // Names
    // --------------------------------------------------

    fun validateNamePart(value: String): List<FieldIssue> =
        buildList {
            val name = value.trim()

            if (name.isBlank()) {
                add(FieldIssue(FieldError.Required))
                return@buildList
            }

            if (!NAME_PART.matches(name)) {
                add(FieldIssue(FieldError.Invalid))
            }
        }

    fun isValidNamePart(value: String): Boolean =
        validateNamePart(value).isEmpty()

    // --------------------------------------------------
    // Username
    // --------------------------------------------------

    fun validateUsername(value: String): List<FieldIssue> =
        buildList {
            val username = value.trim()

            if (username.isBlank()) {
                add(FieldIssue(FieldError.Required))
                return@buildList
            }

            if (username.length < MIN_USERNAME_LENGTH) {
                add(
                    FieldIssue(
                        code = FieldError.TooShort,
                        arguments = listOf(MIN_USERNAME_LENGTH),
                    ),
                )
            }

            if (username.length > MAX_USERNAME_LENGTH) {
                add(
                    FieldIssue(
                        code = FieldError.TooLong,
                        arguments = listOf(MAX_USERNAME_LENGTH),
                    ),
                )
            }

            if (!USERNAME.matches(username)) {
                add(FieldIssue(FieldError.Invalid))
            }
        }

    fun isValidUsername(value: String): Boolean =
        validateUsername(value).isEmpty()

    // --------------------------------------------------
    // Phone
    // --------------------------------------------------

    fun validatePhone(value: String): List<FieldIssue> =
        buildList {
            val phone = value.trim().replace(PHONE_SEPARATORS, "")

            if (phone.isBlank()) {
                add(FieldIssue(FieldError.Required))
                return@buildList
            }

            if (!PHONE.matches(phone)) {
                add(FieldIssue(FieldError.Invalid))
            }
        }

    fun isValidPhone(value: String): Boolean =
        validatePhone(value).isEmpty()

    // --------------------------------------------------
    // WhatsApp
    // --------------------------------------------------

    fun validateWhatsappNumber(value: String): List<FieldIssue> =
        validatePhone(value)

    fun isValidWhatsappNumber(value: String): Boolean =
        validateWhatsappNumber(value).isEmpty()

    // --------------------------------------------------
    // User ID
    // --------------------------------------------------

    fun validateUserId(value: String): List<FieldIssue> =
        buildList {
            if (value.isBlank()) {
                add(FieldIssue(FieldError.Required))
            }
        }

    // --------------------------------------------------
    // OTP
    // --------------------------------------------------

    fun validateOtpCode(value: String): List<FieldIssue> =
        buildList {
            val code = value.trim()

            if (code.isEmpty()) {
                add(FieldIssue(FieldError.Required))
            } else if (code.length != 6 || code.any { !it.isDigit() }) {
                add(FieldIssue(FieldError.Invalid))
            }
        }
}
