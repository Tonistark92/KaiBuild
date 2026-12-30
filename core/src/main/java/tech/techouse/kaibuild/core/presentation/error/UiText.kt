package tech.techouse.kaibuild.core.presentation.error


import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.annotation.PluralsRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

sealed interface UiText {

    data class Dynamic(
        val value: String,
    ) : UiText

    data class Res(
        @StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    data class Plural(
        @PluralsRes val id: Int,
        val quantity: Int,
        val args: List<Any> = listOf(quantity),
    ) : UiText
}


@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value

    is UiText.Res -> stringResource(
        id,
        *args.toTypedArray(),
    )

    is UiText.Plural -> pluralStringResource(
        id,
        quantity,
        *args.toTypedArray(),
    )
}