package com.deepfine.domain.nfc.model

data class NfcTag(
  val uid: String,
  val type: NfcTagType,
  val ndef: NfcTagNdefState,
)

sealed interface NfcTagNdefState {
  data class Formatted(
    val maxSize: Int,
    val isWritable: Boolean,
    val content: NfcTagContent,
  ) : NfcTagNdefState

  /** NDEF 포맷 전 태그(NdefFormatable). 첫 기록 시 포맷한다. */
  data object Unformatted : NfcTagNdefState

  data object NotSupported : NfcTagNdefState
}
