package tech.techouse.kaibuild.core.domain.util.validation

import java.net.URI

object CommonValidation {

    private val NAME_PART_REGEX = "^(?=.{2,20}$)[A-Za-z]+(?:['-][A-Za-z]+)*$".toRegex()
    private val USERNAME_REGEX = "^[A-Za-z0-9._-]{1,30}$".toRegex()
    private const val LINKEDIN_HOST_FRAGMENT = "linkedin.com"
    private const val MIN_GRADUATION_YEAR = 1950
    private const val MAX_GRADUATION_YEAR_OFFSET = 7

    fun String?.isValidName(): Boolean {
        return this?.isNotEmpty() == true && this.length >= 2
    }

    /**
     * English name-part rule shared across register, Google complete-profile,
     * profile PUT (when the part is present), and the confirm prompt.
     */
    fun String?.isValidNamePart(): Boolean {
        return this != null && NAME_PART_REGEX.matches(this)
    }

    fun String?.isValidPhone(): Boolean {
        return this?.isNotEmpty() == true && this.length > 9
    }

    /**
     * Settings-form username rule (max 30, [A-Za-z0-9._-]) — distinct from the looser
     * [isValidName] used by register/complete-profile so those flows stay unaffected.
     */
    fun String?.isValidUsername(): Boolean {
        return this != null && USERNAME_REGEX.matches(this)
    }

    /** Optional field: blank/null passes. When present, must be an http(s) linkedin.com URL. */
    fun String?.isValidLinkedInUrl(): Boolean {
        if (this.isNullOrBlank()) return true
        val uri = runCatching { URI(this) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        return host.contains(LINKEDIN_HOST_FRAGMENT)
    }

    /** Optional field: null passes. When present, must be between 1950 and currentYear + 7. */
    fun Int?.isValidGraduationYear(currentYear: Int): Boolean {
        if (this == null) return true
        return this in MIN_GRADUATION_YEAR..(currentYear + MAX_GRADUATION_YEAR_OFFSET)
    }

    fun String?.isValidPassword(): Boolean {
        if (this.isNullOrEmpty()) return false
        val password = this
        if (password.length < 8) return false
        if (!password.contains(Regex("[A-Z]"))) return false
        if (!password.contains(Regex("[a-z]"))) return false
        if (!password.contains(Regex("\\d"))) return false

        return true
    }

    fun String.isValidEmail(): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()
        return this.matches(emailRegex)
    }

    fun String?.isValidCountryCode(): Boolean =
        !this.isNullOrEmpty() && this.all { it.isDigit() } && this.length in 1..3

    fun String?.isValidIso(): Boolean =
        !this.isNullOrEmpty() && this.length == 2 && this.all { it.isLetter() }

    fun String?.isValidCode(): Boolean =
        !this.isNullOrEmpty() && this.length == 4 && this.all { it.isDigit() }

    fun String?.isValidNationalId(): Boolean =
        !this.isNullOrEmpty() && this.length <= 10 && this.all { it.isDigit() }

    fun String?.isValidBankAccountNumber(): Boolean {
        val value = this?.trim().orEmpty()
        return value.isNotEmpty() && value.length >= BANK_ACCOUNT_NUMBER_MIN_LENGTH &&
                value.all { it.isDigit() }
    }

    fun String?.isValidBankIban(): Boolean {
        val value = this?.trim().orEmpty()
        return value.isNotEmpty() && value.length >= BANK_IBAN_MIN_LENGTH &&
                value.startsWith(BANK_IBAN_COUNTRY_PREFIX, ignoreCase = true)
    }

    private const val BANK_ACCOUNT_NUMBER_MIN_LENGTH = 10
    private const val BANK_IBAN_MIN_LENGTH = 24
    private const val BANK_IBAN_COUNTRY_PREFIX = "SA"
}