package com.deepfine.domain.nfc.model

enum class NfcWriteResult {
  /** 기록 후 다시 읽어 바이트 단위로 일치함을 확인함 */
  VERIFIED,

  /** 포맷과 함께 기록함. 같은 Tag 객체로는 다시 읽을 수 없어 재태깅으로 확인해야 한다. */
  FORMATTED_UNVERIFIED,

  /** 다시 읽은 내용이 기록한 내용과 다름 */
  VERIFY_FAILED,

  /** 기록 중 태그가 떨어짐. 기록은 원자적이지 않아 태그 내용이 손상됐을 수 있다. */
  TAG_LOST,
  READ_ONLY,
  CAPACITY_EXCEEDED,
  NOT_SUPPORTED,
  IO_ERROR,
}
