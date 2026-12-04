package com.deepfine.domain.nfc

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvWriteBlockReason
import com.deepfine.domain.kv.KvWriteValidator
import com.deepfine.domain.nfc.model.KvWriteConfirmReason
import com.deepfine.domain.nfc.model.KvWriteDecision
import com.deepfine.domain.nfc.model.KvWriteDenyReason
import com.deepfine.domain.nfc.model.KvWriteTarget
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState

/** 태깅된 태그에 편집 내용을 써도 되는지 판단한다. 태그 내용을 임의로 덮어쓰지 않는 것이 목적이다. */
object KvWritePolicy {
  /**
   * @param consentedUid 사용자가 내용 교체에 동의한 태그의 UID. 이 UID의 태그만 동의 없이 교체한다.
   */
  fun evaluate(
    tag: NfcTag,
    items: List<KvItem>,
    target: KvWriteTarget,
    consentedUid: String? = null,
  ): KvWriteDecision {
    val requiredUid: String? = consentedUid ?: (target as? KvWriteTarget.SameTag)?.uid
    if (requiredUid != null && requiredUid != tag.uid) return KvWriteDecision.Blocked(KvWriteDenyReason.UID_MISMATCH)

    val decision: KvWriteDecision = when (val ndef: NfcTagNdefState = tag.ndef) {
      NfcTagNdefState.NotSupported -> KvWriteDecision.Blocked(KvWriteDenyReason.NOT_SUPPORTED)
      NfcTagNdefState.Unformatted -> itemDecision(items = items, maxNdefSize = tag.type.estimatedMaxNdefSize)
      is NfcTagNdefState.Formatted -> formattedDecision(ndef = ndef, items = items, target = target)
    }

    return when {
      decision is KvWriteDecision.ConfirmRequired && consentedUid == tag.uid -> KvWriteDecision.Allowed
      else -> decision
    }
  }

  private fun formattedDecision(
    ndef: NfcTagNdefState.Formatted,
    items: List<KvItem>,
    target: KvWriteTarget,
  ): KvWriteDecision {
    if (!ndef.isWritable) return KvWriteDecision.Blocked(KvWriteDenyReason.READ_ONLY)

    val content: NfcTagContent = ndef.content
    if (content is NfcTagContent.ProtectedKv) return KvWriteDecision.Blocked(KvWriteDenyReason.PROTECTED_DATA)

    val itemDecision: KvWriteDecision = itemDecision(items = items, maxNdefSize = ndef.maxSize)
    if (itemDecision !is KvWriteDecision.Allowed) return itemDecision

    return when (content) {
      NfcTagContent.Empty -> KvWriteDecision.Allowed

      is NfcTagContent.Kv -> when {
        target is KvWriteTarget.NewTag && content.items.isNotEmpty() -> {
          KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceExistingKv(content.items.size))
        }

        else -> {
          KvWriteDecision.Allowed
        }
      }

      is NfcTagContent.Foreign -> KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceForeign(content.recordCount))

      NfcTagContent.Unreadable -> KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceUnreadable)

      is NfcTagContent.ProtectedKv -> KvWriteDecision.Blocked(KvWriteDenyReason.PROTECTED_DATA)
    }
  }

  /** @param maxNdefSize 알 수 없으면(종류를 모르는 포맷 전 태그) 용량 판단을 생략하고 기록 결과로 판단한다. */
  private fun itemDecision(
    items: List<KvItem>,
    maxNdefSize: Int?,
  ): KvWriteDecision {
    val reasons: Set<KvWriteBlockReason> = KvWriteValidator.blockReasons(items = items, maxNdefSize = maxNdefSize)

    return when {
      KvWriteBlockReason.TOO_MANY_ITEMS in reasons -> KvWriteDecision.Blocked(KvWriteDenyReason.TOO_MANY_ITEMS)
      KvWriteBlockReason.INVALID_KEY in reasons -> KvWriteDecision.Blocked(KvWriteDenyReason.INVALID_KEY)
      KvWriteBlockReason.CAPACITY_EXCEEDED in reasons -> KvWriteDecision.Blocked(KvWriteDenyReason.CAPACITY_EXCEEDED)
      else -> KvWriteDecision.Allowed
    }
  }
}
