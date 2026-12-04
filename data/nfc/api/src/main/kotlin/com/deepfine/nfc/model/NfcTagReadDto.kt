package com.deepfine.nfc.model

import com.deepfine.domain.nfc.model.NdefRecordData

sealed interface NfcTagReadDto {
  val uid: ByteArray

  /**
   * @property getVersionResponse NTAG GET_VERSION(0x60) 응답. 지원하지 않는 태그·기기면 null
   */
  class Success(
    override val uid: ByteArray,
    val getVersionResponse: ByteArray?,
    val ndef: NdefReadDto,
  ) : NfcTagReadDto

  class Failure(
    override val uid: ByteArray,
    val reason: NfcReadFailureDto,
  ) : NfcTagReadDto
}

sealed interface NdefReadDto {
  /** @property records NDEF 메시지가 없으면 null */
  class Formatted(
    val maxSize: Int,
    val isWritable: Boolean,
    val records: List<NdefRecordData>?,
  ) : NdefReadDto

  /** NDEF 메시지를 해석할 수 없음(FormatException) */
  class Malformed(
    val maxSize: Int,
    val isWritable: Boolean,
  ) : NdefReadDto

  data object Formatable : NdefReadDto

  data object Unsupported : NdefReadDto
}

enum class NfcReadFailureDto {
  TAG_LOST,
  IO_ERROR,
}

enum class NfcAvailabilityDto {
  UNSUPPORTED,
  DISABLED,
  ENABLED,
}
