package app.grapheneos.backup.ui.choose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.components.format.englishPluralOf
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.common.components.segmentedListItemColors
import app.grapheneos.backup.ui.common.components.segmentedListItemShapes
import app.grapheneos.backup.ui.common.icons.AppsIcon
import app.grapheneos.backup.ui.common.icons.CheckIcon
import app.grapheneos.backup.ui.common.icons.ContactsIcon
import app.grapheneos.backup.ui.common.icons.FolderIcon
import app.grapheneos.backup.ui.common.icons.PhotoLibraryIcon
import app.grapheneos.backup.ui.common.icons.SmsIcon
import app.grapheneos.backup.ui.common.icons.TuneIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_turn_off
import app.grapheneos.backup.ui.resources.action_turn_on
import app.grapheneos.backup.ui.resources.cat_apps
import app.grapheneos.backup.ui.resources.cat_contacts
import app.grapheneos.backup.ui.resources.cat_files
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.cat_settings
import app.grapheneos.backup.ui.resources.cd_state_off
import app.grapheneos.backup.ui.resources.cd_state_on
import app.grapheneos.backup.ui.resources.choose_account_separator
import app.grapheneos.backup.ui.resources.choose_count_apps
import app.grapheneos.backup.ui.resources.choose_count_calls_one
import app.grapheneos.backup.ui.resources.choose_count_calls_other
import app.grapheneos.backup.ui.resources.choose_count_contacts
import app.grapheneos.backup.ui.resources.choose_count_messages_one
import app.grapheneos.backup.ui.resources.choose_count_messages_other
import app.grapheneos.backup.ui.resources.choose_count_photos
import app.grapheneos.backup.ui.resources.choose_count_settings_one
import app.grapheneos.backup.ui.resources.choose_count_settings_other
import app.grapheneos.backup.ui.resources.choose_count_sms
import app.grapheneos.backup.ui.resources.choose_counting
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val CategoryIconContainerSize = 40.dp
private val CategoryIconSize = 24.dp

private val SwitchDividerHeight = 32.dp

private const val LARGE_FONT_SCALE = 1.5f

@Composable
internal fun CategoryRow(
    row: CategoryUiModel,
    shapes: ListItemShapes,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stateResource = when {
        row.checked -> Res.string.cd_state_on
        else -> Res.string.cd_state_off
    }
    val toggleResource = when {
        row.checked -> Res.string.action_turn_off
        else -> Res.string.action_turn_on
    }
    val state = stringResource(stateResource)
    val toggleLabel = stringResource(toggleResource)

    // The keyboard focus ring of the design comes with the category screens and their tab order.
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier
            .semantics {
                stateDescription = state
                customActions = listOf(
                    CustomAccessibilityAction(
                        label = toggleLabel,
                        action = {
                            onCheckedChange(!row.checked)
                            true
                        },
                    ),
                )
            },
        leadingContent = {
            CategoryIcon(
                icon = row.category.icon(),
                checked = row.checked,
            )
        },
        trailingContent = {
            CategorySwitch(
                checked = row.checked,
                onCheckedChange = onCheckedChange,
            )
        },
        supportingContent = {
            Text(
                text = countLine(
                    summary = row.summary,
                ),
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = stringResource(row.category.title()),
        )
    }
}

