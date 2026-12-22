package tech.techouse.kaibuild.auth.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

data class PasswordRequirement(
    val label: String,
    val met: Boolean,
)

@Composable
fun PasswordRequirementsChecklist(
    requirements: List<PasswordRequirement>,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.password_requirements_title),
            style = KaiBuildTheme.typography.titleSmall,
            color = KaiBuildTheme.colors.text.body,
        )
        Spacer(Modifier.height(KaiBuildTheme.spacing.small))

        FlowRow(
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.small),
            modifier = Modifier.fillMaxWidth(),
        ) {
            requirements.forEach { item ->
                RequirementRow(
                    item = item,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RequirementRow(
    item: PasswordRequirement,
    modifier: Modifier = Modifier,
) {
    val colors = KaiBuildTheme.colors
    val textColor by animateColorAsState(
        targetValue = if (item.met) colors.status.success.main else colors.text.disabled,
        animationSpec = tween(KaiBuildMotion.Short),
        label = "requirementText",
    )

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            stateDescription = if (item.met) "Met" else "Not met"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KaiBuildTheme.spacing.extraSmall),
    ) {
        CheckCircle(checked = item.met)
        Text(
            text = item.label,
            style = KaiBuildTheme.typography.bodyMedium,
            color = textColor,
        )
    }
}

@Composable
private fun CheckCircle(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = KaiBuildTheme.colors
    val fill by animateColorAsState(
        targetValue = if (checked) colors.icon.success else Color.Transparent,
        animationSpec = tween(KaiBuildMotion.Short),
        label = "checkFill",
    )

    Box(
        modifier = modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(fill)
            .border(
                width = 1.5.dp,
                color = if (checked) colors.icon.success else colors.text.disabled,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(tween(KaiBuildMotion.Short)) + scaleIn(tween(KaiBuildMotion.Short)),
            exit = fadeOut(tween(KaiBuildMotion.Quick)),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = colors.static.white,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}


@Preview(
    name = "Password Requirements",
    showBackground = true,
    heightDp = 600
)
@Composable
private fun PasswordRequirementsChecklistPreview() {
    KaiBuildTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaiBuildTheme.colors.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Empty password",
                    style = KaiBuildTheme.typography.titleMedium,
                )

                PasswordRequirementsChecklist(
                    requirements = listOf(
                        PasswordRequirement("At least 8 characters", false),
                        PasswordRequirement("One number", false),
                        PasswordRequirement("One uppercase letter", false),
                        PasswordRequirement("One special character", false),
                        PasswordRequirement("One lowercase letter", false),
                        PasswordRequirement("Passwords match", false),
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Partially valid password",
                    style = KaiBuildTheme.typography.titleMedium,
                )

                PasswordRequirementsChecklist(
                    requirements = listOf(
                        PasswordRequirement("At least 8 characters", true),
                        PasswordRequirement("One number", true),
                        PasswordRequirement("One uppercase letter", true),
                        PasswordRequirement("One special character", false),
                        PasswordRequirement("One lowercase letter", true),
                        PasswordRequirement("Passwords match", false),
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "All requirements met",
                    style = KaiBuildTheme.typography.titleMedium,
                )

                PasswordRequirementsChecklist(
                    requirements = listOf(
                        PasswordRequirement("At least 8 characters", true),
                        PasswordRequirement("One number", true),
                        PasswordRequirement("One uppercase letter", true),
                        PasswordRequirement("One special character", true),
                        PasswordRequirement("One lowercase letter", true),
                        PasswordRequirement("Passwords match", true),
                    ),
                )
            }
        }
    }
}

@Preview(
    name = "Password Requirements - Dark",
    showBackground = true, heightDp = 600
)
@Composable
private fun PasswordRequirementsChecklistDarkPreview() {
    KaiBuildTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaiBuildTheme.colors.background.card)
                .padding(16.dp),
        ) {
            PasswordRequirementsChecklist(
                requirements = listOf(
                    PasswordRequirement("At least 8 characters", true),
                    PasswordRequirement("One number", true),
                    PasswordRequirement("One uppercase letter", false),
                    PasswordRequirement("One special character", false),
                    PasswordRequirement("One lowercase letter", true),
                    PasswordRequirement("Passwords match", false),
                ),
            )
        }
    }
}
//PasswordRequirementsChecklist(
//requirements = listOf(
//PasswordRequirement(stringResource(R.string.req_length), state.hasMinLength),
//PasswordRequirement(stringResource(R.string.req_number), state.hasNumber),
//PasswordRequirement(stringResource(R.string.req_upper), state.hasUppercase),
//PasswordRequirement(stringResource(R.string.req_symbol), state.hasSymbol),
//PasswordRequirement(stringResource(R.string.req_lower), state.hasLowercase),
//PasswordRequirement(stringResource(R.string.req_match), state.passwordsMatch),
//),
//)