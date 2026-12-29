package tech.techouse.kaibuild.designsystem.components.adaptive

import androidx.navigation3.runtime.NavKey
import tech.techouse.kaibuild.core.domain.model.UserRole
import tech.techouse.kaibuild.designsystem.R
import tech.techouse.kaibuild.designsystem.components.toolbar.DocumentsNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.MyTasksNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.NavScreen
import tech.techouse.kaibuild.designsystem.components.toolbar.PulseNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.ReportsNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.TeamTasksNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.model.BottomAppBarModel

// app module. Keep your project imports; R.drawable / R.string names are placeholders.

/** One shell per role. The first tab is the home screen. */
// app module. Keep your project imports; R.drawable / R.string names are placeholders.

/** One shell per role. The first tab is the home screen. */
enum class AppShell(val tabs: List<BottomAppBarModel>) {
    ADMIN(
        listOf(
            BottomAppBarModel(R.string.my_tasks, R.drawable.ic_navbar_mytasks, MyTasksNavKey),
            BottomAppBarModel(R.string.team_tasks, R.drawable.ic_navbar_teamtasks, TeamTasksNavKey),
            BottomAppBarModel(R.string.documents, R.drawable.ic_navbar_documents, DocumentsNavKey),
        )
    ),
    EXECUTIVE(
        listOf(
            BottomAppBarModel(R.string.pulse, R.drawable.ic_navbar_pulse, PulseNavKey),
            BottomAppBarModel(R.string.reports, R.drawable.ic_navbar_reports, ReportsNavKey),
        )
    );

    val home: NavScreen get() = tabs.first().navScreen

    operator fun contains(key: NavKey): Boolean =
        tabs.any { it.navScreen::class == key::class }
}

/** Admin wins if a user has both roles. Null means no supported role. */
fun Set<UserRole>.toShell(): AppShell? = when {
    UserRole.PROJECT_ADMIN in this -> AppShell.ADMIN
    UserRole.EXECUTIVE in this -> AppShell.EXECUTIVE
    else -> null
}