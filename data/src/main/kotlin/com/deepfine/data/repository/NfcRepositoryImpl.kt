package com.deepfine.data.repository

import com.deepfine.data.mapper.NfcTagMapper
import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvPayloadCodec
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcWriteResult
import com.deepfine.domain.repository.NfcRepository
import com.deepfine.nfc.datasource.NfcDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NfcRepositoryImpl @Inject constructor(
  private val nfcDataSource: NfcDataSource,
) : NfcRepository {
  override val scanResults: Flow<NfcScanResult> = nfcDataSource.tagReads.map(NfcTagMapper::toScanResult)

  override fun availability(): NfcAvailability = NfcTagMapper.toAvailability(nfcDataSource.availability())

  override suspend fun writeKv(
    uid: String,
    items: List<KvItem>,
  ): NfcWriteResult {
    val result = nfcDataSource.writeKvPayload(
      uid = NfcTagMapper.parseUid(uid),
      payload = KvPayloadCodec.encode(items),
    )

    return NfcTagMapper.toWriteResult(result)
  }
}
