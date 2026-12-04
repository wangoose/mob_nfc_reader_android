package com.deepfine.editor.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepfine.domain.kv.KvFormat
import com.deepfine.domain.kv.KvWriteBlockReason
import com.deepfine.editor.R
import com.deepfine.presentation.theme.ApplicationTheme
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

private const val WARNING_USAGE_RATIO: Float = 0.9f

@Composable
internal fun CapacityCard(
  usedBytes: Int,
  maxBytes: Int?,
  isMaxEstimated: Boolean,
  writeBlockReasons: ImmutableSet<KvWriteBlockReason>,
  modifier: Modifier = Modifier,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(R.string.editor_capacity_title),
        style = MaterialTheme.typography.titleMedium,
      )

      when (maxBytes) {
        null -> Text(text = stringResource(R.string.editor_capacity_usage_without_max, usedBytes))
        else -> CapacityUsage(usedBytes = usedBytes, maxBytes = maxBytes, isMaxEstimated = isMaxEstimated)
      }

      writeBlockReasons.forEach { reason ->
        Text(
          text = reason.toText(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun CapacityUsage(
  usedBytes: Int,
  maxBytes: Int,
  isMaxEstimated: Boolean,
) {
  val remainingBytes: Int = maxBytes - usedBytes
  val usageRatio: Float = usedBytes.toFloat() / maxBytes
  val progressColor: Color = when {
    remainingBytes < 0 -> MaterialTheme.colorScheme.error
    usageRatio >= WARNING_USAGE_RATIO -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.primary
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(text = stringResource(R.string.editor_capacity_usage, usedBytes, maxBytes))
      Text(
        text = when {
          remainingBytes < 0 -> stringResource(R.string.editor_capacity_exceeded, -remainingBytes)
          else -> stringResource(R.string.editor_capacity_remaining, remainingBytes)
        },
        color = progressColor,
      )
    }

    LinearProgressIndicator(
      progress = { usageRatio.coerceIn(0f, 1f) },
      modifier = Modifier.fillMaxWidth(),
      color = progressColor,
    )

    if (isMaxEstimated) {
      Text(
        text = stringResource(R.string.editor_capacity_estimated),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun KvWriteBlockReason.toText(): String = when (this) {
  KvWriteBlockReason.TOO_MANY_ITEMS -> stringResource(R.string.editor_write_block_too_many_items, KvFormat.MAX_ITEM_COUNT)
  KvWriteBlockReason.INVALID_KEY -> stringResource(R.string.editor_write_block_invalid_key)
  KvWriteBlockReason.CAPACITY_EXCEEDED -> stringResource(R.string.editor_write_block_capacity_exceeded)
}

@Preview
@Composable
private fun CapacityCardPreview() {
  ApplicationTheme {
    CapacityCard(
      usedBytes = 150,
      maxBytes = 142,
      isMaxEstimated = false,
      writeBlockReasons = persistentSetOf(KvWriteBlockReason.CAPACITY_EXCEEDED),
    )
  }
}
