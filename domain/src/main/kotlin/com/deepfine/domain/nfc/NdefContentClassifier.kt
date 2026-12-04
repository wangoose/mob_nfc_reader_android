package com.deepfine.domain.nfc

import com.deepfine.domain.kv.KvDecodeResult
import com.deepfine.domain.kv.KvFormat
import com.deepfine.domain.kv.KvPayloadCodec
import com.deepfine.domain.nfc.model.NdefRecordData
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.ProtectedKvReason

object NdefContentClassifier {
  /** @param records null이면 NDEF 메시지가 없는 빈 태그 */
  fun classify(records: List<NdefRecordData>?): NfcTagContent {
    if (records.isNullOrEmpty() || records.all { it.tnf == NdefRecordData.TNF_EMPTY }) return NfcTagContent.Empty

    val kvRecords: List<NdefRecordData> = records.filter { isKvRecord(it) }

    return when (kvRecords.size) {
      0 -> NfcTagContent.Foreign(recordCount = records.size, kvItems = null)
      1 -> classifyKvRecord(kvRecord = kvRecords.single(), totalRecordCount = records.size)
      else -> NfcTagContent.ProtectedKv(ProtectedKvReason.MultipleRecords)
    }
  }

  private fun classifyKvRecord(
    kvRecord: NdefRecordData,
    totalRecordCount: Int,
  ): NfcTagContent = when (val decoded: KvDecodeResult = KvPayloadCodec.decode(kvRecord.payload)) {
    is KvDecodeResult.Success -> when (totalRecordCount) {
      1 -> NfcTagContent.Kv(decoded.items)
      else -> NfcTagContent.Foreign(recordCount = totalRecordCount, kvItems = decoded.items)
    }

    is KvDecodeResult.UnsupportedVersion -> NfcTagContent.ProtectedKv(ProtectedKvReason.UnsupportedVersion(decoded.version))

    is KvDecodeResult.Malformed -> NfcTagContent.ProtectedKv(ProtectedKvReason.Malformed(decoded.reason))
  }

  // NFC Forum External Type 이름은 대소문자를 구분하지 않는다.
  private fun isKvRecord(record: NdefRecordData): Boolean = record.tnf == NdefRecordData.TNF_EXTERNAL_TYPE &&
    record.type.decodeToString().equals(KvFormat.NDEF_RECORD_TYPE, ignoreCase = true)
}
