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
  val writeSession: EditorWriteSession? = null,
) {
  val remainingBytes: Int?
    get() = maxBytes?.minus(usedBytes)

  val canAddItem: Boolean
    get() = items.size < KvFormat.MAX_ITEM_COUNT

  /** 같은 태그 갱신: 읽은 태그가 있고 현재 용량 기준으로 차단 사유가 없을 때 */
  val canWriteToSameTag: Boolean
    get() = availability == NfcAvailability.ENABLED && tag?.isWritable == true && writeBlockReasons.isEmpty()

  /** 새 태그에 쓰기: 대상 태그의 용량은 태깅 시 다시 판단하므로 용량 초과는 막지 않는다. */
  val canWriteToNewTag: Boolean
    get() = availability == NfcAvailability.ENABLED && (writeBlockReasons - KvWriteBlockReason.CAPACITY_EXCEEDED).isEmpty()
}

enum class EditorMode {
  EDITING,
  WAITING_FOR_READ,
  WAITING_FOR_WRITE,
  CONFIRMING_WRITE,
  WRITING,
  WAITING_FOR_VERIFY,
}

enum class EditorWriteTarget {
  SAME_TAG,
  NEW_TAG,
}

/**
 * 쓰기 요청부터 완료·취소까지의 진행 상태
 * @property sameTagUid 같은 태그 갱신일 때 읽은 태그의 UID
 * @property consentedUid 내용 교체에 동의했거나 기록을 시도한 태그의 UID. 이후 이 태그만 받는다.
 * @property verifyingUid 포맷과 함께 기록해 재태깅으로 확인할 태그의 UID
 * @property confirmation 사용자 동의가 필요한 내용
 * @property notice 대기 중 마지막 태깅의 문제(다른 UID, 차단 사유, 기록 실패 등)
 */
@Immutable
data class EditorWriteSession(
  val target: EditorWriteTarget,
  val sameTagUid: String? = null,
  val consentedUid: String? = null,
  val verifyingUid: String? = null,
  val confirmation: EditorWriteConfirmation? = null,
  val notice: EditorMessage? = null,
) {
  /** 다음 태깅에서 받을 태그의 UID. null이면 제한 없음 */
  val requiredUid: String?
    get() = verifyingUid ?: consentedUid ?: sameTagUid
}

/** @property count 교체될 레코드 수 또는 항목 수 */
@Immutable
data class EditorWriteConfirmation(
  val uid: String,
  val reason: EditorWriteConfirmReason,
  val count: Int,
)

enum class EditorWriteConfirmReason {
  REPLACE_FOREIGN,
  REPLACE_UNREADABLE,
  REPLACE_EXISTING_KV,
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
