package com.deepfine.domain.kv

sealed interface KvDecodeResult {
  data class Success(val items: List<KvItem>) : KvDecodeResult

  /** 같은 레코드 타입이지만 이 앱이 해석할 수 없는 버전. 덮어쓰기 금지 대상이다. */
  data class UnsupportedVersion(val version: Int) : KvDecodeResult

  /** 같은 레코드 타입이지만 구조가 손상된 데이터. 덮어쓰기 금지 대상이다. */
  data class Malformed(val reason: KvMalformedReason) : KvDecodeResult
}

enum class KvMalformedReason {
  EMPTY_PAYLOAD,
  TRUNCATED,
  INVALID_KEY_LENGTH,
  INVALID_KEY,
  DUPLICATE_KEY,
  TOO_MANY_ITEMS,
  INVALID_VALUE_LENGTH,
  INVALID_UTF8,
}
