package com.deepfine.editor.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepfine.domain.nfc.model.NfcTagType
import com.deepfine.editor.R
import com.deepfine.editor.contract.EditorTagStatus
import com.deepfine.editor.contract.EditorTagUiModel
import com.deepfine.editor.ui.toStringRes
import com.deepfine.presentation.theme.ApplicationTheme

@Composable
internal fun TagInfoCard(
  tag: EditorTagUiModel?,
  modifier: Modifier = Modifier,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = stringResource(R.string.editor_tag_title),
        style = MaterialTheme.typography.titleMedium,
      )

      when (tag) {
        null -> Text(text = stringResource(R.string.editor_tag_none))
        else -> TagInfoRows(tag = tag)
      }
    }
  }
}

@Composable
private fun TagInfoRows(tag: EditorTagUiModel) {
  val typeText: String = when (tag.type) {
    NfcTagType.UNKNOWN -> stringResource(R.string.editor_tag_type_unknown)
    else -> tag.type.name
  }
  val writableText: String = when (tag.isWritable) {
    true -> stringResource(R.string.editor_tag_writable_yes)
    false -> stringResource(R.string.editor_tag_writable_no)
  }
  val isWarningStatus: Boolean = tag.status in WARNING_STATUSES

  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    InfoRow(label = stringResource(R.string.editor_tag_type), value = typeText)
    InfoRow(label = stringResource(R.string.editor_tag_uid), value = tag.uid)
    InfoRow(label = stringResource(R.string.editor_tag_writable), value = writableText, isWarning = !tag.isWritable)
    InfoRow(label = stringResource(R.string.editor_tag_content), value = stringResource(tag.status.toStringRes()), isWarning = isWarningStatus)
  }
}

@Composable
private fun InfoRow(
  label: String,
  value: String,
  isWarning: Boolean = false,
) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = when (isWarning) {
        true -> MaterialTheme.colorScheme.error
        false -> MaterialTheme.colorScheme.onSurface
      },
    )
  }
}

private val WARNING_STATUSES: Set<EditorTagStatus> = setOf(
  EditorTagStatus.FOREIGN_DATA,
  EditorTagStatus.UNREADABLE,
  EditorTagStatus.PROTECTED_DATA,
  EditorTagStatus.NOT_SUPPORTED,
)

@Preview
@Composable
private fun TagInfoCardPreview() {
  ApplicationTheme {
    TagInfoCard(
      tag = EditorTagUiModel(
        uid = "04:A1:B2:C3:D4:E5:F6",
        type = NfcTagType.NTAG215,
        isWritable = true,
        status = EditorTagStatus.FOREIGN_DATA,
        isMaxSizeEstimated = false,
      ),
    )
  }
}
