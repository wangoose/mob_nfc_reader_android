package com.deepfine.editor.contract

sealed interface EditorIntent {
  data object OnScreenResumed : EditorIntent

  data class OnItemKeyChanged(
    val id: Long,
    val key: String,
  ) : EditorIntent

  data class OnItemValueChanged(
    val id: Long,
    val value: String,
  ) : EditorIntent

  data object OnItemAddRequested : EditorIntent

  data class OnItemDeleteRequested(val id: Long) : EditorIntent

  data object OnReadRequested : EditorIntent

  data object OnReadCancelled : EditorIntent

  data object OnWriteToSameTagRequested : EditorIntent

  data object OnWriteToNewTagRequested : EditorIntent

  data object OnWriteConfirmed : EditorIntent

  data object OnWriteCancelled : EditorIntent

  data object OnNfcSettingsRequested : EditorIntent
}
