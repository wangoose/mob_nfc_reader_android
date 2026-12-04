package com.deepfine.domain.nfc.model

/** NDEF 레코드 원본. 배열 필드를 가지므로 data class로 만들지 않는다. */
class NdefRecordData(
  val tnf: Int,
  val type: ByteArray,
  val payload: ByteArray,
) {
  companion object {
    const val TNF_EMPTY: Int = 0x00
    const val TNF_EXTERNAL_TYPE: Int = 0x04
  }
}
