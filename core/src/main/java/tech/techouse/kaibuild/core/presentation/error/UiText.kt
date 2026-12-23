package tech.techouse.kaibuild.core.presentation.error


import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** Text that is either already a string (server messages) or a resource (localized app messages). */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText
    data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Res -> context.getString(id, *args.toTypedArray())
}

@Composable
fun UiText.asString(): String = asString(LocalContext.current)