package com.deepfine.editor.viewmodel

import com.deepfine.domain.kv.KvItem
import com.deepfine.domain.kv.KvSizeCalculator
import com.deepfine.domain.kv.KvWriteBlockReason
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcScanResult
import com.deepfine.domain.nfc.model.NfcTag
import com.deepfine.domain.nfc.model.NfcTagContent
import com.deepfine.domain.nfc.model.NfcTagNdefState
import com.deepfine.domain.nfc.model.NfcTagType
import com.deepfine.domain.repository.NfcRepository
import com.deepfine.editor.contract.EditorIntent
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorMode
import com.deepfine.editor.contract.EditorSideEffect
import com.deepfine.editor.contract.EditorTagStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class EditorViewModelTest :
  FunSpec({
    val tagItems: List<KvItem> = listOf(KvItem(key = "memo", value = "특이사항 없음"))

    fun scanned(content: NfcTagContent): NfcScanResult = NfcScanResult.Scanned(
      NfcTag(
        uid = "04:A1",
        type = NfcTagType.NTAG213,
        ndef = NfcTagNdefState.Formatted(maxSize = 142, isWritable = true, content = content),
      ),
    )

    class FakeNfcRepository : NfcRepository {
      override val scanResults = MutableSharedFlow<NfcScanResult>()

      override fun availability(): NfcAvailability = NfcAvailability.DISABLED
    }

    lateinit var repository: FakeNfcRepository
    lateinit var viewModel: EditorViewModel

    beforeTest {
      Dispatchers.setMain(UnconfinedTestDispatcher())
      repository = FakeNfcRepository()
      viewModel = EditorViewModel(repository)
    }

    afterTest {
      Dispatchers.resetMain()
    }

    test("편집 내용이 없으면 태깅 즉시 태그 내용과 최대 용량을 반영한다") {
      repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))

      val state = viewModel.state.value
      state.tag?.status shouldBe EditorTagStatus.KV_DATA
      state.items.map { KvItem(key = it.key, value = it.value) } shouldBe tagItems
      state.items.single().valueBytes shouldBe 19
      state.usedBytes shouldBe KvSizeCalculator.ndefMessageSize(tagItems)
      state.maxBytes shouldBe 142
      viewModel.sideEffect.first() shouldBe EditorSideEffect.ShowSnackbar(EditorMessage.TAG_READ)
    }

    test("편집 중이면 태깅을 무시하고, 읽기를 요청한 뒤에는 반영한다") {
      viewModel.onIntent(EditorIntent.OnItemAddRequested)
      viewModel.onIntent(
        EditorIntent.OnItemKeyChanged(
          id = viewModel.state.value.items
            .single()
            .id,
          key = "draft",
        ),
      )

      repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))
      viewModel.state.value.items
        .single()
        .key shouldBe "draft"
      viewModel.sideEffect.first() shouldBe EditorSideEffect.ShowSnackbar(EditorMessage.TAG_IGNORED_WHILE_EDITING)

      viewModel.onIntent(EditorIntent.OnReadRequested)
      viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_READ
      repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))

      viewModel.state.value.mode shouldBe EditorMode.EDITING
      viewModel.state.value.items
        .single()
        .key shouldBe "memo"
    }

    test("입력이 바뀔 때마다 용량과 쓰기 차단 사유를 다시 계산한다") {
      repository.scanResults.emit(scanned(NfcTagContent.Empty))
      viewModel.onIntent(EditorIntent.OnItemAddRequested)
      val id: Long = viewModel.state.value.items
        .single()
        .id

      viewModel.onIntent(EditorIntent.OnItemKeyChanged(id = id, key = "memo"))
      viewModel.onIntent(EditorIntent.OnItemValueChanged(id = id, value = "가".repeat(50)))

      viewModel.state.value.usedBytes shouldBe KvSizeCalculator.ndefMessageSize(listOf(KvItem(key = "memo", value = "가".repeat(50))))
      viewModel.state.value.writeBlockReasons shouldBe setOf(KvWriteBlockReason.CAPACITY_EXCEEDED)

      viewModel.onIntent(EditorIntent.OnItemValueChanged(id = id, value = "가"))
      viewModel.state.value.writeBlockReasons shouldBe emptySet()
    }

    test("항목은 10개까지만 추가된다") {
      repeat(11) { viewModel.onIntent(EditorIntent.OnItemAddRequested) }

      viewModel.state.value.items.size shouldBe 10
      viewModel.state.value.canAddItem shouldBe false
    }

    test("화면이 재개되면 NFC 사용 가능 여부를 갱신한다") {
      viewModel.onIntent(EditorIntent.OnScreenResumed)

      viewModel.state.value.availability shouldBe NfcAvailability.DISABLED
    }
  })
