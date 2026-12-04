package com.deepfine.editor.contract

sealed interface EditorSideEffect {
  data class ShowSnackbar(val message: EditorMessage) : EditorSideEffect

  data object OpenNfcSettings : EditorSideEffect
}

enum class EditorMessage {
  TAG_READ,
  TAG_READ_FAILED,
  TAG_IGNORED_WHILE_EDITING,
}
