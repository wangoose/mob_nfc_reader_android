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
  EditorMessage.WRITE_SUCCEEDED -> R.string.editor_message_write_succeeded
  EditorMessage.WRITE_UNVERIFIED -> R.string.editor_message_write_unverified
  EditorMessage.WRITE_UID_MISMATCH -> R.string.editor_message_write_uid_mismatch
  EditorMessage.WRITE_NOT_SUPPORTED -> R.string.editor_message_write_not_supported
  EditorMessage.WRITE_READ_ONLY -> R.string.editor_message_write_read_only
  EditorMessage.WRITE_PROTECTED_DATA -> R.string.editor_message_write_protected_data
  EditorMessage.WRITE_TOO_MANY_ITEMS -> R.string.editor_message_write_too_many_items
  EditorMessage.WRITE_INVALID_KEY -> R.string.editor_message_write_invalid_key
  EditorMessage.WRITE_CAPACITY_EXCEEDED -> R.string.editor_message_write_capacity_exceeded
  EditorMessage.WRITE_TAG_LOST -> R.string.editor_message_write_tag_lost
  EditorMessage.WRITE_IO_ERROR -> R.string.editor_message_write_io_error
  EditorMessage.WRITE_VERIFY_FAILED -> R.string.editor_message_write_verify_failed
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
