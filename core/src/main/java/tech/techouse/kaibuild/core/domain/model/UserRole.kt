package tech.techouse.kaibuild.core.domain.model


enum class UserRole(val apiValue: String) {
    PROJECT_ADMIN("Project_Admin"),
    EXECUTIVE("Executive"); // confirm the exact string with your backend

    companion object {
        fun from(value: String): UserRole? =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
    }
}

fun List<String>.toUserRoles(): Set<UserRole> =
    mapNotNull(UserRole::from).toSet()