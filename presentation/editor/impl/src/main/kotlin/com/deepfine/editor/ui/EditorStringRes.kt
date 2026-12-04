package com.deepfine.editor.ui

import androidx.annotation.StringRes
import com.deepfine.domain.kv.KvKeyError
import com.deepfine.editor.R
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorTagStatus

@StringRes
internal fun EditorMessage.toStringRes(): Int = when (this) {
  EditorMessage.TAG_READ -> R.string.editor_message_tag_read
  EditorMessage.TAG_READ_FAILED -> R.string.editor_message_tag_read_failed
  EditorMessage.TAG_IGNORED_WHILE_EDITING -> R.string.editor_message_tag_ignored_while_editing
}

@StringRes
internal fun EditorTagStatus.toStringRes(): Int = when (this) {
  EditorTagStatus.EMPTY -> R.string.editor_tag_status_empty
  EditorTagStatus.UNFORMATTED -> R.string.editor_tag_status_unformatted
  EditorTagStatus.KV_DATA -> R.string.editor_tag_status_kv_data
  EditorTagStatus.FOREIGN_DATA -> R.string.editor_tag_status_foreign_data
  EditorTagStatus.UNREADABLE -> R.string.editor_tag_status_unreadable
  EditorTagStatus.PROTECTED_DATA -> R.string.editor_tag_status_protected_data
  EditorTagStatus.NOT_SUPPORTED -> R.string.editor_tag_status_not_supported
}

@StringRes
internal fun KvKeyError.toStringRes(): Int = when (this) {
  KvKeyError.EMPTY -> R.string.editor_key_error_empty
  KvKeyError.TOO_LONG -> R.string.editor_key_error_too_long
  KvKeyError.INVALID_CHARACTER -> R.string.editor_key_error_invalid_character
  KvKeyError.DUPLICATE -> R.string.editor_key_error_duplicate
}
