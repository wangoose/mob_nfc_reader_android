package com.deepfine.domain.kv

/**
 * 실시간 용량 계산. [KvPayloadCodec.encode] 결과 크기와 항상 같아야 한다.
 * Key 규칙을 위반한 입력도 계산한다(입력은 막지 않고 쓰기만 막는 정책).
 */
object KvSizeCalculator {
  private const val VERSION_BYTES: Int = 1
  private const val KEY_LENGTH_BYTES: Int = 1

  // NDEF 레코드 헤더: flags(1) + type length(1) + payload length(SR 1 / 일반 4). ID 필드 없음.
  private const val NDEF_FLAGS_AND_TYPE_LENGTH_BYTES: Int = 2
  private const val SHORT_RECORD_PAYLOAD_LENGTH_BYTES: Int = 1
  private const val LONG_RECORD_PAYLOAD_LENGTH_BYTES: Int = 4
  private const val SHORT_RECORD_MAX_PAYLOAD_BYTES: Int = 255

  private val NDEF_RECORD_TYPE_BYTES: Int = KvFormat.NDEF_RECORD_TYPE.encodeToByteArray().size

  fun payloadSize(items: List<KvItem>): Int = VERSION_BYTES + items.sumOf { item -> itemSize(item) }

  /** 단일 External 레코드로 구성한 NDEF 메시지 크기. Ndef.getMaxSize()와 직접 비교한다. */
  fun ndefMessageSize(payloadSize: Int): Int {
    val payloadLengthBytes: Int = when {
      payloadSize <= SHORT_RECORD_MAX_PAYLOAD_BYTES -> SHORT_RECORD_PAYLOAD_LENGTH_BYTES
      else -> LONG_RECORD_PAYLOAD_LENGTH_BYTES
    }
    return NDEF_FLAGS_AND_TYPE_LENGTH_BYTES + payloadLengthBytes + NDEF_RECORD_TYPE_BYTES + payloadSize
  }

  fun ndefMessageSize(items: List<KvItem>): Int = ndefMessageSize(payloadSize(items))

  private fun itemSize(item: KvItem): Int {
    val keyBytes: Int = item.key.encodeToByteArray().size
    val valueBytes: Int = item.value.encodeToByteArray().size
    return KEY_LENGTH_BYTES + keyBytes + VarInt.size(valueBytes) + valueBytes
  }
}
