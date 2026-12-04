package com.deepfine.domain.nfc

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvMalformedReason
import com.deepfine.domain.nfc.model.KvWriteConfirmReason
import com.deepfine.domain.nfc.model.KvWriteDecision
import com.deepfine.domain.nfc.model.KvWriteDenyReason
import com.deepfine.domain.nfc.model.KvWriteTarget
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState
import com.deepfine.domain.nfc.model.NfcTagType
import com.deepfine.domain.nfc.model.ProtectedKvReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class KvWritePolicyTest :
  FunSpec({
    val uid = "04:A1"
    val otherUid = "04:B2"
    val items: List<KvItem> = listOf(KvItem(key = "memo", value = "특이사항 없음"))
    val newTag: KvWriteTarget = KvWriteTarget.NewTag
    val sameTag: KvWriteTarget = KvWriteTarget.SameTag(uid)

    fun formatted(
      content: NfcTagContent,
      maxSize: Int = 142,
      isWritable: Boolean = true,
      tagUid: String = uid,
    ): NfcTag = NfcTag(
      uid = tagUid,
      type = NfcTagType.NTAG213,
      ndef = NfcTagNdefState.Formatted(maxSize = maxSize, isWritable = isWritable, content = content),
    )

    context("내용별 판단 (새 태그에 쓰기)") {
      withData(
        nameFn = { (name, _, _) -> name },
        Triple("빈 태그는 허용", formatted(NfcTagContent.Empty), KvWriteDecision.Allowed),
        Triple("항목이 없는 앱 데이터는 허용", formatted(NfcTagContent.Kv(emptyList())), KvWriteDecision.Allowed),
        Triple(
          "기존 앱 데이터는 교체 확인",
          formatted(NfcTagContent.Kv(items)),
          KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceExistingKv(1)),
        ),
        Triple(
          "다른 레코드 포함 시 전체 교체 동의",
          formatted(NfcTagContent.Foreign(recordCount = 2, kvItems = items)),
          KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceForeign(2)),
        ),
        Triple(
          "해석 불가 메시지는 전체 교체 동의",
          formatted(NfcTagContent.Unreadable),
          KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceUnreadable),
        ),
        Triple(
          "미지원 버전 앱 데이터는 차단",
          formatted(NfcTagContent.ProtectedKv(ProtectedKvReason.UnsupportedVersion(2))),
          KvWriteDecision.Blocked(KvWriteDenyReason.PROTECTED_DATA),
        ),
        Triple(
          "손상된 앱 데이터는 차단",
          formatted(NfcTagContent.ProtectedKv(ProtectedKvReason.Malformed(KvMalformedReason.TRUNCATED))),
          KvWriteDecision.Blocked(KvWriteDenyReason.PROTECTED_DATA),
        ),
        Triple("읽기 전용 태그는 차단", formatted(NfcTagContent.Empty, isWritable = false), KvWriteDecision.Blocked(KvWriteDenyReason.READ_ONLY)),
        Triple("용량 초과는 차단", formatted(NfcTagContent.Empty, maxSize = 10), KvWriteDecision.Blocked(KvWriteDenyReason.CAPACITY_EXCEEDED)),
        Triple(
          "NDEF 미지원 태그는 차단",
          NfcTag(uid = uid, type = NfcTagType.UNKNOWN, ndef = NfcTagNdefState.NotSupported),
          KvWriteDecision.Blocked(KvWriteDenyReason.NOT_SUPPORTED),
        ),
        Triple(
          "포맷 전 태그는 허용",
          NfcTag(uid = uid, type = NfcTagType.NTAG213, ndef = NfcTagNdefState.Unformatted),
          KvWriteDecision.Allowed,
        ),
      ) { (_, tag, expected) ->
        KvWritePolicy.evaluate(tag = tag, items = items, target = newTag) shouldBe expected
      }
    }

    test("같은 태그 갱신은 기존 앱 데이터를 확인 없이 교체한다") {
      KvWritePolicy.evaluate(formatted(NfcTagContent.Kv(items)), items, sameTag) shouldBe KvWriteDecision.Allowed
    }

    test("같은 태그 갱신은 UID가 다르면 차단한다") {
      KvWritePolicy.evaluate(formatted(NfcTagContent.Empty, tagUid = otherUid), items, sameTag) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.UID_MISMATCH)
    }

    test("같은 태그 갱신이어도 다른 레코드가 있으면 동의가 필요하다") {
      KvWritePolicy.evaluate(formatted(NfcTagContent.Unreadable), items, sameTag) shouldBe
        KvWriteDecision.ConfirmRequired(KvWriteConfirmReason.ReplaceUnreadable)
    }

    test("동의한 UID의 태그는 확인 없이 허용하고, 다른 UID는 차단한다") {
      val foreign: NfcTagContent = NfcTagContent.Foreign(recordCount = 1, kvItems = null)

      KvWritePolicy.evaluate(formatted(foreign), items, newTag, consentedUid = uid) shouldBe KvWriteDecision.Allowed
      KvWritePolicy.evaluate(formatted(foreign, tagUid = otherUid), items, newTag, consentedUid = uid) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.UID_MISMATCH)
    }

    test("동의했어도 보호 대상 데이터와 용량 초과는 차단한다") {
      val protectedKv: NfcTagContent = NfcTagContent.ProtectedKv(ProtectedKvReason.MultipleRecords)

      KvWritePolicy.evaluate(formatted(protectedKv), items, newTag, consentedUid = uid) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.PROTECTED_DATA)
      KvWritePolicy.evaluate(formatted(NfcTagContent.Unreadable, maxSize = 10), items, newTag, consentedUid = uid) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.CAPACITY_EXCEEDED)
    }

    test("Key 오류와 항목 수 초과는 태그 내용과 관계없이 차단한다") {
      val invalidKey: List<KvItem> = listOf(KvItem(key = "", value = "a"))
      val tooMany: List<KvItem> = (0..10).map { index -> KvItem(key = "k$index", value = "") }

      KvWritePolicy.evaluate(formatted(NfcTagContent.Empty, maxSize = 868), invalidKey, newTag) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.INVALID_KEY)
      KvWritePolicy.evaluate(formatted(NfcTagContent.Empty, maxSize = 868), tooMany, newTag) shouldBe
        KvWriteDecision.Blocked(KvWriteDenyReason.TOO_MANY_ITEMS)
    }
  })
