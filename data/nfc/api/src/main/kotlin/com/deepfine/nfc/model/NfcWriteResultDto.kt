package com.deepfine.nfc.model

enum class NfcWriteResultDto {
  VERIFIED,
  FORMATTED_UNVERIFIED,
  VERIFY_FAILED,
  TAG_LOST,
  READ_ONLY,
  CAPACITY_EXCEEDED,
  NOT_SUPPORTED,
  IO_ERROR,
}
