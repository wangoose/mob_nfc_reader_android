package com.deepfine.domain.kv

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KvItemRulesTest :
  FunSpec({
    test("Key 오류를 항목별로 반환한다") {
      val items: List<KvItem> = listOf(
        KvItem(key = "vali_KEY-1", value = ""),
        KvItem(key = "", value = ""),
        KvItem(key = "abcdefghijk", value = ""),
        KvItem(key = "한글", value = ""),
        KvItem(key = "a b", value = ""),
        KvItem(key = "dup", value = "1"),
        KvItem(key = "dup", value = "2"),
        KvItem(key = "DUP", value = "3"),
      )

      KvItemRules.keyErrors(items) shouldBe listOf(
        null,
        KvKeyError.EMPTY,
        KvKeyError.TOO_LONG,
        KvKeyError.INVALID_CHARACTER,
        KvKeyError.INVALID_CHARACTER,
        KvKeyError.DUPLICATE,
        KvKeyError.DUPLICATE,
        null,
      )
    }

    test("항목 수가 10개를 넘으면 쓸 수 없다") {
      KvItemRules.isWritable(List(10) { index -> KvItem(key = "k$index", value = "") }) shouldBe true
      KvItemRules.isWritable(List(11) { index -> KvItem(key = "k$index", value = "") }) shouldBe false
    }
  })
