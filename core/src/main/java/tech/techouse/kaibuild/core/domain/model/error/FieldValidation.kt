package tech.techouse.kaibuild.core.domain.model.error

data class FieldValidation(
    val isValid: Boolean,
    val issues: List<String> = emptyList(),
) {
    companion object {
        fun valid() = FieldValidation(isValid = true)

        fun invalid(vararg issues: String) = FieldValidation(
            isValid = false,
            issues = issues.toList(),
        )

        fun fromIssues(issues: List<String>) = FieldValidation(
            isValid = issues.isEmpty(),
            issues = issues,
        )
    }
}