package com.deepfine.editor.contract

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.deepfine.domain.kv.KvFormat
import com.deepfine.domain.kv.KvKeyError
import com.deepfine.domain.kv.KvSizeCalculator
import com.deepfine.domain.kv.KvWriteBlockReason
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcTagType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

@Stable
data class EditorState(
  val availability: NfcAvailability = NfcAvailability.ENABLED,
  val mode: EditorMode = EditorMode.EDITING,
  val tag: EditorTagUiModel? = null,
  val items: ImmutableList<EditorItemUiModel> = persistentListOf(),
  val usedBytes: Int = KvSizeCalculator.ndefMessageSize(emptyList()),
  val maxBytes: Int? = null,
  val writeBlockReasons: ImmutableSet<KvWriteBlockReason> = persistentSetOf(),
) {
  val remainingBytes: Int?
    get() = maxBytes?.minus(usedBytes)

  val canAddItem: Boolean
    get() = items.size < KvFormat.MAX_ITEM_COUNT
}

enum class EditorMode {
  EDITING,
  WAITING_FOR_READ,
}

/**
 * @property isMaxSizeEstimated 포맷 전 태그처럼 실제 최대 용량을 조회할 수 없어 태그 종류 기준 예상값을 쓰는 경우
 */
@Immutable
data class EditorTagUiModel(
  val uid: String,
  val type: NfcTagType,
  val isWritable: Boolean,
  val status: EditorTagStatus,
  val isMaxSizeEstimated: Boolean,
)

enum class EditorTagStatus {
  EMPTY,
  UNFORMATTED,
  KV_DATA,
  FOREIGN_DATA,
  UNREADABLE,
  PROTECTED_DATA,
  NOT_SUPPORTED,
}

@Immutable
data class EditorItemUiModel(
  val id: Long,
  val key: String,
  val value: String,
  val keyError: KvKeyError? = null,
  val valueBytes: Int = 0,
)
