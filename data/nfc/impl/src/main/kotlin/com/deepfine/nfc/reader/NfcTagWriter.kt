package com.deepfine.nfc.reader

import android.nfc.FormatException
import android.nfc.NdefMessage
import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import com.deepfine.nfc.model.NfcWriteResultDto
import java.io.IOException
import javax.inject.Inject

/** 태그 I/O는 블로킹이므로 메인 스레드가 아닌 곳에서 호출한다. */
class NfcTagWriter @Inject constructor() {
  fun write(
    tag: Tag,
    payload: ByteArray,
  ): NfcWriteResultDto {
    val message: NdefMessage = KvNdefRecordFactory.createMessage(payload)
    val ndef: Ndef? = Ndef.get(tag)
    val formatable: NdefFormatable? = NdefFormatable.get(tag)

    return try {
      when {
        ndef != null -> writeNdef(ndef = ndef, message = message)
        formatable != null -> format(formatable = formatable, message = message)
        else -> NfcWriteResultDto.NOT_SUPPORTED
      }
    } catch (e: TagLostException) {
      NfcWriteResultDto.TAG_LOST
    } catch (e: SecurityException) {
      // 태그가 필드를 벗어난 뒤 Tag 객체를 재사용하면 발생한다.
      NfcWriteResultDto.TAG_LOST
    } catch (e: IOException) {
      NfcWriteResultDto.IO_ERROR
    } catch (e: FormatException) {
      NfcWriteResultDto.IO_ERROR
    }
  }

  private fun writeNdef(
    ndef: Ndef,
    message: NdefMessage,
  ): NfcWriteResultDto = ndef.use {
    ndef.connect()

    when {
      !ndef.isWritable -> {
        NfcWriteResultDto.READ_ONLY
      }

      message.byteArrayLength > ndef.maxSize -> {
        NfcWriteResultDto.CAPACITY_EXCEEDED
      }

      else -> {
        ndef.writeNdefMessage(message)
        verify(ndef = ndef, expected = message)
      }
    }
  }

  /** 기록은 원자적이지 않으므로(길이 0 기록 → 데이터 → 길이) 태그에서 다시 읽어 바이트 단위로 비교한다. */
  private fun verify(
    ndef: Ndef,
    expected: NdefMessage,
  ): NfcWriteResultDto {
    val actual: NdefMessage? = try {
      ndef.ndefMessage
    } catch (e: FormatException) {
      return NfcWriteResultDto.VERIFY_FAILED
    }

    return when (actual?.toByteArray()?.contentEquals(expected.toByteArray())) {
      true -> NfcWriteResultDto.VERIFIED
      else -> NfcWriteResultDto.VERIFY_FAILED
    }
  }

  /** 포맷 후에는 같은 Tag 객체에 Ndef 기술이 없어 바로 다시 읽을 수 없다. 재태깅으로 확인한다. */
  private fun format(
    formatable: NdefFormatable,
    message: NdefMessage,
  ): NfcWriteResultDto = formatable.use {
    formatable.connect()
    formatable.format(message)
    NfcWriteResultDto.FORMATTED_UNVERIFIED
  }
}
