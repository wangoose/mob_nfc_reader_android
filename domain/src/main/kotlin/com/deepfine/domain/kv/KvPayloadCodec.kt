package com.deepfine.domain.kv

import java.io.ByteArrayOutputStream

/**
 * NDEF payload 직렬화.
 *
 * ```
 * Version(1B) + { KeyLen(1B) | Key(ASCII) | ValueLen(VarInt) | Value(UTF-8) } * N
 * ```
 * 항목 수는 기록하지 않고 payload 끝까지 읽는다.
 */
object KvPayloadCodec {
  fun encode(items: List<KvItem>): ByteArray {
    require(KvItemRules.isWritable(items)) { "Items violate key or item count rules" }

    val output = ByteArrayOutputStream(KvSizeCalculator.payloadSize(items))
    output.write(KvFormat.VERSION)

    items.forEach { item ->
      val keyBytes: ByteArray = item.key.encodeToByteArray()
      val valueBytes: ByteArray = item.value.encodeToByteArray()

      output.write(keyBytes.size)
      output.write(keyBytes)
      VarInt.write(valueBytes.size, output)
      output.write(valueBytes)
    }

    return output.toByteArray()
  }

  fun decode(payload: ByteArray): KvDecodeResult {
    if (payload.isEmpty()) return KvDecodeResult.Malformed(KvMalformedReason.EMPTY_PAYLOAD)

    val version: Int = payload[0].toInt() and 0xFF
    return when (version) {
      KvFormat.VERSION -> decodeItems(payload)
      else -> KvDecodeResult.UnsupportedVersion(version)
    }
  }

  private fun decodeItems(payload: ByteArray): KvDecodeResult {
    val items = mutableListOf<KvItem>()
    var offset = 1

    while (offset < payload.size) {
      if (items.size == KvFormat.MAX_ITEM_COUNT) return malformed(KvMalformedReason.TOO_MANY_ITEMS)

      val keyLength: Int = payload[offset].toInt() and 0xFF
      offset += 1
      if (keyLength !in 1..KvFormat.MAX_KEY_LENGTH) return malformed(KvMalformedReason.INVALID_KEY_LENGTH)
      if (offset + keyLength > payload.size) return malformed(KvMalformedReason.TRUNCATED)

      val key: String = decodeUtf8(payload, offset, keyLength) ?: return malformed(KvMalformedReason.INVALID_KEY)
      offset += keyLength

      val valueLength: VarInt.Decoded = VarInt.read(payload, offset) ?: return malformed(KvMalformedReason.INVALID_VALUE_LENGTH)
      offset += valueLength.byteCount
      if (valueLength.value > payload.size - offset) return malformed(KvMalformedReason.TRUNCATED)

      val value: String = decodeUtf8(payload, offset, valueLength.value) ?: return malformed(KvMalformedReason.INVALID_UTF8)
      offset += valueLength.value

      items += KvItem(key = key, value = value)
    }

    return validateKeys(items)
  }

  private fun validateKeys(items: List<KvItem>): KvDecodeResult {
    val errors: List<KvKeyError> = KvItemRules.keyErrors(items).filterNotNull()

    return when {
      errors.isEmpty() -> KvDecodeResult.Success(items)
      errors.all { it == KvKeyError.DUPLICATE } -> malformed(KvMalformedReason.DUPLICATE_KEY)
      else -> malformed(KvMalformedReason.INVALID_KEY)
    }
  }

  private fun decodeUtf8(
    bytes: ByteArray,
    offset: Int,
    length: Int,
  ): String? = runCatching {
    bytes.decodeToString(
      startIndex = offset,
      endIndex = offset + length,
      throwOnInvalidSequence = true,
    )
  }.getOrNull()

  private fun malformed(reason: KvMalformedReason): KvDecodeResult = KvDecodeResult.Malformed(reason)
}
