package com.deepfine.domain.nfc.model

/** 쓰기 대상 선택. 같은 태그 갱신은 읽은 태그와 UID가 같아야 한다. */
sealed interface KvWriteTarget {
  data class SameTag(val uid: String) : KvWriteTarget

  data object NewTag : KvWriteTarget
}

sealed interface KvWriteDecision {
  data object Allowed : KvWriteDecision

  /** 사용자의 명시적 동의가 있어야 쓸 수 있다. 동의 후에는 같은 UID의 태그를 다시 대야 한다. */
  data class ConfirmRequired(val reason: KvWriteConfirmReason) : KvWriteDecision

  /** 동의로도 쓸 수 없다. */
  data class Blocked(val reason: KvWriteDenyReason) : KvWriteDecision
}

sealed interface KvWriteConfirmReason {
  /** 지원하지 않는 레코드가 포함되어 있어 기존 메시지 전체가 삭제된다. */
  data class ReplaceForeign(val recordCount: Int) : KvWriteConfirmReason

  /** 해석할 수 없는 NDEF 메시지가 삭제된다. */
  data object ReplaceUnreadable : KvWriteConfirmReason

  /** 새 태그에 쓰기로 이 앱의 기존 항목을 교체한다. */
  data class ReplaceExistingKv(val itemCount: Int) : KvWriteConfirmReason
}

enum class KvWriteDenyReason {
  UID_MISMATCH,
  NOT_SUPPORTED,
  READ_ONLY,
  PROTECTED_DATA,
  TOO_MANY_ITEMS,
  INVALID_KEY,
  CAPACITY_EXCEEDED,
}