@Composable
private fun CategoryIcon(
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

/** Leaves its semantics to the row, which offers the switch as an action. */
@Composable
private fun CategorySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val largeFont = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val checkThumb = @Composable {
        Icon(
            imageVector = CheckIcon,
            contentDescription = null,
            modifier = Modifier
                .size(SwitchDefaults.IconSize),
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!largeFont) {
            VerticalDivider(
                modifier = Modifier
                    .height(SwitchDividerHeight),
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .clearAndSetSemantics {},
            thumbContent = checkThumb.takeIf { checked },
        )
    }
}

@Composable
private fun countLine(
    summary: CategorySummary?,
): String {
    return when (summary) {
        null -> stringResource(Res.string.choose_counting)

        is CategorySummary.Contacts -> {
            contactsCountLine(
                summary = summary,
            )
        }

        is CategorySummary.MessagesCalls -> {
            messagesCountLine(
                summary = summary,
            )
        }

        is CategorySummary.Apps -> {
            val apps = formatCount(count = summary.count)
            val withData = formatCount(count = summary.withDataCount)

            stringResource(Res.string.choose_count_apps, apps, withData)
        }

        is CategorySummary.Photos -> {
            val items = formatCount(count = summary.count)
            val size = byteSizeText(
                size = byteSizeOf(bytes = summary.sizeBytes),
            )

            stringResource(Res.string.choose_count_photos, items, size)
        }

        is CategorySummary.Files -> {
            byteSizeText(
                size = byteSizeOf(bytes = summary.sizeBytes),
            )
        }

        is CategorySummary.Settings -> {
            val groups = formatCount(count = summary.groupCount)

            val line = englishPluralOf(
                count = summary.groupCount,
                one = Res.string.choose_count_settings_one,
                other = Res.string.choose_count_settings_other,
            )

            stringResource(line, groups)
        }
    }
}

@Composable
private fun contactsCountLine(
    summary: CategorySummary.Contacts,
): String {
    val count = formatCount(count = summary.count)

    return when {
        summary.accounts.isEmpty() -> count

        else -> {
            val separator = stringResource(Res.string.choose_account_separator)
            val accounts = summary.accounts.joinToString(separator = separator)

            stringResource(Res.string.choose_count_contacts, count, accounts)
        }
    }
}

@Composable
private fun messagesCountLine(
    summary: CategorySummary.MessagesCalls,
): String {
    val sms = formatCount(count = summary.smsCount)
    val calls = formatCount(count = summary.callCount)

    return when (summary.included) {
        MessagesCallsIncluded.SMS_AND_CALLS -> {
            val line = englishPluralOf(
                count = summary.callCount,
                one = Res.string.choose_count_messages_one,
                other = Res.string.choose_count_messages_other,
            )

            stringResource(line, sms, calls)
        }

        MessagesCallsIncluded.SMS -> stringResource(Res.string.choose_count_sms, sms)

        MessagesCallsIncluded.CALLS -> {
            val line = englishPluralOf(
                count = summary.callCount,
                one = Res.string.choose_count_calls_one,
                other = Res.string.choose_count_calls_other,
            )

            stringResource(line, calls)
        }
    }
}

private fun DataCategory.icon(): ImageVector {
    return when (this) {
        DataCategory.CONTACTS -> ContactsIcon
        DataCategory.MESSAGES_CALLS -> SmsIcon
        DataCategory.APPS -> AppsIcon
        DataCategory.PHOTOS -> PhotoLibraryIcon
        DataCategory.FILES -> FolderIcon
        DataCategory.SETTINGS -> TuneIcon
    }
}

private fun DataCategory.title(): StringResource {
    return when (this) {
        DataCategory.CONTACTS -> Res.string.cat_contacts
        DataCategory.MESSAGES_CALLS -> Res.string.cat_messages_calls
        DataCategory.APPS -> Res.string.cat_apps
        DataCategory.PHOTOS -> Res.string.cat_photos
        DataCategory.FILES -> Res.string.cat_files
        DataCategory.SETTINGS -> Res.string.cat_settings
    }
}

@PreviewLightDark
@Composable
private fun CategoryRowPreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            CategoryRow(
                row = CategoryUiModel(
                    category = DataCategory.CONTACTS,
                    checked = true,
                    summary = CategorySummary.Contacts(
                        count = 312,
                        accounts = persistentListOf("Google", "phone"),
                        sizeBytes = 4_000_000,
                    ),
                ),
                shapes = segmentedListItemShapes(index = 0, count = 3),
                onClick = {},
                onCheckedChange = {},
            )
            CategoryRow(
                row = CategoryUiModel(
                    category = DataCategory.MESSAGES_CALLS,
                    checked = false,
                    summary = CategorySummary.MessagesCalls(
                        smsCount = 4_812,
                        callCount = 1_240,
                        included = MessagesCallsIncluded.SMS_AND_CALLS,
                        sizeBytes = 120_000_000,
                    ),
                ),
                shapes = segmentedListItemShapes(index = 1, count = 3),
                onClick = {},
                onCheckedChange = {},
            )
            CategoryRow(
                row = CategoryUiModel(
                    category = DataCategory.APPS,
                    checked = true,
                ),
                shapes = segmentedListItemShapes(index = 2, count = 3),
                onClick = {},
                onCheckedChange = {},
            )
        }
    }
}
