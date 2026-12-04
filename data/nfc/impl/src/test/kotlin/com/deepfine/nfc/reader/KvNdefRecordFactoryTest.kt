package com.deepfine.nfc.reader

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import com.deepfine.domain.kv.KvSizeCalculator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KvNdefRecordFactoryTest {
  @Test
  fun `NDEF 메시지 크기 계산은 Android NdefMessage 직렬화 크기와 같다`() {
    listOf(0, 1, 90, 255, 256, 860).forEach { payloadSize ->
      val message: NdefMessage = KvNdefRecordFactory.createMessage(ByteArray(payloadSize))

      assertEquals("payload $payloadSize", message.toByteArray().size, message.byteArrayLength)
      assertEquals("payload $payloadSize", KvSizeCalculator.ndefMessageSize(payloadSize), message.byteArrayLength)
    }
  }

  @Test
  fun `단일 External 레코드 df_kv로 기록한다`() {
    val payload: ByteArray = byteArrayOf(0x01)
    val records: Array<NdefRecord> = KvNdefRecordFactory.createMessage(payload).records

    assertEquals(1, records.size)
    assertEquals(NdefRecord.TNF_EXTERNAL_TYPE, records.single().tnf)
    assertArrayEquals("df:kv".encodeToByteArray(), records.single().type)
    assertArrayEquals(payload, records.single().payload)
  }
}
