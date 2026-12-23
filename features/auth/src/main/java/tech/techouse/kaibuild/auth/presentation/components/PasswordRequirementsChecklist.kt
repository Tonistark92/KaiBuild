package tech.techouse.kaibuild.auth.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.foundations.motion.verticalSlideFadeSpec
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

data class PasswordRequirement(
    val label: String,
    val met: Boolean,
)

@Composable
fun PasswordRequirementsChecklist(
    requirements: List<PasswordRequirement>,
    modifier: Modifier = Modifier,
    minItemWidth: Dp = 150.dp,
    maxColumns: Int = 2,
) {
    val spacing = KaiBuildTheme.spacing

    Column(modifier) {
        Text(
            text = stringResource(R.string.password_requirements_title),
            style = KaiBuildTheme.typography.titleSmall,
            color = KaiBuildTheme.colors.text.body,
        )
        Spacer(Modifier.height(spacing.small))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // As many columns as fit, between 1 and maxColumns
            val columns = ((maxWidth + spacing.medium) / (minItemWidth + spacing.medium))
                .toInt()
                .coerceIn(1, maxColumns)

            FlowRow(
                maxItemsInEachRow = columns,
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                modifier = Modifier.fillMaxWidth(),
            ) {
                requirements.forEach { item ->
                    RequirementRow(item = item, modifier = Modifier.weight(1f))
                }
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
        targetValue = if (item.met) {
            colors.status.success.main
        } else {
            colors.text.disabled
        },
        animationSpec = tween(KaiBuildMotion.Short),
        label = "requirementText",
    )

    val stateText = stringResource(
        if (item.met) R.string.requirement_met
        else R.string.requirement_not_met
    )

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            stateDescription = stateText
        },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(
            KaiBuildTheme.spacing.extraSmall
        ),
    ) {
        CheckCircle(
            checked = item.met,
            modifier = Modifier.padding(top = 1.dp),
        )

        Text(
            text = item.label,
            style = KaiBuildTheme.typography.bodyMedium,
            color = textColor,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}




@Composable
private fun CheckCircle(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KaiBuildTheme.colors
    val density = LocalDensity.current

    // Circle fill
    val fill by animateColorAsState(
        targetValue = if (checked) {
            colors.icon.success
        } else {
            Color.Transparent
        },
        animationSpec = tween(KaiBuildMotion.Short),
        label = "checkFill",
    )

    // Circle border
    val borderColor by animateColorAsState(
        targetValue = if (checked) {
            colors.icon.success
        } else {
            colors.text.disabled
        },
        animationSpec = tween(KaiBuildMotion.Short),
        label = "checkBorder",
    )

    // Small horizontal shake
    val shakeOffset = remember {
        Animatable(0f)
    }

    val shakeDistance = with(density) { 2.dp.toPx() }

    var hasObservedInitialState by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(checked) {
        if (checked && hasObservedInitialState) {
            shakeOffset.snapTo(0f)

            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 260

                    shakeDistance at 50
                    shakeDistance at 110
                    shakeDistance * 0.5f at 170
                    0f at 230
                },
            )
        } else {
            shakeOffset.snapTo(0f)
        }

        hasObservedInitialState = true
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = shakeOffset.value
            }
            .size(18.dp)
            .clip(CircleShape)
            .background(fill)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = checked,
            transitionSpec = {
                verticalSlideFadeSpec<Boolean>(
                    reverse = targetState < initialState,
                ).invoke(this)
            },
            label = "checkIcon",
        ) { isChecked ->
            if (isChecked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.static.white,
                    modifier = Modifier.size(12.dp),
                )
            } else {
                Spacer(Modifier.size(12.dp))
            }
        }
    }
}


@Preview(name = "Small phone", widthDp = 320, heightDp = 800, showBackground = true)
@Preview(name = "Tablet card", widthDp = 520, showBackground = true)
@Preview(name = "Font 2x", widthDp = 360, fontScale = 1f, showBackground = true)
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