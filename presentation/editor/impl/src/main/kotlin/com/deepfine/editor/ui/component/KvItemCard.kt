package com.deepfine.editor.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepfine.domain.kv.KvFormat
import com.deepfine.domain.kv.KvKeyError
import com.deepfine.editor.R
import com.deepfine.editor.contract.EditorItemUiModel
import com.deepfine.editor.ui.toStringRes
import com.deepfine.presentation.theme.ApplicationTheme

private const val VALUE_MAX_VISIBLE_LINES: Int = 6

@Composable
internal fun KvItemCard(
  item: EditorItemUiModel,
  onKeyChange: (String) -> Unit,
  onValueChange: (String) -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyState: TextFieldState = rememberSyncedTextFieldState(initialText = item.key, onTextChange = onKeyChange)
  val valueState: TextFieldState = rememberSyncedTextFieldState(initialText = item.value, onTextChange = onValueChange)
  val keyError: KvKeyError? = item.keyError

  Card(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      OutlinedTextField(
        state = keyState,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.editor_item_key)) },
        isError = keyError != null,
        supportingText = {
          Text(
            text = when (keyError) {
              null -> stringResource(R.string.editor_item_key_length, item.key.length, KvFormat.MAX_KEY_LENGTH)
              KvKeyError.TOO_LONG -> stringResource(keyError.toStringRes(), KvFormat.MAX_KEY_LENGTH)
              else -> stringResource(keyError.toStringRes())
            },
          )
        },
        keyboardOptions = KeyboardOptions(
          capitalization = KeyboardCapitalization.None,
          autoCorrectEnabled = false,
          keyboardType = KeyboardType.Ascii,
        ),
        lineLimits = TextFieldLineLimits.SingleLine,
      )

      OutlinedTextField(
        state = valueState,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.editor_item_value)) },
        supportingText = { Text(text = stringResource(R.string.editor_item_value_bytes, item.valueBytes)) },
        lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = VALUE_MAX_VISIBLE_LINES),
      )

      TextButton(
        onClick = onDeleteClick,
        modifier = Modifier.align(Alignment.End),
      ) {
        Text(text = stringResource(R.string.editor_item_delete))
      }
    }
  }
}

/**
 * 입력 상태는 UI가 소유하고 변경 내용만 ViewModel에 전달한다.
 * StateFlow를 거쳐 텍스트를 되돌려 받으면 한글 IME 조합이 깨질 수 있기 때문이다.
 * TextFieldState.text는 조합 중인 글자를 포함하므로 조합 중에도 용량이 갱신된다.
 */
@Composable
private fun rememberSyncedTextFieldState(
  initialText: String,
  onTextChange: (String) -> Unit,
): TextFieldState {
  val state: TextFieldState = rememberTextFieldState(initialText)
  val currentOnTextChange by rememberUpdatedState(onTextChange)

  LaunchedEffect(state) {
    snapshotFlow { state.text.toString() }.collect { text -> currentOnTextChange(text) }
  }
  return state
}

@Preview
@Composable
private fun KvItemCardPreview() {
  ApplicationTheme {
    KvItemCard(
      item = EditorItemUiModel(id = 0L, key = "memo", value = "특이사항 없음", valueBytes = 19),
      onKeyChange = {},
      onValueChange = {},
      onDeleteClick = {},
    )
  }
}
