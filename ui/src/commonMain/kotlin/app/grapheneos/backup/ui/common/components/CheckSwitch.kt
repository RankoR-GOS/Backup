package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.CheckIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

// A null onCheckedChange leaves the clicks to the row around the switch.
@Composable
internal fun CheckSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val checkThumb = @Composable {
        Icon(
            imageVector = CheckIcon,
            contentDescription = null,
            modifier = Modifier
                .size(SwitchDefaults.IconSize),
        )
    }

    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        thumbContent = checkThumb.takeIf { checked },
    )
}

@PreviewLightDark
@Composable
private fun CheckSwitchPreview() {
    BackupPreviewTheme {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CheckSwitch(
                checked = true,
                onCheckedChange = {},
            )
            CheckSwitch(
                checked = false,
                onCheckedChange = {},
            )
        }
    }
}
