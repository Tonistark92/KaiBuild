package tech.techouse.kaibuild.core.presentation.base

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

sealed class UIMessage {

    data class Text(
        val message: String,
        val type: UIMessageType = UIMessageType.NORMAL,
        val duration: UIMessageDuration = UIMessageDuration.SHORT,
    ) : UIMessage()

    data class Resource(
        val messageResId: Int,
        val type: UIMessageType = UIMessageType.NORMAL,
        val duration: UIMessageDuration = UIMessageDuration.SHORT,
    ) : UIMessage()

    data class Dialog(
        val title: String? = null,
        val titleResId: Int? = null,
        val message: String? = null,
        val messageResId: Int? = null,
        val positiveButtonText: String? = null,
        val positiveButtonResId: Int? = null,
        val onPositiveAction: (() -> Unit)? = null
    ) : UIMessage()
}

enum class UIMessageType {
    SUCCESS,
    ERROR,
    WARNING,
    NORMAL
}

enum class UIMessageDuration {
    SHORT,
    LONG,
    STICKY
}