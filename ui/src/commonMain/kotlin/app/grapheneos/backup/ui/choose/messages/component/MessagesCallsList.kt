package app.grapheneos.backup.ui.choose.messages.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.common.components.CategoryIcon
import app.grapheneos.backup.ui.common.components.CheckSwitch
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.components.format.englishPluralOf
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.common.components.segmentedListItemColors
import app.grapheneos.backup.ui.common.components.segmentedListItemShapes
import app.grapheneos.backup.ui.common.icons.CallLogIcon
import app.grapheneos.backup.ui.common.icons.SmsIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_count_calls_one
import app.grapheneos.backup.ui.resources.choose_count_calls_other
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.msgs_attachments
import app.grapheneos.backup.ui.resources.msgs_attachments_meta
import app.grapheneos.backup.ui.resources.msgs_calls
import app.grapheneos.backup.ui.resources.msgs_sms
import app.grapheneos.backup.ui.resources.msgs_sms_count_one
import app.grapheneos.backup.ui.resources.msgs_sms_count_other
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val ROW_COUNT = 3

// Moves the checkbox under the SMS title, so the attachments read as part of SMS.
private val AttachmentsIndent = 44.dp

private val CheckboxSlotSize = 40.dp

private val PreviewCounts = MessagesCallsCounts(
    smsCount = 4_812,
    callCount = 1_240,
    attachmentBytes = 1_100_000_000,
)

@Composable
internal fun MessagesCallsList(
    state: MessagesCallsUiState,
    onSmsCheckedChange: (Boolean) -> Unit,
    onAttachmentsCheckedChange: (Boolean) -> Unit,
    onCallsCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        PartRow(
            icon = SmsIcon,
            title = Res.string.msgs_sms,
            countLine = smsCountLine(counts = state.counts),
            checked = state.smsChecked,
            shapes = segmentedListItemShapes(index = 0, count = ROW_COUNT),
            onCheckedChange = onSmsCheckedChange,
        )
        AttachmentsRow(
            countLine = attachmentsCountLine(counts = state.counts),
            checked = state.attachmentsChecked,
            enabled = state.attachmentsEnabled,
            shapes = segmentedListItemShapes(index = 1, count = ROW_COUNT),
            onCheckedChange = onAttachmentsCheckedChange,
        )
        PartRow(
            icon = CallLogIcon,
            title = Res.string.msgs_calls,
            countLine = callsCountLine(counts = state.counts),
            checked = state.callsChecked,
            shapes = segmentedListItemShapes(index = 2, count = ROW_COUNT),
            onCheckedChange = onCallsCheckedChange,
        )
    }
}

@Composable
private fun PartRow(
    icon: ImageVector,
    title: StringResource,
    countLine: String,
    checked: Boolean,
    shapes: ListItemShapes,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = shapes,
        modifier = modifier
            .semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        leadingContent = {
            CategoryIcon(
                icon = icon,
                checked = checked,
            )
        },
        trailingContent = {
            CheckSwitch(
                checked = checked,
                onCheckedChange = null,
            )
        },
        supportingContent = {
            Text(
                text = countLine,
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = stringResource(title),
        )
    }
}

@Composable
private fun AttachmentsRow(
    countLine: String,
    checked: Boolean,
    enabled: Boolean,
    shapes: ListItemShapes,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = shapes,
        modifier = modifier
            .semantics {
                role = Role.Checkbox
                toggleableState = ToggleableState(checked)
            },
        enabled = enabled,
        leadingContent = {
            Box(
                modifier = Modifier
                    .padding(start = AttachmentsIndent)
                    .size(CheckboxSlotSize),
                contentAlignment = Alignment.Center,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                )
            }
        },
        supportingContent = {
            Text(
                text = countLine,
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = stringResource(Res.string.msgs_attachments),
        )
    }
}

@Composable
private fun smsCountLine(
    counts: MessagesCallsCounts?,
): String {
    return when (counts) {
        null -> stringResource(Res.string.choose_counting)

        else -> {
            val count = formatCount(count = counts.smsCount)

            val line = englishPluralOf(
                count = counts.smsCount,
                one = Res.string.msgs_sms_count_one,
                other = Res.string.msgs_sms_count_other,
            )

            stringResource(line, count)
        }
    }
}

@Composable
private fun attachmentsCountLine(
    counts: MessagesCallsCounts?,
): String {
    return when (counts) {
        null -> stringResource(Res.string.choose_counting)

        else -> {
            val size = byteSizeText(
                size = byteSizeOf(bytes = counts.attachmentBytes),
            )

            stringResource(Res.string.msgs_attachments_meta, size)
        }
    }
}

@Composable
private fun callsCountLine(
    counts: MessagesCallsCounts?,
): String {
    return when (counts) {
        null -> stringResource(Res.string.choose_counting)

        else -> {
            val count = formatCount(count = counts.callCount)

            val line = englishPluralOf(
                count = counts.callCount,
                one = Res.string.choose_count_calls_one,
                other = Res.string.choose_count_calls_other,
            )

            stringResource(line, count)
        }
    }
}

@PreviewLightDark
@Composable
private fun MessagesCallsListPreview() {
    BackupPreviewTheme {
        MessagesCallsList(
            state = MessagesCallsUiState(
                smsChecked = true,
                attachmentsChecked = true,
                attachmentsEnabled = true,
                callsChecked = true,
                counts = PreviewCounts,
            ),
            onSmsCheckedChange = {},
            onAttachmentsCheckedChange = {},
            onCallsCheckedChange = {},
            modifier = Modifier
                .padding(24.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun MessagesCallsListSmsOffPreview() {
    BackupPreviewTheme {
        MessagesCallsList(
            state = MessagesCallsUiState(
                smsChecked = false,
                attachmentsChecked = false,
                attachmentsEnabled = false,
                callsChecked = true,
                counts = PreviewCounts,
            ),
            onSmsCheckedChange = {},
            onAttachmentsCheckedChange = {},
            onCallsCheckedChange = {},
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
