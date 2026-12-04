package com.deepfine.editor.contract

sealed interface EditorSideEffect {
  data class ShowSnackbar(val message: EditorMessage) : EditorSideEffect

  data object OpenNfcSettings : EditorSideEffect
}

enum class EditorMessage {
  TAG_READ,
  TAG_READ_FAILED,
  TAG_IGNORED_WHILE_EDITING,
  WRITE_SUCCEEDED,
  WRITE_UNVERIFIED,
  WRITE_UID_MISMATCH,
  WRITE_NOT_SUPPORTED,
  WRITE_READ_ONLY,
  WRITE_PROTECTED_DATA,
  WRITE_TOO_MANY_ITEMS,
  WRITE_INVALID_KEY,
  WRITE_CAPACITY_EXCEEDED,
  WRITE_TAG_LOST,
  WRITE_IO_ERROR,
  WRITE_VERIFY_FAILED,
}
