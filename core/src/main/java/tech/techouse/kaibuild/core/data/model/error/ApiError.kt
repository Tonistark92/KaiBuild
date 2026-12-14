package tech.techouse.kaibuild.core.data.model.error


/**
 * Everything useful the server said about a failure, whatever the field names were.
 *  - message       : the top-level text ("Invalid email or password")
 *  - fieldErrors   : field name (normalized, see [normalize]) -> messages, for ANY field the server names
 *  - generalErrors : messages that belong to no field ("errors" sent as a plain list, or under "general")
 *
 * Adding a new field on the backend needs no change here: the UI just asks for it by name.
 */
data class ApiError(
    val message: String? = null,
    val title: String? = null,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    val generalErrors: List<String> = emptyList(),
) {

    val isEmpty: Boolean
        get() = message.isNullOrBlank() &&
                title.isNullOrBlank() &&
                fieldErrors.isEmpty()

    /**
     * Best message for a general error banner.
     */
    fun firstMessage(): String? =
        message?.takeIf { it.isNotBlank() }
            ?: title?.takeIf { it.isNotBlank() }
            ?: generalErrors.firstOrNull { it.isNotBlank() }
            ?: fieldErrors.values.firstNotNullOfOrNull { errors ->
                errors.firstOrNull { it.isNotBlank() }
            }

    /**
     * All messages belonging to a field.
     */
    fun fieldMessages(name: String): List<String> =
        fieldErrors[normalize(name)].orEmpty()

    /**
     * First message belonging to a field.
     */
    fun field(name: String): String? =
        fieldMessages(name).firstOrNull { it.isNotBlank() }

    /**
     * First message for each field.
     */
    fun firstPerField(): Map<String, String> =
        fieldErrors.mapNotNull { (field, errors) ->
            errors.firstOrNull { it.isNotBlank() }
                ?.let { field to it }
        }.toMap()

    companion object {

        val EMPTY = ApiError()

        private val GENERAL_KEYS = setOf(
            "",
            "$",
            "general",
            "non_field_errors",
            "nonfielderrors"
        )

        fun normalize(key: String): String =
            key.trim()
                .removePrefix("$.")
                .lowercase()

        fun isGeneralKey(key: String): Boolean =
            normalize(key) in GENERAL_KEYS
    }
}