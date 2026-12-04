package com.deepfine.nfc.reader

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import com.deepfine.domain.kv.KvFormat

internal object KvNdefRecordFactory {
  fun createMessage(payload: ByteArray): NdefMessage = NdefMessage(
    NdefRecord.createExternal(KvFormat.NDEF_EXTERNAL_DOMAIN, KvFormat.NDEF_EXTERNAL_TYPE, payload),
  )
}
