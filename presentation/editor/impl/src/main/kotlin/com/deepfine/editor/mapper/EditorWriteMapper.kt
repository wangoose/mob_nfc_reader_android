package com.deepfine.editor.mapper

import com.deepfine.domain.nfc.model.KvWriteConfirmReason
import com.deepfine.domain.nfc.model.KvWriteDenyReason
import com.deepfine.domain.nfc.model.NfcWriteResult
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorWriteConfirmReason
import com.deepfine.editor.contract.EditorWriteConfirmation

internal fun KvWriteDenyReason.toMessage(): EditorMessage = when (this) {
  KvWriteDenyReason.UID_MISMATCH -> EditorMessage.WRITE_UID_MISMATCH
  KvWriteDenyReason.NOT_SUPPORTED -> EditorMessage.WRITE_NOT_SUPPORTED
  KvWriteDenyReason.READ_ONLY -> EditorMessage.WRITE_READ_ONLY
  KvWriteDenyReason.PROTECTED_DATA -> EditorMessage.WRITE_PROTECTED_DATA
  KvWriteDenyReason.TOO_MANY_ITEMS -> EditorMessage.WRITE_TOO_MANY_ITEMS
  KvWriteDenyReason.INVALID_KEY -> EditorMessage.WRITE_INVALID_KEY
  KvWriteDenyReason.CAPACITY_EXCEEDED -> EditorMessage.WRITE_CAPACITY_EXCEEDED
}

/** 기록 실패 결과를 안내 문구로 바꾼다. 성공 결과는 null */
internal fun NfcWriteResult.toFailureMessage(): EditorMessage? = when (this) {
  NfcWriteResult.VERIFIED,
  NfcWriteResult.FORMATTED_UNVERIFIED,
  -> null

  NfcWriteResult.VERIFY_FAILED -> EditorMessage.WRITE_VERIFY_FAILED

  NfcWriteResult.TAG_LOST -> EditorMessage.WRITE_TAG_LOST

  NfcWriteResult.READ_ONLY -> EditorMessage.WRITE_READ_ONLY

  NfcWriteResult.CAPACITY_EXCEEDED -> EditorMessage.WRITE_CAPACITY_EXCEEDED

  NfcWriteResult.NOT_SUPPORTED -> EditorMessage.WRITE_NOT_SUPPORTED

  NfcWriteResult.IO_ERROR -> EditorMessage.WRITE_IO_ERROR
}

internal fun KvWriteConfirmReason.toConfirmation(uid: String): EditorWriteConfirmation = when (this) {
  is KvWriteConfirmReason.ReplaceForeign -> EditorWriteConfirmation(
    uid = uid,
    reason = EditorWriteConfirmReason.REPLACE_FOREIGN,
    count = recordCount,
  )

  KvWriteConfirmReason.ReplaceUnreadable -> EditorWriteConfirmation(
    uid = uid,
    reason = EditorWriteConfirmReason.REPLACE_UNREADABLE,
    count = 0,
  )

  is KvWriteConfirmReason.ReplaceExistingKv -> EditorWriteConfirmation(
    uid = uid,
    reason = EditorWriteConfirmReason.REPLACE_EXISTING_KV,
    count = itemCount,
  )
}
