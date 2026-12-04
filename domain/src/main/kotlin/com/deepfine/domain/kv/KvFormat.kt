package com.deepfine.domain.kv

object KvFormat {
  const val VERSION: Int = 1
  const val MAX_ITEM_COUNT: Int = 10
  const val MAX_KEY_LENGTH: Int = 10

  const val NDEF_EXTERNAL_DOMAIN: String = "df"
  const val NDEF_EXTERNAL_TYPE: String = "kv"

  /** NdefRecord.createExternal(domain, type, ...)이 레코드 타입으로 기록하는 값 */
  const val NDEF_RECORD_TYPE: String = "$NDEF_EXTERNAL_DOMAIN:$NDEF_EXTERNAL_TYPE"
}
