package com.deepfine.domain.kv

import java.io.ByteArrayOutputStream

/** Unsigned LEB128. 디코딩은 최소 길이 인코딩만 허용한다. */
internal object VarInt {
  // 2^28 - 1까지 표현. NFC 태그 용량(최대 수 KB)보다 충분히 크다.
  private const val MAX_ENCODED_BYTES: Int = 4
  private const val PAYLOAD_MASK: Int = 0x7F
  private const val CONTINUATION_BIT: Int = 0x80
  private const val BITS_PER_BYTE: Int = 7

  data class Decoded(
    val value: Int,
    val byteCount: Int,
  )

  fun size(value: Int): Int {
    require(value >= 0) { "VarInt value must be non-negative: $value" }

    var remaining: Int = value ushr BITS_PER_BYTE
    var byteCount = 1
    while (remaining != 0) {
      remaining = remaining ushr BITS_PER_BYTE
      byteCount += 1
    }
    return byteCount
  }

  fun write(
    value: Int,
    output: ByteArrayOutputStream,
  ) {
    require(value >= 0) { "VarInt value must be non-negative: $value" }

    var remaining: Int = value
    while (remaining > PAYLOAD_MASK) {
      output.write((remaining and PAYLOAD_MASK) or CONTINUATION_BIT)
      remaining = remaining ushr BITS_PER_BYTE
    }
    output.write(remaining)
  }

  /** 잘렸거나, 너무 길거나, 최소 길이가 아니면 null */
  fun read(
    bytes: ByteArray,
    offset: Int,
  ): Decoded? {
    var value = 0
    var byteCount = 0

    while (byteCount < MAX_ENCODED_BYTES) {
      val index: Int = offset + byteCount
      if (index >= bytes.size) return null

      val current: Int = bytes[index].toInt() and 0xFF
      value = value or ((current and PAYLOAD_MASK) shl (BITS_PER_BYTE * byteCount))
      byteCount += 1

      if (current and CONTINUATION_BIT == 0) {
        val isNonMinimal: Boolean = byteCount > 1 && current == 0
        return when {
          isNonMinimal -> null
          else -> Decoded(value = value, byteCount = byteCount)
        }
      }
    }
    return null
  }
}
