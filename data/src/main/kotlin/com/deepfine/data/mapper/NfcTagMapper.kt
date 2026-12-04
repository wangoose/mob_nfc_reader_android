package com.deepfine.data.mapper

import com.deepfine.domain.nfc.NdefContentClassifier
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcScanFailure
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState
import com.deepfine.domain.nfc.model.NfcTagType
import com.deepfine.domain.nfc.model.NfcWriteResult
import com.deepfine.nfc.model.NdefReadDto
import com.deepfine.nfc.model.NfcAvailabilityDto
import com.deepfine.nfc.model.NfcReadFailureDto
import com.deepfine.nfc.model.NfcTagReadDto
import com.deepfine.nfc.model.NfcWriteResultDto

internal object NfcTagMapper {
  // NTAG21x GET_VERSION 응답: [1] vendor(NXP 0x04), [2] product type(NTAG 0x04), [6] storage size
  private const val GET_VERSION_RESPONSE_LENGTH: Int = 8
  private const val VENDOR_ID_INDEX: Int = 1
  private const val PRODUCT_TYPE_INDEX: Int = 2
  private const val STORAGE_SIZE_INDEX: Int = 6
  private const val VENDOR_NXP: Byte = 0x04
  private const val PRODUCT_TYPE_NTAG: Byte = 0x04
  private const val STORAGE_SIZE_NTAG213: Byte = 0x0F
  private const val STORAGE_SIZE_NTAG215: Byte = 0x11
  private const val STORAGE_SIZE_NTAG216: Byte = 0x13
  private const val UID_SEPARATOR: String = ":"
  private const val HEX_RADIX: Int = 16

  fun toScanResult(dto: NfcTagReadDto): NfcScanResult = when (dto) {
    is NfcTagReadDto.Success -> NfcScanResult.Scanned(
      NfcTag(
        uid = formatUid(dto.uid),
        type = toTagType(dto.getVersionResponse),
        ndef = toNdefState(dto.ndef),
      ),
    )

    is NfcTagReadDto.Failure -> NfcScanResult.Failed(
      uid = formatUid(dto.uid),
      reason = when (dto.reason) {
        NfcReadFailureDto.TAG_LOST -> NfcScanFailure.TAG_LOST
        NfcReadFailureDto.IO_ERROR -> NfcScanFailure.IO_ERROR
      },
    )
  }

  fun toAvailability(dto: NfcAvailabilityDto): NfcAvailability = when (dto) {
    NfcAvailabilityDto.UNSUPPORTED -> NfcAvailability.UNSUPPORTED
    NfcAvailabilityDto.DISABLED -> NfcAvailability.DISABLED
    NfcAvailabilityDto.ENABLED -> NfcAvailability.ENABLED
  }

  fun formatUid(uid: ByteArray): String = uid.joinToString(separator = UID_SEPARATOR) { byte -> "%02X".format(byte) }

  /** [formatUid]의 역변환 */
  fun parseUid(uid: String): ByteArray = uid
    .split(UID_SEPARATOR)
    .map { byte -> byte.toInt(HEX_RADIX).toByte() }
    .toByteArray()

  fun toWriteResult(dto: NfcWriteResultDto): NfcWriteResult = when (dto) {
    NfcWriteResultDto.VERIFIED -> NfcWriteResult.VERIFIED
    NfcWriteResultDto.FORMATTED_UNVERIFIED -> NfcWriteResult.FORMATTED_UNVERIFIED
    NfcWriteResultDto.VERIFY_FAILED -> NfcWriteResult.VERIFY_FAILED
    NfcWriteResultDto.TAG_LOST -> NfcWriteResult.TAG_LOST
    NfcWriteResultDto.READ_ONLY -> NfcWriteResult.READ_ONLY
    NfcWriteResultDto.CAPACITY_EXCEEDED -> NfcWriteResult.CAPACITY_EXCEEDED
    NfcWriteResultDto.NOT_SUPPORTED -> NfcWriteResult.NOT_SUPPORTED
    NfcWriteResultDto.IO_ERROR -> NfcWriteResult.IO_ERROR
  }

  fun toTagType(getVersionResponse: ByteArray?): NfcTagType {
    val isNtag: Boolean = getVersionResponse != null &&
      getVersionResponse.size == GET_VERSION_RESPONSE_LENGTH &&
      getVersionResponse[VENDOR_ID_INDEX] == VENDOR_NXP &&
      getVersionResponse[PRODUCT_TYPE_INDEX] == PRODUCT_TYPE_NTAG
    if (!isNtag) return NfcTagType.UNKNOWN

    return when (getVersionResponse[STORAGE_SIZE_INDEX]) {
      STORAGE_SIZE_NTAG213 -> NfcTagType.NTAG213
      STORAGE_SIZE_NTAG215 -> NfcTagType.NTAG215
      STORAGE_SIZE_NTAG216 -> NfcTagType.NTAG216
      else -> NfcTagType.UNKNOWN
    }
  }

  private fun toNdefState(dto: NdefReadDto): NfcTagNdefState = when (dto) {
    is NdefReadDto.Formatted -> NfcTagNdefState.Formatted(
      maxSize = dto.maxSize,
      isWritable = dto.isWritable,
      content = NdefContentClassifier.classify(dto.records),
    )

    is NdefReadDto.Malformed -> NfcTagNdefState.Formatted(
      maxSize = dto.maxSize,
      isWritable = dto.isWritable,
      content = NfcTagContent.Unreadable,
    )

    NdefReadDto.Formatable -> NfcTagNdefState.Unformatted

    NdefReadDto.Unsupported -> NfcTagNdefState.NotSupported
  }
}
