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
import com.deepfine.domain.nfc.model.NfcWriteResult
import com.deepfine.domain.nfc.model.ProtectedKvReason
import com.deepfine.domain.repository.NfcRepository
import com.deepfine.editor.contract.EditorIntent
import com.deepfine.editor.contract.EditorMessage
import com.deepfine.editor.contract.EditorMode
import com.deepfine.editor.contract.EditorSideEffect
import com.deepfine.editor.contract.EditorTagStatus
import com.deepfine.editor.contract.EditorWriteConfirmReason
import com.deepfine.editor.contract.EditorWriteConfirmation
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

    fun scanned(
      content: NfcTagContent,
      uid: String = "04:A1",
    ): NfcScanResult = NfcScanResult.Scanned(
      NfcTag(
        uid = uid,
        type = NfcTagType.NTAG213,
        ndef = NfcTagNdefState.Formatted(maxSize = 142, isWritable = true, content = content),
      ),
    )

    class FakeNfcRepository : NfcRepository {
      override val scanResults = MutableSharedFlow<NfcScanResult>()
      var availability: NfcAvailability = NfcAvailability.DISABLED
      val writeResults: ArrayDeque<NfcWriteResult> = ArrayDeque()
      val writeCalls: MutableList<Pair<String, List<KvItem>>> = mutableListOf()

      override fun availability(): NfcAvailability = availability

      override suspend fun writeKv(
        uid: String,
        items: List<KvItem>,
      ): NfcWriteResult {
        writeCalls += uid to items
        return writeResults.removeFirstOrNull() ?: NfcWriteResult.VERIFIED
      }
    }

    fun EditorViewModel.firstItemId(): Long = state.value.items
      .first()
      .id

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

    context("쓰기") {
      beforeTest {
        repository.availability = NfcAvailability.ENABLED
        viewModel.onIntent(EditorIntent.OnScreenResumed)
      }

      test("같은 태그 갱신은 같은 UID 태깅 시 기록하고 결과를 반영한다") {
        repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))
        viewModel.onIntent(EditorIntent.OnItemValueChanged(id = viewModel.firstItemId(), value = "수정"))
        viewModel.onIntent(EditorIntent.OnWriteToSameTagRequested)
        viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_WRITE

        repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))

        repository.writeCalls shouldBe listOf("04:A1" to listOf(KvItem(key = "memo", value = "수정")))
        viewModel.state.value.mode shouldBe EditorMode.EDITING
        viewModel.state.value.writeSession shouldBe null
      }

      test("같은 태그 갱신에서 다른 UID 태그는 기록하지 않고 계속 기다린다") {
        repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))
        viewModel.onIntent(EditorIntent.OnWriteToSameTagRequested)

        repository.scanResults.emit(scanned(NfcTagContent.Empty, uid = "04:B2"))

        repository.writeCalls shouldBe emptyList()
        viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_WRITE
        viewModel.state.value.writeSession
          ?.notice shouldBe EditorMessage.WRITE_UID_MISMATCH
      }

      test("다른 레코드가 있으면 동의 후 같은 UID를 다시 태깅해야 기록한다") {
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        repository.scanResults.emit(scanned(NfcTagContent.Foreign(recordCount = 2, kvItems = null)))

        viewModel.state.value.mode shouldBe EditorMode.CONFIRMING_WRITE
        viewModel.state.value.writeSession
          ?.confirmation shouldBe EditorWriteConfirmation(uid = "04:A1", reason = EditorWriteConfirmReason.REPLACE_FOREIGN, count = 2)
        repository.writeCalls shouldBe emptyList()

        viewModel.onIntent(EditorIntent.OnWriteConfirmed)
        viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_WRITE

        repository.scanResults.emit(scanned(NfcTagContent.Empty, uid = "04:B2"))
        repository.writeCalls shouldBe emptyList()

        repository.scanResults.emit(scanned(NfcTagContent.Foreign(recordCount = 2, kvItems = null)))
        repository.writeCalls.single().first shouldBe "04:A1"
        viewModel.state.value.mode shouldBe EditorMode.EDITING
      }

      test("새 태그에 쓰기로 기존 앱 데이터가 있는 태그에 쓰면 교체를 확인한다") {
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        repository.scanResults.emit(scanned(NfcTagContent.Kv(tagItems)))

        viewModel.state.value.writeSession
          ?.confirmation
          ?.reason shouldBe EditorWriteConfirmReason.REPLACE_EXISTING_KV

        viewModel.onIntent(EditorIntent.OnWriteCancelled)
        viewModel.state.value.mode shouldBe EditorMode.EDITING
        viewModel.state.value.writeSession shouldBe null
      }

      test("지원하지 않는 형식의 앱 데이터는 기록하지 않는다") {
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        repository.scanResults.emit(scanned(NfcTagContent.ProtectedKv(ProtectedKvReason.UnsupportedVersion(2))))

        repository.writeCalls shouldBe emptyList()
        viewModel.state.value.writeSession
          ?.notice shouldBe EditorMessage.WRITE_PROTECTED_DATA
      }

      test("기록 중 태그가 떨어지면 같은 태그만 다시 받아 재기록한다") {
        repository.writeResults += NfcWriteResult.TAG_LOST
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        repository.scanResults.emit(scanned(NfcTagContent.Empty))

        viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_WRITE
        viewModel.state.value.writeSession
          ?.notice shouldBe EditorMessage.WRITE_TAG_LOST
        viewModel.state.value.writeSession
          ?.consentedUid shouldBe "04:A1"

        // 중간에 끊겨 해석할 수 없게 된 태그도 추가 동의 없이 재기록한다.
        repository.scanResults.emit(scanned(NfcTagContent.Unreadable))
        repository.writeCalls.size shouldBe 2
        viewModel.state.value.mode shouldBe EditorMode.EDITING
      }

      test("포맷과 함께 기록하면 다시 태깅해 내용을 확인한다") {
        repository.writeResults += NfcWriteResult.FORMATTED_UNVERIFIED
        viewModel.onIntent(EditorIntent.OnItemAddRequested)
        viewModel.onIntent(EditorIntent.OnItemKeyChanged(id = viewModel.firstItemId(), key = "id"))
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        repository.scanResults.emit(
          NfcScanResult.Scanned(NfcTag(uid = "04:A1", type = NfcTagType.NTAG213, ndef = NfcTagNdefState.Unformatted)),
        )

        viewModel.state.value.mode shouldBe EditorMode.WAITING_FOR_VERIFY

        repository.scanResults.emit(scanned(NfcTagContent.Kv(listOf(KvItem(key = "id", value = "")))))

        viewModel.state.value.mode shouldBe EditorMode.EDITING
        viewModel.state.value.tag
          ?.status shouldBe EditorTagStatus.KV_DATA
      }

      test("Key 오류가 있으면 쓰기를 시작할 수 없다") {
        viewModel.onIntent(EditorIntent.OnItemAddRequested)

        viewModel.state.value.canWriteToNewTag shouldBe false
        viewModel.onIntent(EditorIntent.OnWriteToNewTagRequested)
        viewModel.state.value.mode shouldBe EditorMode.EDITING
      }
    }
  })
