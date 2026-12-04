package com.deepfine.nfc.datasource

import com.deepfine.nfc.model.NfcAvailabilityDto
import com.deepfine.nfc.model.NfcTagReadDto
import com.deepfine.nfc.model.NfcWriteResultDto
import kotlinx.coroutines.flow.Flow

interface NfcDataSource {
  val tagReads: Flow<NfcTagReadDto>

  fun availability(): NfcAvailabilityDto

  /**
   * 마지막으로 태깅된 태그의 NDEF 메시지를 `df:kv` 단일 레코드로 교체하고 다시 읽어 확인한다.
   * @param uid 마지막으로 태깅된 태그와 다르면 [NfcWriteResultDto.TAG_LOST]
   */
  suspend fun writeKvPayload(
    uid: ByteArray,
    payload: ByteArray,
  ): NfcWriteResultDto
}
