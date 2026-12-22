package tech.techouse.kaibuild.designsystem.components.statusurface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.color.StatusColors
import tech.techouse.kaibuild.designsystem.foundations.color.StatusRole
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun StatusSurface(
    type: StatusType,
    modifier: Modifier = Modifier,
    emphasis: StatusEmphasis = StatusEmphasis.Soft,
    shape: Shape = RoundedCornerShape(KaiBuildTheme.radius.large),
    content: @Composable ColumnScope.() -> Unit,
) {
    val role = KaiBuildTheme.colors.status.of(type)

    Surface(
        modifier = modifier,
        shape = shape,
        color = when (emphasis) {
            StatusEmphasis.Soft -> role.container
            StatusEmphasis.Strong -> role.containerStrong
        },
        contentColor = role.onContainer, // Text inside picks this up automatically
    ) {
        Column(
            modifier = Modifier.padding(KaiBuildTheme.spacing.medium),
            content = content,
        )
    }
}

@Composable
fun StatusDot(
    type: StatusType,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier
            .size(size)
            .background(KaiBuildTheme.colors.status.of(type).main, CircleShape),
    )
}



enum class StatusType { Success, Warning, Info, Error, Loading, Neutral }

@Stable
fun StatusColors.of(type: StatusType): StatusRole = when (type) {
    StatusType.Success -> success
    StatusType.Warning -> warning
    StatusType.Info -> info
    StatusType.Error -> error
    StatusType.Loading -> loading
    StatusType.Neutral -> neutral
}

enum class StatusEmphasis { Soft, Strong }

enum class ProjectHealth { Healthy, AtRisk, Critical, Unknown }

fun ProjectHealth.toStatusType() = when (this) {
    ProjectHealth.Healthy -> StatusType.Success
    ProjectHealth.AtRisk -> StatusType.Warning
    ProjectHealth.Critical -> StatusType.Error
    ProjectHealth.Unknown -> StatusType.Neutral
}


@Composable
private fun StatusSurfacePreviewContent() {
    KaiBuildTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            StatusType.entries.forEach { type ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = type.name,
                        style = KaiBuildTheme.typography.titleMedium,
                    )

                    StatusEmphasis.entries.forEach { emphasis ->
                        StatusSurface(
                            type = type,
                            emphasis = emphasis,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StatusDot(type = type)

                                Column {
                                    Text(
                                        text = "${type.name} status",
                                        style = KaiBuildTheme.typography.titleSmall,
                                    )

                                    Text(
                                        text = "${emphasis.name} emphasis",
                                        style = KaiBuildTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    name = "Status Surfaces - Light",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
private fun StatusSurfaceLightPreview() {
    StatusSurfacePreviewContent()
}

@Preview(
    name = "Status Surfaces - Dark",
    showBackground = true,
    backgroundColor = 0xFF101010,
)
@Composable
private fun StatusSurfaceDarkPreview() {
    KaiBuildTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StatusType.entries.forEach { type ->
                StatusEmphasis.entries.forEach { emphasis ->
                    StatusSurface(
                        type = type,
                        emphasis = emphasis,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatusDot(type = type)

                            Text(
                                text = "${type.name} · ${emphasis.name}",
                                style = KaiBuildTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}