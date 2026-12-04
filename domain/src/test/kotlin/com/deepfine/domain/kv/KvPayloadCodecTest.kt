package com.deepfine.domain.kv

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class KvPayloadCodecTest :
  FunSpec({
    val sampleItems: List<KvItem> = listOf(
      KvItem(key = "id", value = "70034555-72b9-4b8e-9759-85f659112127"),
      KvItem(key = "last", value = "1796363472"),
      KvItem(key = "check", value = "Y"),
      KvItem(key = "memo", value = "특이사항 없음"),
    )

    fun roundTrip(items: List<KvItem>): KvDecodeResult = KvPayloadCodec.decode(KvPayloadCodec.encode(items))

    fun bytes(vararg values: Int): ByteArray = ByteArray(values.size) { index -> values[index].toByte() }

    context("encode") {
      test("요구사항 예시 데이터는 90B이며 정해진 바이트 배열로 기록된다") {
        val payload: ByteArray = KvPayloadCodec.encode(sampleItems)

        payload.size shouldBe 90
        payload.copyOfRange(0, 4).toList() shouldBe bytes(0x01, 0x02, 'i'.code, 'd'.code).toList()
        payload[4] shouldBe 36.toByte()
      }

      test("빈 목록은 버전 바이트만 기록한다") {
        KvPayloadCodec.encode(emptyList()).toList() shouldBe bytes(0x01).toList()
      }

      test("Key 규칙 위반이나 항목 수 초과는 기록하지 않는다") {
        shouldThrow<IllegalArgumentException> { KvPayloadCodec.encode(listOf(KvItem(key = "", value = "v"))) }
        shouldThrow<IllegalArgumentException> { KvPayloadCodec.encode(listOf(KvItem(key = "a", value = "1"), KvItem(key = "a", value = "2"))) }
        shouldThrow<IllegalArgumentException> { KvPayloadCodec.encode(List(11) { index -> KvItem(key = "k$index", value = "") }) }
      }
    }

    context("round trip") {
      withData(
        nameFn = { items -> items.joinToString { it.key }.ifEmpty { "empty" } },
        sampleItems,
        listOf(KvItem(key = "memo", value = "첫 줄\r\n둘째 줄\n\t탭 👨‍👩‍👧 😀")),
        listOf(KvItem(key = "url", value = "https://example.com/a?b=1;c=2:d")),
        listOf(KvItem(key = "empty", value = "")),
        listOf(KvItem(key = "ID", value = "upper"), KvItem(key = "id", value = "lower")),
        List(10) { index -> KvItem(key = "key_$index-", value = "값$index") },
      ) { items ->
        roundTrip(items) shouldBe KvDecodeResult.Success(items)
      }

      withData(
        nameFn = { length -> "value $length bytes" },
        0,
        127,
        128,
        255,
        256,
        16_383,
        16_384,
      ) { length ->
        val items: List<KvItem> = listOf(KvItem(key = "memo", value = "a".repeat(length)))

        roundTrip(items) shouldBe KvDecodeResult.Success(items)
      }
    }

    context("decode") {
      test("빈 payload는 손상으로 판단한다") {
        KvPayloadCodec.decode(ByteArray(0)) shouldBe KvDecodeResult.Malformed(KvMalformedReason.EMPTY_PAYLOAD)
      }

      test("알 수 없는 버전은 해석하지 않는다") {
        KvPayloadCodec.decode(bytes(0x02, 0x01, 'a'.code, 0x00)) shouldBe KvDecodeResult.UnsupportedVersion(2)
        KvPayloadCodec.decode(bytes(0x00)) shouldBe KvDecodeResult.UnsupportedVersion(0)
      }

      withData(
        nameFn = { (name, _, _) -> name },
        Triple("Key 길이 0", bytes(0x01, 0x00, 0x00), KvMalformedReason.INVALID_KEY_LENGTH),
        Triple("Key 길이 11", bytes(0x01, 0x0B) + ByteArray(11) { 'a'.code.toByte() } + bytes(0x00), KvMalformedReason.INVALID_KEY_LENGTH),
        Triple("Key가 잘림", bytes(0x01, 0x03, 'a'.code), KvMalformedReason.TRUNCATED),
        Triple("ValueLen 없음", bytes(0x01, 0x01, 'a'.code), KvMalformedReason.INVALID_VALUE_LENGTH),
        Triple("최소 길이가 아닌 VarInt", bytes(0x01, 0x01, 'a'.code, 0x80, 0x00), KvMalformedReason.INVALID_VALUE_LENGTH),
        Triple("5바이트 VarInt", bytes(0x01, 0x01, 'a'.code, 0x80, 0x80, 0x80, 0x80, 0x01), KvMalformedReason.INVALID_VALUE_LENGTH),
        Triple("Value가 잘림", bytes(0x01, 0x01, 'a'.code, 0x05, 'x'.code), KvMalformedReason.TRUNCATED),
        Triple("잘못된 UTF-8 Value", bytes(0x01, 0x01, 'a'.code, 0x02, 0xC3, 0x28), KvMalformedReason.INVALID_UTF8),
        Triple("허용되지 않는 Key 문자", bytes(0x01, 0x02, 'a'.code, ' '.code, 0x00), KvMalformedReason.INVALID_KEY),
        Triple("UTF-8이 아닌 Key", bytes(0x01, 0x01, 0xFF, 0x00), KvMalformedReason.INVALID_KEY),
        Triple("중복 Key", bytes(0x01, 0x01, 'a'.code, 0x00, 0x01, 'a'.code, 0x00), KvMalformedReason.DUPLICATE_KEY),
        Triple("끝에 남는 바이트", bytes(0x01, 0x01, 'a'.code, 0x00, 0x05), KvMalformedReason.TRUNCATED),
      ) { (_, payload, reason) ->
        KvPayloadCodec.decode(payload) shouldBe KvDecodeResult.Malformed(reason)
      }

      test("항목이 10개를 넘으면 손상으로 판단한다") {
        val elevenItems: ByteArray = (0 until 11).fold(bytes(0x01)) { payload, index ->
          payload + bytes(0x02, 'k'.code, '0'.code + index, 0x00)
        }

        KvPayloadCodec.decode(elevenItems) shouldBe KvDecodeResult.Malformed(KvMalformedReason.TOO_MANY_ITEMS)
      }
    }
  })
