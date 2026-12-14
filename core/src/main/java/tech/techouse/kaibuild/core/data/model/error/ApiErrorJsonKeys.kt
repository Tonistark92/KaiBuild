package tech.techouse.kaibuild.core.data.model.error



internal object ApiErrorJsonKeys {

    const val TITLE = "title"
    const val ERRORS = "errors"
    const val FIELD_ERRORS = "fieldErrors"

    val MESSAGE_KEYS = listOf(
        "message",
        "detail",
        "description",
        "error_description",
        "error",
    )

    val OBJECT_MESSAGE_KEYS = listOf(
        "message",
        "description",
        "error",
        "detail",
    )

    val ERROR_CONTAINER_KEYS = listOf(
        ERRORS,
        FIELD_ERRORS,
    )
}