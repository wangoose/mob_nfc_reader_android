package com.deepfine.domain.kv

enum class KvWriteBlockReason {
  TOO_MANY_ITEMS,
  INVALID_KEY,
  CAPACITY_EXCEEDED,
}

/** 입력은 막지 않고 쓰기만 막는다. 실제 쓰기 직전에는 대상 태그의 최대 용량으로 다시 판단한다. */
object KvWriteValidator {
  /** @param maxNdefSize 알 수 없으면 null(용량 판단 생략) */
  fun blockReasons(
    items: List<KvItem>,
    maxNdefSize: Int?,
  ): Set<KvWriteBlockReason> = buildSet {
    if (items.size > KvFormat.MAX_ITEM_COUNT) add(KvWriteBlockReason.TOO_MANY_ITEMS)
    if (KvItemRules.keyErrors(items).any { it != null }) add(KvWriteBlockReason.INVALID_KEY)
    if (maxNdefSize != null && KvSizeCalculator.ndefMessageSize(items) > maxNdefSize) add(KvWriteBlockReason.CAPACITY_EXCEEDED)
  }
}
