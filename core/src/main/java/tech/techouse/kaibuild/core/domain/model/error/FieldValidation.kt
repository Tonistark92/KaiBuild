package tech.techouse.kaibuild.core.domain.model.error

data class FieldValidation(
    val isValid: Boolean,
    val issues: List<FieldIssue> = emptyList(),
) {
    companion object {

        fun valid() = FieldValidation(
            isValid = true,
        )

        fun invalid(vararg issues: FieldIssue) = FieldValidation(
            isValid = false,
            issues = issues.toList(),
        )

        fun fromIssues(issues: List<FieldIssue>) = FieldValidation(
            isValid = issues.isEmpty(),
            issues = issues,
        )
    }
}