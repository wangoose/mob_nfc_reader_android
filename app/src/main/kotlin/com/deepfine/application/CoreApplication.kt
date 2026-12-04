package com.deepfine.application

import android.app.Application
import com.deepfine.nfc.reader.NfcReaderMode
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CoreApplication : Application() {
  @Inject
  lateinit var nfcReaderMode: NfcReaderMode

  override fun onCreate() {
    super.onCreate()

    registerActivityLifecycleCallbacks(nfcReaderMode)
  }
}
