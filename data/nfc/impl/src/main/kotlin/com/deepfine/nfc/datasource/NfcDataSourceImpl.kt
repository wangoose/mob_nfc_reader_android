package com.deepfine.nfc.datasource

import android.nfc.Tag
import com.deepfine.nfc.model.NfcAvailabilityDto
import com.deepfine.nfc.model.NfcTagReadDto
import com.deepfine.nfc.model.NfcWriteResultDto
import com.deepfine.nfc.reader.NfcReaderMode
import com.deepfine.nfc.reader.NfcTagWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class NfcDataSourceImpl @Inject constructor(
  private val readerMode: NfcReaderMode,
  private val tagWriter: NfcTagWriter,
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

  override suspend fun writeKvPayload(
    uid: ByteArray,
    payload: ByteArray,
  ): NfcWriteResultDto {
    val tag: Tag = readerMode.findTag(uid) ?: return NfcWriteResultDto.TAG_LOST

    return withContext(Dispatchers.IO) {
      tagWriter.write(tag = tag, payload = payload)
    }
  }
}
