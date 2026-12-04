package com.deepfine.domain.nfc.model

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvMalformedReason

sealed interface NfcTagContent {
  /** 쓰기 허용 */
  data object Empty : NfcTagContent

  /** 이 앱의 레코드만 존재. 정상 편집·쓰기 허용 */
  data class Kv(val items: List<KvItem>) : NfcTagContent

  /**
   * 지원하지 않는 레코드가 하나 이상 포함됨. 메시지 전체 교체 동의 후에만 쓰기 허용.
   * @property kvItems 함께 들어 있는 이 앱의 데이터(없으면 null)
   */
  data class Foreign(
    val recordCount: Int,
    val kvItems: List<KvItem>?,
  ) : NfcTagContent

  /** NDEF 메시지 자체를 해석할 수 없음. 메시지 전체 교체 동의 후에만 쓰기 허용 */
  data object Unreadable : NfcTagContent

  /** 이 앱의 레코드 타입이지만 해석할 수 없음. 쓰기 금지 */
  data class ProtectedKv(val reason: ProtectedKvReason) : NfcTagContent
}

sealed interface ProtectedKvReason {
  data class UnsupportedVersion(val version: Int) : ProtectedKvReason

  data class Malformed(val reason: KvMalformedReason) : ProtectedKvReason

  data object MultipleRecords : ProtectedKvReason
}
