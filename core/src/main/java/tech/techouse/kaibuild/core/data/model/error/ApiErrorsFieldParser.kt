package tech.techouse.kaibuild.core.data.model.error

import android.util.Log
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlin.coroutines.cancellation.CancellationException

internal object ApiErrorsFieldParser {

    fun parse(body: String?): ApiError {
        Log.e("API_PARSER", "RAW BODY: $body")

        if (body.isNullOrBlank()) return ApiError.EMPTY

        return try {
            val json = JsonParser.parseString(body)

            Log.e("API_PARSER", "JSON: $json")
            Log.e("API_PARSER", "IS OBJECT: ${json.isJsonObject}")

            if (json.isJsonObject) {
                parse(json.asJsonObject)
            } else {
                ApiError(generalErrors = extractMessages(json))
            }
        } catch (e: Exception) {
            Log.e("API_PARSER", "PARSING FAILED", e)
            ApiError.EMPTY
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("API_PARSER", "Parsing failed", e)
            ApiError.EMPTY
        }
    }

    fun parse(
        message: String?,
        title: String?,
        errors: JsonElement?,
    ): ApiError {
        val fields = linkedMapOf<String, MutableList<String>>()
        val general = mutableListOf<String>()

        when {
            errors == null || errors.isJsonNull -> Unit

            errors.isJsonObject -> {
                errors.asJsonObject.entrySet().forEach { (key, value) ->
                    val messages = extractMessages(value)
                    Log.e("API_PARSER", "KEY: $key")
                    Log.e("API_PARSER", "VALUE: $value")
                    Log.e("API_PARSER", "EXTRACTED: $messages")
                    Log.e("API_PARSER", "IS GENERAL: ${ApiError.isGeneralKey(key)}")
                    if (messages.isEmpty()) return@forEach

                    if (ApiError.isGeneralKey(key)) {
                        general.addAll(messages)
                    } else {
                        val normalized = ApiError.normalize(key)

                        if (normalized.isNotBlank()) {
                            fields.getOrPut(normalized) {
                                mutableListOf()
                            }.addAll(messages)
                        } else {
                            general.addAll(messages)
                        }
                    }
                }
            }

            else -> {
                general.addAll(extractMessages(errors))
            }
        }

        return ApiError(
            message = message?.takeIf { it.isNotBlank() },
            title = title?.takeIf { it.isNotBlank() },
            fieldErrors = fields.mapValues { (_, values) ->
                values.toList()
            },
            generalErrors = general,
        )
    }

    private fun parse(json: JsonObject): ApiError {
        val message = ApiErrorJsonKeys.MESSAGE_KEYS
            .firstNotNullOfOrNull { key ->
                json.get(key)
                    ?.takeUnless { it.isJsonNull }
                    ?.let(::extractMessages)
                    ?.firstOrNull()
                    ?.takeIf { it.isNotBlank() }
            }

        val title = json.get(ApiErrorJsonKeys.TITLE)
            ?.takeUnless { it.isJsonNull }
            ?.let(::extractMessages)
            ?.firstOrNull()
            ?.takeIf { it.isNotBlank() }

        val errors = ApiErrorJsonKeys.ERROR_CONTAINER_KEYS
            .firstNotNullOfOrNull { key ->
                json.get(key)?.takeUnless { it.isJsonNull }
            }

        return parse(
            message = message,
            title = title,
            errors = errors,
        )
    }

    private fun extractMessages(
        element: JsonElement?,
        depth: Int = 0,
    ): List<String> {
        if (element == null || element.isJsonNull || depth > 10) {
            return emptyList()
        }

        return when {
            element.isJsonPrimitive -> {
                val primitive = element.asJsonPrimitive

                if (primitive.isString || primitive.isNumber) {
                    listOf(primitive.asString)
                        .filter { it.isNotBlank() }
                } else {
                    emptyList()
                }
            }

            element.isJsonArray -> {
                element.asJsonArray.flatMap {
                    extractMessages(it, depth + 1)
                }
            }

            element.isJsonObject -> {
                val obj = element.asJsonObject

                val message = ApiErrorJsonKeys.OBJECT_MESSAGE_KEYS
                    .firstNotNullOfOrNull { key ->
                        obj.get(key)
                            ?.takeIf {
                                it.isJsonPrimitive &&
                                        it.asJsonPrimitive.isString
                            }
                            ?.asString
                            ?.takeIf { it.isNotBlank() }
                    }

                if (message != null) {
                    listOf(message)
                } else {
                    obj.entrySet().flatMap { (_, value) ->
                        extractMessages(value, depth + 1)
                    }
                }
            }

            else -> emptyList()
        }
    }
}