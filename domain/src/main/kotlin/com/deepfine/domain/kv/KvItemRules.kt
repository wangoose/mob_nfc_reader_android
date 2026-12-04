package com.deepfine.domain.kv

object KvItemRules {
  private val KEY_PATTERN: Regex = Regex("[A-Za-z0-9_-]+")

  /** 항목별 Key 오류. 중복 판단은 대소문자를 구분한다. */
  fun keyErrors(items: List<KvItem>): List<KvKeyError?> {
    val keyCounts: Map<String, Int> = items.groupingBy { it.key }.eachCount()

    return items.map { item ->
      keyError(
        key = item.key,
        isDuplicate = (keyCounts[item.key] ?: 0) > 1,
      )
    }
  }

  fun isWritable(items: List<KvItem>): Boolean = items.size <= KvFormat.MAX_ITEM_COUNT && keyErrors(items).all { it == null }

  private fun keyError(
    key: String,
    isDuplicate: Boolean,
  ): KvKeyError? = when {
    key.isEmpty() -> KvKeyError.EMPTY
    key.length > KvFormat.MAX_KEY_LENGTH -> KvKeyError.TOO_LONG
    !KEY_PATTERN.matches(key) -> KvKeyError.INVALID_CHARACTER
    isDuplicate -> KvKeyError.DUPLICATE
    else -> null
  }
}
