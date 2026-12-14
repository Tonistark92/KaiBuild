package tech.techouse.kaibuild.core.presentation.base

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals

class AppSnackBarVisuals(
    override val message: String,
    val type: UIMessageType,
    uiDuration: UIMessageDuration,
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction = uiDuration == UIMessageDuration.STICKY
    override val duration = when (uiDuration) {
        UIMessageDuration.SHORT -> SnackbarDuration.Short
        UIMessageDuration.LONG -> SnackbarDuration.Long
        UIMessageDuration.STICKY -> SnackbarDuration.Indefinite
    }
}