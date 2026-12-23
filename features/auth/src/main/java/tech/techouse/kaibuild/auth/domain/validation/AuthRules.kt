package tech.techouse.kaibuild.auth.domain.validation

object AuthRules {

    const val MIN_PASSWORD_LENGTH = 8

    private const val MIN_USERNAME_LENGTH = 3
    private const val MAX_USERNAME_LENGTH = 25

    private val EMAIL =
        Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    private val USERNAME =
        Regex("""^[A-Za-z0-9._]+$""")

    /*
     * Supports:
     * +201012345678
     * +966501234567
     * +971501234567
     * 01012345678
     *
     * Maximum 15 digits, optional leading +.
     */
    private val PHONE =
        Regex("""^\+?[0-9]{8,15}$""")

    private val PHONE_SEPARATORS =
        Regex("""[\s().-]""")

    private val NAME_PART =
        Regex("""^[\p{L}]+(?:[ '\-][\p{L}]+)*$""")

    // --------------------------------------------------
    // Email
    // --------------------------------------------------

    fun validateEmail(value: String): List<String> = buildList {
        val email = value.trim()

        if (email.isBlank()) {
            add("Email is required.")
            return@buildList
        }

        if (!EMAIL.matches(email)) {
            add("Please enter a valid email address.")
        }
    }

    fun isValidEmail(value: String): Boolean =
        validateEmail(value).isEmpty()

    // --------------------------------------------------
    // Password - Login
    // --------------------------------------------------

    /**
     * Login must not enforce new-password strength rules.
     * Existing accounts may have passwords that don't
     * satisfy the current password creation policy.
     */
    fun validateLoginPassword(value: String): List<String> = buildList {
        if (value.isBlank()) {
            add("Password is required.")
        }
    }

    // --------------------------------------------------
    // Password - Creation / Registration
    // --------------------------------------------------

    fun validateNewPassword(value: String): List<String> = buildList {
        if (value.isBlank()) {
            add("Password is required.")
            return@buildList
        }

        if (value.length < MIN_PASSWORD_LENGTH) {
            add("Password must contain at least $MIN_PASSWORD_LENGTH characters.")
        }

        if (value.none(Char::isLetter)) {
            add("Password must contain at least one letter.")
        }

        if (value.none(Char::isDigit)) {
            add("Password must contain at least one number.")
        }
//        if (value.none { !it.isLetterOrDigit() }) {
//            add("Password must contain at least one special character.")
//        }
        if (value.none { !it.isLetterOrDigit() && !it.isWhitespace() }) {
            add("Password must contain at least one special character.")
        }
    }

    fun isValidNewPassword(value: String): Boolean =
        validateNewPassword(value).isEmpty()

    // --------------------------------------------------
    // Names
    // --------------------------------------------------

    fun validateNamePart(value: String): List<String> = buildList {
        val name = value.trim()

        if (name.isBlank()) {
            add("Name is required.")
            return@buildList
        }

        if (!NAME_PART.matches(name)) {
            add("Please enter a valid name.")
        }
    }

    fun isValidNamePart(value: String): Boolean =
        validateNamePart(value).isEmpty()

    // --------------------------------------------------
    // Username
    // --------------------------------------------------

    fun validateUsername(value: String): List<String> = buildList {
        val username = value.trim()

        if (username.isBlank()) {
            add("Username is required.")
            return@buildList
        }

        if (username.length < MIN_USERNAME_LENGTH) {
            add("Username must contain at least $MIN_USERNAME_LENGTH characters.")
        }

        if (username.length > MAX_USERNAME_LENGTH) {
            add("Username cannot exceed $MAX_USERNAME_LENGTH characters.")
        }

        if (!USERNAME.matches(username)) {
            add("Username can only contain letters, numbers, dots, and underscores.")
        }
    }

    fun isValidUsername(value: String): Boolean =
        validateUsername(value).isEmpty()

    // --------------------------------------------------
    // Phone
    // --------------------------------------------------

    fun validatePhone(value: String): List<String> = buildList {
        val phone = value.trim().replace(PHONE_SEPARATORS, "")

        if (phone.isBlank()) {
            add("Phone number is required.")
            return@buildList
        }

        if (!PHONE.matches(phone)) {
            add("Please enter a valid phone number containing 8 to 15 digits.")
        }
    }

    fun isValidPhone(value: String): Boolean =
        validatePhone(value).isEmpty()

    // --------------------------------------------------
    // WhatsApp
    // --------------------------------------------------

    fun validateWhatsappNumber(value: String): List<String> =
        validatePhone(value)

    fun isValidWhatsappNumber(value: String): Boolean =
        validateWhatsappNumber(value).isEmpty()


    fun validateUserId(value: String): List<String> {
        return buildList {
            if (value.isBlank()) {
                add("User ID is required.")
            }
        }
    }

    fun validateOtpCode(value: String): List<String> {
        val code = value.trim()

        return buildList {
            if (code.isEmpty()) {
                add("Verification code is required.")
            } else if (!code.all(Char::isDigit)) {
                add("Verification code must contain only digits.")
            }
            else if (code.length == 6) {
                add("Verification code must contain only digits.")
            }
        }
    }
}