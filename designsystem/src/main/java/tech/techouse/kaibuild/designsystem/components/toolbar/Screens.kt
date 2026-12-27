package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import tech.techouse.kaibuild.designsystem.components.toolbar.model.BottomAppBarModel

@Serializable
sealed class NavScreen(
    @Transient open val toolBarState: ToolBarState = ToolBarState.Hidden,
    @Transient open val hasTopPadding: Boolean = true,
    @Transient open val hasBottomPadding: Boolean = true,
) : NavKey

//val bottomBarItems = listOf(
//    BottomAppBarModel.Home(),
//    BottomAppBarModel.MyDiplomas(),
//    BottomAppBarModel.Schedule(),
//    BottomAppBarModel.Profile()
//)

val bottomBarItems = emptyList<BottomAppBarModel>()
@Serializable
object SplashNavKey : NavScreen(
    hasTopPadding = false,
    hasBottomPadding = false
)

@Serializable
object OnBoardingNavKey : NavScreen()

@Serializable
object LoginNavKey : NavScreen()

@Serializable
data class OTPNavKey(
    val userId: String,
    val email: String,
) : NavScreen()

@Serializable
object SignUpNavKey : NavScreen()

@Serializable
object ForceForgetPasswordNavKey : NavScreen()

@Serializable
object ForgetPasswordNavKey : NavScreen()


//@Serializable
//object EditProfileNavKey : NavScreen(
//    toolBarState = ToolBarState.TitleWithBack(titleResId = R.string.edit_profile)
//)
//
//@Serializable
//object ForgetPasswordNavKey : NavScreen(
//    toolBarState = ToolBarState.AuthTitleWithBack(titleResId = R.string.forget_password_title)
//)

@Serializable
object PulseNavKey : NavScreen()


//@Serializable
//object PaymentHistoryNavKey : NavScreen(
//    toolBarState = ToolBarState.TitleWithBack(titleResId = R.string.payment_history)
//)


//@Serializable
//object NotificationsNavKey : NavScreen(
//    toolBarState = ToolBarState.TitleWithBackAndActions(
//        titleResId = R.string.notifications,
//        actions = listOf {
//            ToolbarIconAction(
//                iconResId = com.kaitech.core.R.drawable.ic_mark_all_read,
//                contentDescriptionResId = R.string.mark_all_as_read,
//                action = ToolbarAction.MarkAllNotificationsAsRead,
//            )
//        },
//    )
//)

//@Serializable
//object SettingsNavKey : NavScreen(
//    toolBarState = ToolBarState.TitleWithBack(titleResId = R.string.settings)
//)


@Serializable
object MyDiplomasNavKey : NavScreen()

@Serializable
object ScheduleNavKey : NavScreen()

@Serializable
data class DiplomaDetailsNavKey(
    val diplomaId: Int,
    val isEnrolled: Boolean,
) : NavScreen()


@Serializable
data object LessonsNavKey : NavKey


@Serializable
data class PlayNavKey(
    val lessonId: String,
) : NavScreen(
    hasTopPadding = false,
    hasBottomPadding = false
)