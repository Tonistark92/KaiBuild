package tech.techouse.kaibuild.core.data.datasource.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import tech.techouse.kaibuild.core.data.datasource.remote.util.getModelFromJSON
import tech.techouse.kaibuild.core.data.datasource.remote.util.json
import tech.techouse.kaibuild.core.data.datasource.remote.util.parseJson
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.guard
import java.io.File
import java.io.IOException
import java.lang.reflect.Type

class RetrofitNetworkProvider(private val apiService: ApiService) :
    INetworkProvider {
    private companion object {
        val JSON_MEDIA_TYPE = "application/json".toMediaTypeOrNull()
    }

//    override suspend fun <ResponseBody, RequestBody> delete(
//        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
//        queryParams: Map<String, Any>?, requestBody: RequestBody?
//    ): ResponseBody {
//        val response = apiService.delete(
//            pathUrl = pathUrl,
//            headerMap = headers ?: hashMapOf(),
//            queryParams = queryParams ?: hashMapOf(),
//            body = (requestBody ?: Unit) as okhttp3.RequestBody
//        )
//        return response.string().getModelFromJSON(responseWrappedModel)
//    }

    override suspend fun <ResponseBody, RequestBody> delete(
        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
        queryParams: Map<String, Any>?, requestBody: RequestBody?
    ): ResponseBody {
        val jsonBody = requestBody?.let { body ->
            guard({ AppException.Programming.InvalidRequestContract((body as Any)::class, "Request body could not be serialized.") }) {
                body.toJson().toRequestBody(JSON_MEDIA_TYPE)
            }
        } ?: ByteArray(0).toRequestBody(null)

        return apiService.delete(
            pathUrl = pathUrl,
            body = jsonBody,
            headerMap = headers.orEmpty(),
            queryParams = queryParams.orEmpty(),
        ).parseJson(responseWrappedModel, pathUrl)
    }

    override suspend fun <ResponseBody, RequestBody> post(
        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
        queryParams: Map<String, Any>?, requestBody: RequestBody?,
    ): ResponseBody {
        val jsonBody = requestBody?.let { body ->
            guard({ AppException.Programming.InvalidRequestContract((body as Any)::class, "Request body could not be serialized.") }) {
                body.toJson().toRequestBody(JSON_MEDIA_TYPE)
            }
        } ?: ByteArray(0).toRequestBody(null)

        return apiService.post(
            pathUrl = pathUrl,
            headerMap = headers.orEmpty().mapValues { it.value.toString() },
            queryParams = queryParams.orEmpty().mapValues { it.value.toString() },
            body = jsonBody,
        ).parseJson(responseWrappedModel, pathUrl)
    }

    override suspend fun <ResponseBody> postFormData(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        requestBody: Map<String, Any>?
    ): ResponseBody {
        val response = apiService.postFormData(
            pathUrl = pathUrl, headerMap = headers ?: hashMapOf(),
            queryParams = queryParams ?: hashMapOf(), fields = requestBody ?: emptyMap()
        )

        return response.string().getModelFromJSON(responseWrappedModel)
    }

    override suspend fun <ResponseBody, Request> put(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        requestBody: Request?
    ): ResponseBody {

        val body = requestBody
            ?.toJson()
            ?.toRequestBody("application/json".toMediaTypeOrNull())

        val response = apiService.put(
            pathUrl = pathUrl,
            headerMap = headers.orEmpty().mapValues { it.value.toString() },
            queryParams = queryParams.orEmpty().mapValues { it.value.toString() },
            body = body
        )

        return response.string().getModelFromJSON(responseWrappedModel)
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun <ResponseBody, RequestBody> putWithImagesFile(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        requestBody: RequestBody?,
        files: HashMap<String, File>,
    ): ResponseBody {
        // Convert HashMap to MultipartBody.Part list
        val multipartFiles = files.map { (attributeName, file) ->
            file.asMultipart(attributeName)
        }

        // Convert request body to JSON
        val jsonRequestBody = requestBody?.toJson()
            ?.toRequestBody("application/json".toMediaTypeOrNull())

        // Convert headers & query params to Map<String, String>
        val headersString = headers?.mapValues { it.value.toString() } ?: emptyMap()
        val queryParamsString = queryParams?.mapValues { it.value.toString() } ?: emptyMap()

        // Make API call with multipart
        val response = apiService.putMultipart(
            pathUrl = pathUrl,
            headerMap = headersString,
            queryParams = queryParamsString,
            body = jsonRequestBody,
            files = multipartFiles
        )

        // Read the raw response once
        val raw = response.body()?.string()

        return when {
            // 204 or explicit “no content” – return Unit
            responseWrappedModel == Nothing::class.java
                    || response.code() == 204
                    || raw.isNullOrBlank() -> Unit as ResponseBody

            response.isSuccessful -> {
                // Now parse `raw` exactly once
                raw.getModelFromJSON(responseWrappedModel)
                    ?: throw IOException("Empty response body after parsing -> $raw")
            }

            else -> throw HttpException(response)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun <ResponseBody> postMultipartForm(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        fields: Map<String, String>,
        files: Map<String, File>,
    ): ResponseBody {

        // Convert text fields and files into multipart parts.
        val multipartParts = buildList {
            fields.forEach { (key, value) ->
                add(
                    MultipartBody.Part.createFormData(
                        name = key,
                        value = value
                    )
                )
            }

            files.forEach { (key, file) ->
                require(file.exists() && file.isFile) {
                    "Invalid multipart file: ${file.absolutePath}"
                }

                add(file.asMultipart(key))
            }
        }

        // Convert headers and query parameters.
        // Content-Type must be generated by OkHttp, including its boundary.
        val headersString = headers.orEmpty()
            .filterKeys { !it.equals("Content-Type", ignoreCase = true) }
            .mapValues { it.value.toString() }

        val queryParamsString = queryParams.orEmpty()
            .mapValues { it.value.toString() }

        val response = apiService.postMultipartForm(
            pathUrl = pathUrl,
            headerMap = headersString,
            queryParams = queryParamsString,
            parts = multipartParts
        )

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        if (
            responseWrappedModel == Nothing::class.java ||
            response.code() == 204
        ) {
            response.body()?.close()
            return Unit as ResponseBody
        }

        // Consume the response body exactly once.
        val rawResponse = response.body()?.string()

        if (rawResponse.isNullOrBlank()) {
            throw IOException("Empty response body from $pathUrl")
        }

        return rawResponse.getModelFromJSON(responseWrappedModel)
            ?: throw IOException("Failed to parse response from $pathUrl")
    }

    override suspend fun <ResponseBody, Request> patch(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        requestBody: Request?
    ): ResponseBody {

        val body = requestBody
            ?.toJson()
            ?.toRequestBody("application/json".toMediaTypeOrNull())

        val response = apiService.patch(
            pathUrl = pathUrl,
            headerMap = headers.orEmpty().mapValues { it.value.toString() },
            queryParams = queryParams.orEmpty().mapValues { it.value.toString() },
            body = body
        )

        return response.string().getModelFromJSON(responseWrappedModel)
    }

    override suspend fun <ResponseBody, RequestBody> postWithHeaderResponse(
        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
        queryParams: Map<String, Any>?, requestBody: RequestBody?
    ): Pair<ResponseBody, Map<String, String>> {
        val response = apiService.postWithHeaderResponse(
            pathUrl = pathUrl, headerMap = headers ?: hashMapOf(),
            queryParams = queryParams ?: hashMapOf(), body = requestBody ?: Unit
        )
        return when {
            response.isSuccessful -> Pair(
                (response.body() ?: "".toResponseBody()).string()
                    .getModelFromJSON(responseWrappedModel), response.headers().toMap()
            )

            else -> throw HttpException(response)
        }
    }

    override suspend fun <ResponseBody> get(
        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
        queryParams: Map<String, Any>?
    ): ResponseBody {
        val response = apiService.get(
            pathUrl = pathUrl, headerMap = headers ?: hashMapOf(),
            queryParams = queryParams ?: hashMapOf()
        )
        return response.string().getModelFromJSON(responseWrappedModel)
    }

    override suspend fun <ResponseBody> getWithHeaderResponse(
        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
        queryParams: Map<String, Any>?
    ): Pair<ResponseBody, Map<String, String>> {
        val response = apiService.getWithHeaderResponse(
            pathUrl = pathUrl, headerMap = headers ?: hashMapOf(),
            queryParams = queryParams ?: hashMapOf()
        )
        return when {
            response.isSuccessful -> Pair(
                (response.body() ?: "".toResponseBody()).string()
                    .getModelFromJSON(responseWrappedModel), response.headers().toMap()
            )

            else -> throw HttpException(response)
        }
    }

//    override suspend fun <ResponseBody, RequestBody> postWithImagesFile(
//        responseWrappedModel: Type, pathUrl: String, headers: Map<String, Any>?,
//        queryParams: Map<String, Any>?, requestBody: RequestBody?, files: HashMap<String, File>,
//    ): ResponseBody {
//        val response = apiService.postMultipart(
//            pathUrl = pathUrl,
//            headerMap = headers.orEmpty().mapValues { it.value.toString() },
//            queryParams = queryParams.orEmpty().mapValues { it.value.toString() },
//            body = requestBody?.toJson()?.toRequestBody(JSON_MEDIA_TYPE),
//            files = files.map { (name, file) -> file.asMultipartChecked(name) },
//        )
//        return response.parseOrUnit(responseWrappedModel, pathUrl)
//    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun <ResponseBody, RequestBody> postWithImagesFile(
        responseWrappedModel: Type,
        pathUrl: String,
        headers: Map<String, Any>?,
        queryParams: Map<String, Any>?,
        requestBody: RequestBody?,
        files: HashMap<String, File>
    ): ResponseBody {
        // Convert HashMap to MultipartBody.Part list
        val multipartFiles = files.map { (attributeName, file) ->
            file.asMultipart(attributeName)
        }

        // Convert request body to JSON
        val jsonRequestBody = requestBody?.toJson()
            ?.toRequestBody("application/json".toMediaTypeOrNull())

        // Convert headers & query params to Map<String, String>
        val headersString = headers?.mapValues { it.value.toString() } ?: emptyMap()
        val queryParamsString = queryParams?.mapValues { it.value.toString() } ?: emptyMap()

        // Make API call with multipart
        val response = apiService.postMultipart(
            pathUrl = pathUrl,
            headerMap = headersString,
            queryParams = queryParamsString,
            body = jsonRequestBody,
            files = multipartFiles
        )

        return when {
            responseWrappedModel == Nothing::class.java || response.code() == 204 || response.body()
                ?.string().isNullOrBlank() -> Unit as ResponseBody

            response.isSuccessful -> response.body()?.string()
                ?.getModelFromJSON(responseWrappedModel)
                ?: throw IOException("Empty response body")

            else -> throw HttpException(response)
        }
    }

    private fun File.asMultipart(partName: String): MultipartBody.Part {
        val mimeType = java.net.URLConnection.guessContentTypeFromName(name)
            ?: "application/octet-stream"

        val requestBody = asRequestBody(
            mimeType.toMediaTypeOrNull()
        )

        return MultipartBody.Part.createFormData(
            name = partName,
            filename = name,
            body = requestBody
        )
    }


}

private inline fun <reified T> T.toJson(): String =
    json.encodeToString(JsonElement.serializer(), toJsonElement())

private fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is String -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is Char -> JsonPrimitive(toString())
    is Enum<*> -> JsonPrimitive(name)
    is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.toJsonElement() })
    is Iterable<*> -> JsonArray(map { it.toJsonElement() })
    is Array<*> -> JsonArray(map { it.toJsonElement() })
    else -> json.encodeToJsonElement(serializer(javaClass), this) // @Serializable class
}