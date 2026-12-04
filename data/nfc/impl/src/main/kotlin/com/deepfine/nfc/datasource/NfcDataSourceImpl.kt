package com.deepfine.nfc.datasource

import com.deepfine.nfc.model.NfcAvailabilityDto
import com.deepfine.nfc.model.NfcTagReadDto
import com.deepfine.nfc.reader.NfcReaderMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NfcDataSourceImpl @Inject constructor(
  private val readerMode: NfcReaderMode,
) : NfcDataSource {
  override val tagReads: Flow<NfcTagReadDto> = readerMode.tagReads

  override fun availability(): NfcAvailabilityDto {
    val adapter = readerMode.adapter

    return when {
      adapter == null -> NfcAvailabilityDto.UNSUPPORTED
      !adapter.isEnabled -> NfcAvailabilityDto.DISABLED
      else -> NfcAvailabilityDto.ENABLED
    }
  }
}
