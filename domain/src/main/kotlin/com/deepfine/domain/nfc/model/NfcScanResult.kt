package com.deepfine.domain.nfc.model

sealed interface NfcScanResult {
  data class Scanned(val tag: NfcTag) : NfcScanResult

  data class Failed(
    val uid: String,
    val reason: NfcScanFailure,
  ) : NfcScanResult
}

enum class NfcScanFailure {
  TAG_LOST,
  IO_ERROR,
}
