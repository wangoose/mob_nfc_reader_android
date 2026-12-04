package com.deepfine.domain.repository

import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcScanResult
import kotlinx.coroutines.flow.Flow

interface NfcRepository {
  /** 화면이 활성 상태일 때 태깅된 태그의 읽기 결과 */
  val scanResults: Flow<NfcScanResult>

  fun availability(): NfcAvailability
}
