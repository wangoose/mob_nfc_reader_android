package com.deepfine.domain.kv

import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class KvSizeCalculatorTest :
  FunSpec({
    val sampleItems: List<KvItem> = listOf(
      KvItem(key = "id", value = "70034555-72b9-4b8e-9759-85f659112127"),
      KvItem(key = "last", value = "1796363472"),
      KvItem(key = "check", value = "Y"),
      KvItem(key = "memo", value = "특이사항 없음"),
    )

    test("요구사항 예시는 payload 90B, NDEF 메시지 98B다") {
      KvSizeCalculator.payloadSize(sampleItems) shouldBe 90
      KvSizeCalculator.ndefMessageSize(sampleItems) shouldBe 98
    }

    context("payload 크기 계산은 실제 인코딩 결과와 같다") {
      withData(
        nameFn = { items -> items.joinToString { "${it.key}=${it.value.length}" }.ifEmpty { "empty" } },
        emptyList(),
        sampleItems,
        listOf(KvItem(key = "emoji", value = "👨‍👩‍👧😀")),
        listOf(KvItem(key = "a", value = "x".repeat(127))),
        listOf(KvItem(key = "a", value = "x".repeat(128))),
        listOf(KvItem(key = "a", value = "가".repeat(300))),
      ) { items ->
        KvSizeCalculator.payloadSize(items) shouldBe KvPayloadCodec.encode(items).size
      }
    }

    test("Key 규칙을 위반한 입력도 계산한다") {
      KvSizeCalculator.payloadSize(listOf(KvItem(key = "한글키", value = ""))) shouldBe 1 + 1 + 9 + 1 + 0
    }

    test("payload가 256B 이상이면 payload 길이 필드가 4B로 늘어난다") {
      KvSizeCalculator.ndefMessageSize(payloadSize = 255) shouldBe 3 + 5 + 255
      KvSizeCalculator.ndefMessageSize(payloadSize = 256) shouldBe 6 + 5 + 256
    }
  })
