package tech.techouse.kaibuild.core.data.datasource.remote.util



import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.Type

fun <M> M.toJson(): String = Gson().toJson(this)

inline fun <reified T> gsonType(): Type = object : TypeToken<T>() {}.type

inline fun <reified T> getType(): Type = object : TypeToken<T>() {}.type

fun <M> String.getModelFromJSON(tokenType: Type): M = Gson().fromJson(this, tokenType)

fun <M> JSONObject.getModelFromJSON(tokenType: Type): M = this.toString().getModelFromJSON(tokenType)

fun <M> String.getListOfModelFromJSON(tokenType: Type): ArrayList<M> = Gson().fromJson(this, tokenType)

fun <M> JSONArray.getListOfModelFromJSON(tokenType: Type): ArrayList<M> = this.toString().getListOfModelFromJSON(tokenType)

fun JSONArray.jsonArrayToHashMap(): HashMap<String, String> {
    val hashMap = HashMap<String, String>()
    for (i in 0 until length()) {
        val jsonObject = getJSONObject(i)
        val keys = jsonObject.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = jsonObject.optString(key, "")
            hashMap[key] = value
        }
    }
    return hashMap
}

val json = Json {
    encodeDefaults = true
    explicitNulls = false
}

inline fun <reified T : Any> String.fromJson(): T =
    json.decodeFromString(this)

inline fun <reified T : Any> String.fromJsonArray(): List<T> =
    json.decodeFromString(serializer<List<T>>(), this)