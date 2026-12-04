package com.deepfine.editor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvItemRules
import com.deepfine.domain.kv.KvSizeCalculator
import com.deepfine.domain.kv.KvWriteValidator
import com.deepfine.domain.nfc.KvWritePolicy
import com.deepfine.domain.nfc.model.KvWriteDecision
import com.deepfine.domain.nfc.model.KvWriteTarget
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState
import com.deepfine.domain.nfc.model.NfcWriteResult
import com.deepfine.domain.repository.NfcRepository
import com.deepfine.editor.contract.EditorIntent
import com.deepfine.editor.contract.EditorItemUiModel
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorMode
import com.deepfine.editor.contract.EditorSideEffect
import com.deepfine.editor.contract.EditorState
import com.deepfine.editor.contract.EditorWriteSession
import com.deepfine.editor.contract.EditorWriteTarget
import com.deepfine.editor.mapper.kvItems
import com.deepfine.editor.mapper.maxNdefSize
import com.deepfine.editor.mapper.toConfirmation
import com.deepfine.editor.mapper.toFailureMessage
import com.deepfine.editor.mapper.toMessage
import com.deepfine.editor.mapper.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
  private val nfcRepository: NfcRepository,
) : ViewModel() {
  private val _state = MutableStateFlow(EditorState())
  val state: StateFlow<EditorState>
    get() = _state.asStateFlow()

  private val _sideEffect = Channel<EditorSideEffect>(Channel.BUFFERED)
  val sideEffect: Flow<EditorSideEffect>
    get() = _sideEffect.receiveAsFlow()

  private var nextItemId: Long = 0L

  /** 마지막으로 읽거나 기록한 태그의 데이터. 편집 중 여부 판단에 쓴다. */
  private var loadedItems: List<KvItem> = emptyList()

  init {
    nfcRepository.scanResults
      .onEach(::onScanResult)
      .launchIn(viewModelScope)
  }

  internal fun onIntent(intent: EditorIntent) {
    when (intent) {
      EditorIntent.OnScreenResumed -> _state.update { it.copy(availability = nfcRepository.availability()) }
      is EditorIntent.OnItemKeyChanged -> updateItem(intent.id) { item -> item.copy(key = intent.key) }
      is EditorIntent.OnItemValueChanged -> updateItem(intent.id) { item -> item.copy(value = intent.value) }
      EditorIntent.OnItemAddRequested -> addItem()
      is EditorIntent.OnItemDeleteRequested -> updateItems { items -> items.filterNot { it.id == intent.id } }
      EditorIntent.OnReadRequested -> _state.update { it.copy(mode = EditorMode.WAITING_FOR_READ) }
      EditorIntent.OnReadCancelled -> _state.update { it.copy(mode = EditorMode.EDITING) }
      EditorIntent.OnWriteToSameTagRequested -> requestWriteToSameTag()
      EditorIntent.OnWriteToNewTagRequested -> requestWriteToNewTag()
      EditorIntent.OnWriteConfirmed -> confirmWrite()
      EditorIntent.OnWriteCancelled -> cancelWrite()
      EditorIntent.OnNfcSettingsRequested -> _sideEffect.trySend(EditorSideEffect.OpenNfcSettings)
    }
  }

  private fun onScanResult(result: NfcScanResult) {
    when (_state.value.mode) {
      EditorMode.EDITING,
      EditorMode.WAITING_FOR_READ,
      -> onReadScan(result)

      EditorMode.WAITING_FOR_WRITE -> onWriteScan(result)

      EditorMode.WAITING_FOR_VERIFY -> onVerifyScan(result)

      // 동의 확인 중이거나 기록 중에는 다른 태깅을 받지 않는다.
      EditorMode.CONFIRMING_WRITE,
      EditorMode.WRITING,
      -> Unit
    }
  }

  // region 읽기

  private fun onReadScan(result: NfcScanResult) {
    when (result) {
      is NfcScanResult.Failed -> showSnackbar(EditorMessage.TAG_READ_FAILED)

      is NfcScanResult.Scanned -> when {
        // 명시적으로 읽기를 요청했거나 편집 내용이 없을 때만 화면 내용을 태그 내용으로 바꾼다.
        _state.value.mode == EditorMode.WAITING_FOR_READ || !isEdited() -> applyTag(result.tag)

        else -> showSnackbar(EditorMessage.TAG_IGNORED_WHILE_EDITING)
      }
    }
  }

  private fun applyTag(tag: NfcTag) {
    val items: List<KvItem> = tag.kvItems()
    loadedItems = items

    _state.update { current ->
      current
        .copy(mode = EditorMode.EDITING, tag = tag.toUiModel(), maxBytes = tag.maxNdefSize())
        .recalculated(items.map(::newItem))
    }
    showSnackbar(EditorMessage.TAG_READ)
  }

  private fun isEdited(): Boolean = currentKvItems() != loadedItems

  // endregion

  // region 쓰기

  private fun requestWriteToSameTag() {
    val current: EditorState = _state.value
    val tag = current.tag ?: return
    if (!current.canWriteToSameTag) return

    startWriteSession(EditorWriteSession(target = EditorWriteTarget.SAME_TAG, sameTagUid = tag.uid))
  }

  private fun requestWriteToNewTag() {
    if (!_state.value.canWriteToNewTag) return

    startWriteSession(EditorWriteSession(target = EditorWriteTarget.NEW_TAG))
  }

  private fun startWriteSession(session: EditorWriteSession) {
    _state.update { it.copy(mode = EditorMode.WAITING_FOR_WRITE, writeSession = session) }
  }

  private fun onWriteScan(result: NfcScanResult) {
    val session: EditorWriteSession = _state.value.writeSession ?: return

    when (result) {
      is NfcScanResult.Failed -> {
        showNotice(EditorMessage.TAG_READ_FAILED)
      }

      is NfcScanResult.Scanned -> {
        val tag: NfcTag = result.tag
        val items: List<KvItem> = currentKvItems()
        val decision: KvWriteDecision = KvWritePolicy.evaluate(
          tag = tag,
          items = items,
          target = session.toDomainTarget(),
          consentedUid = session.consentedUid,
        )

        when (decision) {
          KvWriteDecision.Allowed -> write(tag = tag, items = items)

          is KvWriteDecision.ConfirmRequired -> _state.update { current ->
            current.copy(
              mode = EditorMode.CONFIRMING_WRITE,
              writeSession = session.copy(confirmation = decision.reason.toConfirmation(tag.uid), notice = null),
            )
          }

          is KvWriteDecision.Blocked -> showNotice(decision.reason.toMessage())
        }
      }
    }
  }

  /** 동의는 확인한 태그에만 적용하고, 다시 태깅해 같은 UID인지 확인한 뒤 기록한다. */
  private fun confirmWrite() {
    val session: EditorWriteSession = _state.value.writeSession ?: return
    val confirmation = session.confirmation ?: return

    _state.update { current ->
      current.copy(
        mode = EditorMode.WAITING_FOR_WRITE,
        writeSession = session.copy(consentedUid = confirmation.uid, confirmation = null, notice = null),
      )
    }
  }

  private fun cancelWrite() {
    when (_state.value.mode) {
      EditorMode.WAITING_FOR_WRITE,
      EditorMode.CONFIRMING_WRITE,
      -> {
        endWriteSession()
      }

      EditorMode.WAITING_FOR_VERIFY -> {
        endWriteSession()
        showSnackbar(EditorMessage.WRITE_UNVERIFIED)
      }

      EditorMode.EDITING,
      EditorMode.WAITING_FOR_READ,
      EditorMode.WRITING,
      -> {
        Unit
      }
    }
  }

  private fun write(
    tag: NfcTag,
    items: List<KvItem>,
  ) {
    _state.update { current ->
      current.copy(mode = EditorMode.WRITING, writeSession = current.writeSession?.copy(notice = null))
    }

    viewModelScope.launch {
      when (val result: NfcWriteResult = nfcRepository.writeKv(uid = tag.uid, items = items)) {
        NfcWriteResult.VERIFIED -> completeWrite(tag.withContent(NfcTagContent.Kv(items)))

        NfcWriteResult.FORMATTED_UNVERIFIED -> _state.update { current ->
          current.copy(
            mode = EditorMode.WAITING_FOR_VERIFY,
            writeSession = current.writeSession?.copy(verifyingUid = tag.uid),
          )
        }

        // 기록은 원자적이지 않아 태그가 손상됐을 수 있다. 같은 태그만 다시 받아 재기록한다.
        else -> _state.update { current ->
          current.copy(
            mode = EditorMode.WAITING_FOR_WRITE,
            writeSession = current.writeSession?.copy(consentedUid = tag.uid, notice = result.toFailureMessage()),
          )
        }
      }
    }
  }

  /** 포맷과 함께 기록한 태그를 다시 읽어 기록한 내용과 같은지 확인한다. */
  private fun onVerifyScan(result: NfcScanResult) {
    val session: EditorWriteSession = _state.value.writeSession ?: return

    when (result) {
      is NfcScanResult.Failed -> {
        showNotice(EditorMessage.TAG_READ_FAILED)
      }

      is NfcScanResult.Scanned -> {
        val tag: NfcTag = result.tag
        val content: NfcTagContent? = (tag.ndef as? NfcTagNdefState.Formatted)?.content

        when {
          tag.uid != session.verifyingUid -> showNotice(EditorMessage.WRITE_UID_MISMATCH)

          content == NfcTagContent.Kv(currentKvItems()) -> completeWrite(tag)

          // 확인에 실패하면 같은 태그를 다시 대는 즉시 재기록한다.
          else -> _state.update { current ->
            current.copy(
              mode = EditorMode.WAITING_FOR_WRITE,
              writeSession = session.copy(consentedUid = tag.uid, verifyingUid = null, notice = EditorMessage.WRITE_VERIFY_FAILED),
            )
          }
        }
      }
    }
  }

  /** 기록한 태그를 현재 태그로 표시한다. 편집 중인 항목은 그대로 두어 입력 상태를 유지한다. */
  private fun completeWrite(tag: NfcTag) {
    loadedItems = tag.kvItems()

    _state.update { current ->
      current
        .copy(
          mode = EditorMode.EDITING,
          writeSession = null,
          tag = tag.toUiModel(),
          maxBytes = tag.maxNdefSize(),
        ).recalculated(current.items)
    }
    showSnackbar(EditorMessage.WRITE_SUCCEEDED)
  }

  private fun endWriteSession() {
    _state.update { it.copy(mode = EditorMode.EDITING, writeSession = null) }
  }

  private fun showNotice(message: EditorMessage) {
    _state.update { current -> current.copy(writeSession = current.writeSession?.copy(notice = message)) }
  }

  private fun EditorWriteSession.toDomainTarget(): KvWriteTarget = when (target) {
    EditorWriteTarget.SAME_TAG -> KvWriteTarget.SameTag(uid = requireNotNull(sameTagUid))
    EditorWriteTarget.NEW_TAG -> KvWriteTarget.NewTag
  }

  private fun NfcTag.withContent(content: NfcTagContent): NfcTag = when (val state: NfcTagNdefState = ndef) {
    is NfcTagNdefState.Formatted -> copy(ndef = state.copy(content = content))
    else -> this
  }

  // endregion

  // region 편집

  private fun addItem() {
    if (!_state.value.canAddItem) return

    updateItems { items -> items + newItem(KvItem(key = "", value = "")) }
  }

  private fun updateItem(
    id: Long,
    transform: (EditorItemUiModel) -> EditorItemUiModel,
  ) {
    updateItems { items ->
      items.map { item ->
        when (item.id) {
          id -> transform(item)
          else -> item
        }
      }
    }
  }

  private fun updateItems(transform: (List<EditorItemUiModel>) -> List<EditorItemUiModel>) {
    _state.update { current -> current.recalculated(transform(current.items)) }
  }

  private fun newItem(item: KvItem): EditorItemUiModel = EditorItemUiModel(id = nextItemId++, key = item.key, value = item.value)

  private fun EditorState.recalculated(items: List<EditorItemUiModel>): EditorState {
    val kvItems: List<KvItem> = items.map { it.toKvItem() }
    val keyErrors = KvItemRules.keyErrors(kvItems)

    return copy(
      items = items
        .mapIndexed { index, item -> item.copy(keyError = keyErrors[index], valueBytes = item.value.encodeToByteArray().size) }
        .toImmutableList(),
      usedBytes = KvSizeCalculator.ndefMessageSize(kvItems),
      writeBlockReasons = KvWriteValidator.blockReasons(kvItems, maxBytes).toImmutableSet(),
    )
  }

  // endregion

  private fun currentKvItems(): List<KvItem> = _state.value.items.map { it.toKvItem() }

  private fun showSnackbar(message: EditorMessage) {
    _sideEffect.trySend(EditorSideEffect.ShowSnackbar(message))
  }

  private fun EditorItemUiModel.toKvItem(): KvItem = KvItem(key = key, value = value)
}
