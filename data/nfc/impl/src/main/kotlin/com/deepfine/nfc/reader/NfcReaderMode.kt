package com.deepfine.nfc.reader

import android.app.Activity
import android.app.Application
import android.content.Context
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import com.deepfine.nfc.model.NfcTagReadDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 화면이 포그라운드일 때만 Reader Mode를 켠다. Application에서 [Application.registerActivityLifecycleCallbacks]로 등록한다.
 * Reader Mode가 켜져 있는 동안 시스템 NDEF 디스패치(다른 앱 실행)는 일어나지 않는다.
 */
@Singleton
class NfcReaderMode @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val tagReader: NfcTagReader,
) : Application.ActivityLifecycleCallbacks {
  private val mutableTagReads = MutableSharedFlow<NfcTagReadDto>(
    extraBufferCapacity = TAG_READ_BUFFER_CAPACITY,
    onBufferOverflow = BufferOverflow.DROP_OLDEST,
  )
  internal val tagReads: Flow<NfcTagReadDto> = mutableTagReads.asSharedFlow()

  internal val adapter: NfcAdapter?
    get() = NfcAdapter.getDefaultAdapter(context)

  /** 쓰기에 쓰는 마지막 태그. Tag 객체는 태그가 필드 안에 있는 동안만 I/O가 가능하다. */
  @Volatile
  private var latestTag: Tag? = null

  // 콜백은 바인더 스레드에서 호출되므로 블로킹 태그 I/O를 여기서 바로 수행한다.
  private val readerCallback = NfcAdapter.ReaderCallback { tag: Tag ->
    latestTag = tag
    mutableTagReads.tryEmit(tagReader.read(tag))
  }

  /** 마지막으로 태깅된 태그가 [uid]와 같을 때만 반환한다. 다른 태그에 잘못 쓰지 않기 위함이다. */
  internal fun findTag(uid: ByteArray): Tag? = latestTag?.takeIf { tag -> tag.id.contentEquals(uid) }

  override fun onActivityResumed(activity: Activity) {
    val options = Bundle().apply {
      putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, PRESENCE_CHECK_DELAY_MILLIS)
    }
    adapter?.enableReaderMode(activity, readerCallback, NfcAdapter.FLAG_READER_NFC_A, options)
  }

  override fun onActivityPaused(activity: Activity) {
    adapter?.disableReaderMode(activity)
    latestTag = null
  }

  override fun onActivityCreated(
    activity: Activity,
    savedInstanceState: Bundle?,
  ) = Unit

  override fun onActivityStarted(activity: Activity) = Unit

  override fun onActivityStopped(activity: Activity) = Unit

  override fun onActivitySaveInstanceState(
    activity: Activity,
    outState: Bundle,
  ) = Unit

  override fun onActivityDestroyed(activity: Activity) = Unit

  private companion object {
    const val PRESENCE_CHECK_DELAY_MILLIS: Int = 250
    const val TAG_READ_BUFFER_CAPACITY: Int = 1
  }
}
