package tech.techouse.kaibuild.core.data.datasource.remote.headers


import android.util.Log
import com.google.gson.GsonBuilder
import okhttp3.logging.HttpLoggingInterceptor

internal class PrettyHttpLogger : HttpLoggingInterceptor.Logger {

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    override fun log(message: String) {
        val output = try {
            val trimmed = message.trim()

            if (
                (trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                (trimmed.startsWith("[") && trimmed.endsWith("]"))
            ) {
                gson.toJson(
                    com.google.gson.JsonParser.parseString(trimmed)
                )
            } else {
                message
            }
        } catch (_: Exception) {
            message
        }

        Log.d(TAG, output)
    }

    private companion object {
        const val TAG = "KaiBuild-HTTP"
    }
}