package com.deepfine.editor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvItemRules
import com.deepfine.domain.kv.KvSizeCalculator
import com.deepfine.domain.kv.KvWriteValidator
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.repository.NfcRepository
import com.deepfine.editor.contract.EditorIntent
import com.deepfine.editor.contract.EditorItemUiModel
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorMode
import com.deepfine.editor.contract.EditorSideEffect
import com.deepfine.editor.contract.EditorState
import com.deepfine.editor.mapper.kvItems
import com.deepfine.editor.mapper.maxNdefSize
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

  /** 마지막으로 읽은 태그의 데이터. 편집 중 여부 판단에 쓴다. */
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
      EditorIntent.OnNfcSettingsRequested -> _sideEffect.trySend(EditorSideEffect.OpenNfcSettings)
    }
  }

  private fun onScanResult(result: NfcScanResult) {
    when (result) {
      is NfcScanResult.Failed -> _sideEffect.trySend(EditorSideEffect.ShowSnackbar(EditorMessage.TAG_READ_FAILED))

      is NfcScanResult.Scanned -> when {
        // 명시적으로 읽기를 요청했거나 편집 내용이 없을 때만 화면 내용을 태그 내용으로 바꾼다.
        _state.value.mode == EditorMode.WAITING_FOR_READ || !isEdited() -> applyTag(result.tag)

        else -> _sideEffect.trySend(EditorSideEffect.ShowSnackbar(EditorMessage.TAG_IGNORED_WHILE_EDITING))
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
    _sideEffect.trySend(EditorSideEffect.ShowSnackbar(EditorMessage.TAG_READ))
  }

  private fun isEdited(): Boolean = _state.value.items.map { it.toKvItem() } != loadedItems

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

  private fun EditorItemUiModel.toKvItem(): KvItem = KvItem(key = key, value = value)
}
