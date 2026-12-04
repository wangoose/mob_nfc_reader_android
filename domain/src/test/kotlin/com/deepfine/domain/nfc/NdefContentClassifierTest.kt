package com.deepfine.domain.nfc

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvMalformedReason
import com.deepfine.domain.kv.KvPayloadCodec
import com.deepfine.domain.nfc.model.NdefRecordData
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.ProtectedKvReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NdefContentClassifierTest :
  FunSpec({
    val items: List<KvItem> = listOf(KvItem(key = "memo", value = "특이사항 없음"))

    fun kvRecord(
      payload: ByteArray = KvPayloadCodec.encode(items),
      type: String = "df:kv",
    ): NdefRecordData = NdefRecordData(tnf = NdefRecordData.TNF_EXTERNAL_TYPE, type = type.encodeToByteArray(), payload = payload)

    val uriRecord = NdefRecordData(tnf = 0x01, type = "U".encodeToByteArray(), payload = byteArrayOf(0x04) + "example.com".encodeToByteArray())
    val emptyRecord = NdefRecordData(tnf = NdefRecordData.TNF_EMPTY, type = ByteArray(0), payload = ByteArray(0))

    test("NDEF 메시지가 없거나 빈 레코드만 있으면 빈 태그다") {
      NdefContentClassifier.classify(null) shouldBe NfcTagContent.Empty
      NdefContentClassifier.classify(emptyList()) shouldBe NfcTagContent.Empty
      NdefContentClassifier.classify(listOf(emptyRecord)) shouldBe NfcTagContent.Empty
    }

    test("이 앱의 레코드만 있으면 편집 가능한 데이터다") {
      NdefContentClassifier.classify(listOf(kvRecord())) shouldBe NfcTagContent.Kv(items)
    }

    test("External Type 이름은 대소문자를 구분하지 않는다") {
      NdefContentClassifier.classify(listOf(kvRecord(type = "DF:KV"))) shouldBe NfcTagContent.Kv(items)
    }

    test("지원하지 않는 레코드가 하나라도 있으면 교체 동의가 필요하다") {
      NdefContentClassifier.classify(listOf(uriRecord)) shouldBe NfcTagContent.Foreign(recordCount = 1, kvItems = null)
      NdefContentClassifier.classify(listOf(kvRecord(), uriRecord)) shouldBe NfcTagContent.Foreign(recordCount = 2, kvItems = items)
      NdefContentClassifier.classify(listOf(kvRecord(type = "df:other"))) shouldBe NfcTagContent.Foreign(recordCount = 1, kvItems = null)
    }

    test("같은 레코드 타입이지만 해석할 수 없으면 쓰기를 금지한다") {
      NdefContentClassifier.classify(listOf(kvRecord(payload = byteArrayOf(0x02)))) shouldBe
        NfcTagContent.ProtectedKv(ProtectedKvReason.UnsupportedVersion(2))
      NdefContentClassifier.classify(listOf(kvRecord(payload = byteArrayOf(0x01, 0x05)), uriRecord)) shouldBe
        NfcTagContent.ProtectedKv(ProtectedKvReason.Malformed(KvMalformedReason.TRUNCATED))
      NdefContentClassifier.classify(listOf(kvRecord(), kvRecord())) shouldBe
        NfcTagContent.ProtectedKv(ProtectedKvReason.MultipleRecords)
    }
  })
