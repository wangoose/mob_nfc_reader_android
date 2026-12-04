package com.deepfine.data.mapper

import com.deepfine.domain.nfc.model.NfcTagType
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class NfcTagMapperTest :
  FunSpec({
    fun getVersion(storageSize: Int): ByteArray = byteArrayOf(0x00, 0x04, 0x04, 0x02, 0x01, 0x00, storageSize.toByte(), 0x03)

    context("GET_VERSION 응답으로 태그 종류를 판별한다") {
      withData(
        nameFn = { (_, type) -> type.name },
        getVersion(0x0F) to NfcTagType.NTAG213,
        getVersion(0x11) to NfcTagType.NTAG215,
        getVersion(0x13) to NfcTagType.NTAG216,
      ) { (response, type) ->
        NfcTagMapper.toTagType(response) shouldBe type
      }
    }

    test("응답이 없거나 NXP NTAG가 아니면 알 수 없는 태그다") {
      NfcTagMapper.toTagType(null) shouldBe NfcTagType.UNKNOWN
      NfcTagMapper.toTagType(byteArrayOf(0x00)) shouldBe NfcTagType.UNKNOWN
      NfcTagMapper.toTagType(byteArrayOf(0x00, 0x04, 0x03, 0x01, 0x01, 0x00, 0x0F, 0x03)) shouldBe NfcTagType.UNKNOWN
      NfcTagMapper.toTagType(getVersion(0x0E)) shouldBe NfcTagType.UNKNOWN
    }

    test("UID는 콜론으로 구분한 대문자 HEX로 표시한다") {
      NfcTagMapper.formatUid(byteArrayOf(0x04, 0xA1.toByte(), 0x0F)) shouldBe "04:A1:0F"
    }

    test("표시용 UID를 원래 바이트로 되돌린다") {
      val uid: ByteArray = byteArrayOf(0x04, 0xA1.toByte(), 0x0F, 0xFF.toByte(), 0x00)

      NfcTagMapper.parseUid(NfcTagMapper.formatUid(uid)) shouldBe uid
    }
  })
