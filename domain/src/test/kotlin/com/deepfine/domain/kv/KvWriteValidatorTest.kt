package com.deepfine.domain.kv

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

class KvWriteValidatorTest :
  FunSpec({
    val items: List<KvItem> = listOf(KvItem(key = "memo", value = "특이사항 없음"))
    val messageSize: Int = KvSizeCalculator.ndefMessageSize(items)

    test("최대 용량과 같으면 쓸 수 있고 1B라도 넘으면 막는다") {
      KvWriteValidator.blockReasons(items, maxNdefSize = messageSize).shouldBeEmpty()
      KvWriteValidator.blockReasons(items, maxNdefSize = messageSize - 1) shouldBe setOf(KvWriteBlockReason.CAPACITY_EXCEEDED)
    }

    test("최대 용량을 모르면 용량은 판단하지 않는다") {
      KvWriteValidator.blockReasons(items, maxNdefSize = null).shouldBeEmpty()
    }

    test("Key 오류와 항목 수 초과를 함께 알려준다") {
      val invalid: List<KvItem> = List(11) { KvItem(key = "dup", value = "") }

      KvWriteValidator.blockReasons(invalid, maxNdefSize = 1) shouldBe setOf(
        KvWriteBlockReason.TOO_MANY_ITEMS,
        KvWriteBlockReason.INVALID_KEY,
        KvWriteBlockReason.CAPACITY_EXCEEDED,
      )
    }
  })
