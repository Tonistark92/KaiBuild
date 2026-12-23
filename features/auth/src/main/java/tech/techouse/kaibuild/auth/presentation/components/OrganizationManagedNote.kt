package tech.techouse.kaibuild.auth.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.auth.R
import tech.techouse.kaibuild.designsystem.components.text.BodyText
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun OrganizationManagedNote(
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(
            painter = painterResource(R.drawable.lock_ic),
            contentDescription = null,
            tint = KaiBuildTheme.colors.text.body
        )

        Spacer(
            modifier = Modifier.width(KaiBuildTheme.spacing.extraSmall),
        )

        BodyText(
            text = stringResource(R.string.organization_managed_access),
        )
    }
}

@Preview(
    name = "Organization Managed Note",
    showBackground = true,
)
@Composable
private fun OrganizationManagedNotePreview() {
    KaiBuildTheme {
        OrganizationManagedNote(
            modifier = Modifier.padding(16.dp),
        )
    }
}