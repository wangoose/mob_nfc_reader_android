package com.deepfine.nfc.reader

import android.nfc.FormatException
import android.nfc.NdefMessage
import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.nfc.tech.NfcA
import com.deepfine.domain.nfc.model.NdefRecordData
import com.deepfine.nfc.model.NdefReadDto
import com.deepfine.nfc.model.NfcReadFailureDto
import com.deepfine.nfc.model.NfcTagReadDto
import java.io.IOException
import javax.inject.Inject

/** 태그 I/O는 블로킹이므로 메인 스레드가 아닌 곳(Reader Mode 콜백)에서 호출한다. */
class NfcTagReader @Inject constructor() {
  fun read(tag: Tag): NfcTagReadDto {
    val uid: ByteArray = tag.id

    return try {
      // GET_VERSION 실패 시 일부 기기에서 태그 재활성화가 필요할 수 있어 NDEF를 먼저 읽는다.
      val ndef: NdefReadDto = readNdef(tag)
      NfcTagReadDto.Success(uid = uid, getVersionResponse = readVersion(tag), ndef = ndef)
    } catch (e: TagLostException) {
      NfcTagReadDto.Failure(uid = uid, reason = NfcReadFailureDto.TAG_LOST)
    } catch (e: SecurityException) {
      // 태그가 필드를 벗어난 뒤 Tag 객체를 재사용하면 발생한다.
      NfcTagReadDto.Failure(uid = uid, reason = NfcReadFailureDto.TAG_LOST)
    } catch (e: IOException) {
      NfcTagReadDto.Failure(uid = uid, reason = NfcReadFailureDto.IO_ERROR)
    }
  }

  private fun readNdef(tag: Tag): NdefReadDto {
    val ndef: Ndef? = Ndef.get(tag)

    return when {
      ndef != null -> readNdefMessage(ndef)
      tag.techList.contains(NdefFormatable::class.java.name) -> NdefReadDto.Formatable
      else -> NdefReadDto.Unsupported
    }
  }

  private fun readNdefMessage(ndef: Ndef): NdefReadDto = ndef.use {
    ndef.connect()

    val maxSize: Int = ndef.maxSize
    val isWritable: Boolean = ndef.isWritable
    val message: NdefMessage? = try {
      ndef.ndefMessage
    } catch (e: FormatException) {
      return NdefReadDto.Malformed(maxSize = maxSize, isWritable = isWritable)
    }

    NdefReadDto.Formatted(
      maxSize = maxSize,
      isWritable = isWritable,
      records = message?.records?.map { record ->
        NdefRecordData(tnf = record.tnf.toInt(), type = record.type, payload = record.payload)
      },
    )
  }

  private fun readVersion(tag: Tag): ByteArray? {
    val nfcA: NfcA = NfcA.get(tag) ?: return null

    return runCatching {
      nfcA.use {
        nfcA.connect()
        nfcA.transceive(GET_VERSION_COMMAND)
      }
    }.getOrNull()
  }

  private companion object {
    val GET_VERSION_COMMAND: ByteArray = byteArrayOf(0x60)
  }
}
