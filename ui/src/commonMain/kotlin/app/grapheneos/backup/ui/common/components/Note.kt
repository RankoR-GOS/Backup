package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.common.icons.TouchAppIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_confirm_note
import app.grapheneos.backup.ui.resources.msgs_whole_note
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// Points to an action the user takes elsewhere, such as on the other phone.
@Composable
internal fun ActionNote(
    icon: ImageVector,
    title: StringResource,
    modifier: Modifier = Modifier,
) {
    NoteSurface(
        icon = icon,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
internal fun PlainNote(
    icon: ImageVector,
    text: StringResource,
    modifier: Modifier = Modifier,
) {
    NoteSurface(
        icon = icon,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun NoteSurface(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.largeIncreased,
        color = color,
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun NotePreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ActionNote(
                icon = TouchAppIcon,
                title = Res.string.connect_confirm_note,
            )
            PlainNote(
                icon = InfoIcon,
                text = Res.string.msgs_whole_note,
            )
        }
    }
}
