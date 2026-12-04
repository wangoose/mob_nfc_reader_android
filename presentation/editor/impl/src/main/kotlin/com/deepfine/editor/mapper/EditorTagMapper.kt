package com.deepfine.editor.mapper

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState
import com.deepfine.editor.contract.EditorTagStatus
import com.deepfine.editor.contract.EditorTagUiModel

internal fun NfcTag.toUiModel(): EditorTagUiModel = EditorTagUiModel(
  uid = uid,
  type = type,
  isWritable = when (val state: NfcTagNdefState = ndef) {
    is NfcTagNdefState.Formatted -> state.isWritable
    NfcTagNdefState.Unformatted -> true
    NfcTagNdefState.NotSupported -> false
  },
  status = toStatus(),
  isMaxSizeEstimated = ndef == NfcTagNdefState.Unformatted,
)

/** 포맷 전 태그는 실제 값을 조회할 수 없어 태그 종류 기준 예상값을 쓴다. */
internal fun NfcTag.maxNdefSize(): Int? = when (val state: NfcTagNdefState = ndef) {
  is NfcTagNdefState.Formatted -> state.maxSize
  NfcTagNdefState.Unformatted -> type.estimatedMaxNdefSize
  NfcTagNdefState.NotSupported -> null
}

internal fun NfcTag.kvItems(): List<KvItem> {
  val content: NfcTagContent = (ndef as? NfcTagNdefState.Formatted)?.content ?: return emptyList()

  return when (content) {
    is NfcTagContent.Kv -> content.items

    is NfcTagContent.Foreign -> content.kvItems.orEmpty()

    NfcTagContent.Empty,
    NfcTagContent.Unreadable,
    is NfcTagContent.ProtectedKv,
    -> emptyList()
  }
}

private fun NfcTag.toStatus(): EditorTagStatus = when (val state: NfcTagNdefState = ndef) {
  NfcTagNdefState.Unformatted -> EditorTagStatus.UNFORMATTED

  NfcTagNdefState.NotSupported -> EditorTagStatus.NOT_SUPPORTED

  is NfcTagNdefState.Formatted -> when (state.content) {
    NfcTagContent.Empty -> EditorTagStatus.EMPTY
    is NfcTagContent.Kv -> EditorTagStatus.KV_DATA
    is NfcTagContent.Foreign -> EditorTagStatus.FOREIGN_DATA
    NfcTagContent.Unreadable -> EditorTagStatus.UNREADABLE
    is NfcTagContent.ProtectedKv -> EditorTagStatus.PROTECTED_DATA
  }
}
