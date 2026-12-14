package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.SmsIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

private val CategoryIconContainerSize = 40.dp
private val CategoryIconSize = 24.dp

@Composable
internal fun CategoryIcon(
    icon: ImageVector,
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val containerColor = when {
        checked -> colors.primaryContainer
        else -> colors.surfaceContainerHighest
    }
    val contentColor = when {
        checked -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .size(CategoryIconContainerSize)
            .background(
                color = containerColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .size(CategoryIconSize),
            tint = contentColor,
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryIconPreview() {
    BackupPreviewTheme {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CategoryIcon(
                icon = SmsIcon,
                checked = true,
            )
            CategoryIcon(
                icon = SmsIcon,
                checked = false,
            )
        }
    }
}
