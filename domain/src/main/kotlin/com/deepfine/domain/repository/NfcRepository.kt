package com.deepfine.domain.repository

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcWriteResult
import kotlinx.coroutines.flow.Flow

interface NfcRepository {
  /** 화면이 활성 상태일 때 태깅된 태그의 읽기 결과 */
  val scanResults: Flow<NfcScanResult>

  fun availability(): NfcAvailability

  /**
   * 마지막으로 태깅된 태그에 [items]를 `df:kv` 단일 레코드 메시지로 기록한다. 기존 메시지는 전체 교체된다.
   * 쓰기 허용 여부는 호출 전에 [com.deepfine.domain.nfc.KvWritePolicy]로 판단한다.
   * @param uid 기록할 태그의 UID. 마지막으로 태깅된 태그와 다르면 [NfcWriteResult.TAG_LOST]
   */
  suspend fun writeKv(
    uid: String,
    items: List<KvItem>,
  ): NfcWriteResult
}
