package com.deepfine.domain.nfc.model

/**
 * @property estimatedMaxNdefSize 공장 출하 CC 기준 Ndef.getMaxSize() 예상값(AOSP rw_t2t 계산식).
 * 실제 판단은 태그에서 조회한 값을 쓰며, 포맷 전 태그처럼 조회할 수 없을 때만 참고한다.
 */
enum class NfcTagType(val estimatedMaxNdefSize: Int?) {
  NTAG213(estimatedMaxNdefSize = 142),
  NTAG215(estimatedMaxNdefSize = 492),
  NTAG216(estimatedMaxNdefSize = 868),
  UNKNOWN(estimatedMaxNdefSize = null),
}
