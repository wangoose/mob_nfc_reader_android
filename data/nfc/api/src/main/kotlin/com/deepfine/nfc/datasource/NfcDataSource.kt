package com.deepfine.nfc.datasource

import com.deepfine.nfc.model.NfcAvailabilityDto
import com.deepfine.nfc.model.NfcTagReadDto
import kotlinx.coroutines.flow.Flow

interface NfcDataSource {
  val tagReads: Flow<NfcTagReadDto>

  fun availability(): NfcAvailabilityDto
}
