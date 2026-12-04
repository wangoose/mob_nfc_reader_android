package com.deepfine.editor.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepfine.editor.R
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorMode
import com.deepfine.editor.contract.EditorWriteConfirmReason
import com.deepfine.editor.contract.EditorWriteConfirmation
import com.deepfine.editor.contract.EditorWriteSession
import com.deepfine.editor.contract.EditorWriteTarget
import com.deepfine.editor.ui.toStringRes
import com.deepfine.presentation.theme.ApplicationTheme

/** 읽기·쓰기 진행 중 표시하는 다이얼로그. 편집 상태에서는 아무것도 표시하지 않는다. */
@Composable
internal fun EditorDialogs(
  mode: EditorMode,
  writeSession: EditorWriteSession?,
  onReadCancel: () -> Unit,
  onWriteConfirm: () -> Unit,
  onWriteCancel: () -> Unit,
) {
  when (mode) {
    EditorMode.EDITING -> Unit

    EditorMode.WAITING_FOR_READ -> MessageDialog(
      title = stringResource(R.string.editor_read_waiting_title),
      message = stringResource(R.string.editor_read_waiting_message),
      dismissText = stringResource(R.string.editor_read_cancel),
      onDismiss = onReadCancel,
    )

    EditorMode.WAITING_FOR_WRITE -> writeSession?.let { session ->
      WriteWaitingDialog(session = session, onCancel = onWriteCancel)
    }

    EditorMode.CONFIRMING_WRITE -> writeSession?.confirmation?.let { confirmation ->
      WriteConfirmDialog(confirmation = confirmation, onConfirm = onWriteConfirm, onCancel = onWriteCancel)
    }

    EditorMode.WRITING -> WritingDialog()

    EditorMode.WAITING_FOR_VERIFY -> MessageDialog(
      title = stringResource(R.string.editor_verify_waiting_title),
      message = stringResource(R.string.editor_verify_waiting_message, writeSession?.verifyingUid.orEmpty()),
      notice = writeSession?.notice,
      dismissText = stringResource(R.string.editor_write_cancel),
      onDismiss = onWriteCancel,
    )
  }
}

@Composable
private fun WriteWaitingDialog(
  session: EditorWriteSession,
  onCancel: () -> Unit,
) {
  val consentedUid: String? = session.consentedUid
  val message: String = when {
    consentedUid != null -> stringResource(R.string.editor_write_waiting_consented, consentedUid)
    session.target == EditorWriteTarget.SAME_TAG -> stringResource(R.string.editor_write_waiting_same_tag, session.sameTagUid.orEmpty())
    else -> stringResource(R.string.editor_write_waiting_new_tag)
  }

  MessageDialog(
    title = stringResource(R.string.editor_write_waiting_title),
    message = message + "\n" + stringResource(R.string.editor_write_waiting_hint),
    notice = session.notice,
    dismissText = stringResource(R.string.editor_write_cancel),
    onDismiss = onCancel,
  )
}

@Composable
private fun WriteConfirmDialog(
  confirmation: EditorWriteConfirmation,
  onConfirm: () -> Unit,
  onCancel: () -> Unit,
) {
  val message: String = when (confirmation.reason) {
    EditorWriteConfirmReason.REPLACE_FOREIGN -> stringResource(R.string.editor_confirm_replace_foreign, confirmation.uid, confirmation.count)

    EditorWriteConfirmReason.REPLACE_UNREADABLE -> stringResource(R.string.editor_confirm_replace_unreadable, confirmation.uid)

    EditorWriteConfirmReason.REPLACE_EXISTING_KV -> stringResource(
      R.string.editor_confirm_replace_existing_kv,
      confirmation.uid,
      confirmation.count,
    )
  }

  AlertDialog(
    onDismissRequest = onCancel,
    confirmButton = {
      TextButton(onClick = onConfirm) {
        Text(text = stringResource(R.string.editor_confirm_accept), color = MaterialTheme.colorScheme.error)
      }
    },
    dismissButton = {
      TextButton(onClick = onCancel) {
        Text(text = stringResource(R.string.editor_write_cancel))
      }
    },
    title = { Text(text = stringResource(R.string.editor_confirm_title)) },
    text = { Text(text = message) },
  )
}

/** 기록 중에는 닫을 수 없다. 중간에 떼면 태그가 손상될 수 있다. */
@Composable
private fun WritingDialog() {
  AlertDialog(
    onDismissRequest = {},
    confirmButton = {},
    title = { Text(text = stringResource(R.string.editor_writing_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.editor_writing_message))
        LinearProgressIndicator()
      }
    },
  )
}

@Composable
private fun MessageDialog(
  title: String,
  message: String,
  dismissText: String,
  onDismiss: () -> Unit,
  notice: EditorMessage? = null,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(text = dismissText)
      }
    },
    title = { Text(text = title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = message)

        if (notice != null) {
          Text(text = stringResource(notice.toStringRes()), color = MaterialTheme.colorScheme.error)
        }
      }
    },
  )
}

@Preview
@Composable
private fun WriteWaitingDialogPreview() {
  ApplicationTheme {
    EditorDialogs(
      mode = EditorMode.WAITING_FOR_WRITE,
      writeSession = EditorWriteSession(
        target = EditorWriteTarget.SAME_TAG,
        sameTagUid = "04:A1:B2:C3:D4:E5:F6",
        notice = EditorMessage.WRITE_UID_MISMATCH,
      ),
      onReadCancel = {},
      onWriteConfirm = {},
      onWriteCancel = {},
    )
  }
}

@Preview
@Composable
private fun WriteConfirmDialogPreview() {
  ApplicationTheme {
    EditorDialogs(
      mode = EditorMode.CONFIRMING_WRITE,
      writeSession = EditorWriteSession(
        target = EditorWriteTarget.NEW_TAG,
        confirmation = EditorWriteConfirmation(
          uid = "04:A1:B2:C3:D4:E5:F6",
          reason = EditorWriteConfirmReason.REPLACE_FOREIGN,
          count = 2,
        ),
      ),
      onReadCancel = {},
      onWriteConfirm = {},
      onWriteCancel = {},
    )
  }
}
