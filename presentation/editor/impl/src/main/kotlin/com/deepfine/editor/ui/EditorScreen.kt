package com.deepfine.editor.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepfine.domain.kv.KvFormat
import com.deepfine.domain.nfc.model.NfcAvailability
import com.deepfine.domain.nfc.model.NfcTagType
import com.deepfine.editor.EditorNavKey
import com.deepfine.editor.R
import com.deepfine.editor.contract.EditorIntent
import com.deepfine.editor.contract.EditorItemUiModel
import com.deepfine.editor.contract.EditorSideEffect
import com.deepfine.editor.contract.EditorState
import com.deepfine.editor.contract.EditorTagStatus
import com.deepfine.editor.contract.EditorTagUiModel
import com.deepfine.editor.ui.component.CapacityCard
import com.deepfine.editor.ui.component.EditorDialogs
import com.deepfine.editor.ui.component.KvItemCard
import com.deepfine.editor.ui.component.TagInfoCard
import com.deepfine.editor.viewmodel.EditorViewModel
import com.deepfine.presentation.theme.ApplicationTheme
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavGraphRoot
import com.github.skydoves.navgraph.annotations.NavPreview
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

@Composable
@NavGraphRoot
@NavDestination(route = EditorNavKey::class)
fun EditorScreen(viewModel: EditorViewModel) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val context: Context = LocalContext.current
  val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

  LifecycleResumeEffect(Unit) {
    viewModel.onIntent(EditorIntent.OnScreenResumed)
    onPauseOrDispose { }
  }

  LaunchedEffect(Unit) {
    viewModel.sideEffect.collect { sideEffect ->
      when (sideEffect) {
        // 스낵바 표시를 기다리는 동안 다음 SideEffect 수집이 막히지 않도록 별도로 실행한다.
        is EditorSideEffect.ShowSnackbar -> launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(context.getString(sideEffect.message.toStringRes()))
        }

        EditorSideEffect.OpenNfcSettings -> openNfcSettings(context)
      }
    }
  }

  EditorScreen(
    state = state,
    snackbarHostState = snackbarHostState,
    onIntent = viewModel::onIntent,
  )
}

@Composable
private fun EditorScreen(
  state: EditorState,
  snackbarHostState: SnackbarHostState,
  onIntent: (EditorIntent) -> Unit,
) {
  ApplicationTheme {
    Scaffold(
      topBar = { TopAppBar(title = { Text(text = stringResource(R.string.editor_title)) }) },
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = { EditorBottomBar(state = state, onIntent = onIntent) },
    ) { innerPadding: PaddingValues ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        NfcAvailabilityBanner(
          availability = state.availability,
          onSettingsClick = { onIntent(EditorIntent.OnNfcSettingsRequested) },
        )

        TagInfoCard(tag = state.tag)

        CapacityCard(
          usedBytes = state.usedBytes,
          maxBytes = state.maxBytes,
          isMaxEstimated = state.tag?.isMaxSizeEstimated == true,
          writeBlockReasons = state.writeBlockReasons,
        )

        Text(
          text = stringResource(R.string.editor_items_title, state.items.size, KvFormat.MAX_ITEM_COUNT),
          style = MaterialTheme.typography.titleMedium,
        )

        if (state.items.isEmpty()) {
          Text(
            text = stringResource(R.string.editor_items_empty),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        state.items.forEach { item: EditorItemUiModel ->
          key(item.id) {
            KvItemCard(
              item = item,
              onKeyChange = { text -> onIntent(EditorIntent.OnItemKeyChanged(id = item.id, key = text)) },
              onValueChange = { text -> onIntent(EditorIntent.OnItemValueChanged(id = item.id, value = text)) },
              onDeleteClick = { onIntent(EditorIntent.OnItemDeleteRequested(item.id)) },
            )
          }
        }

        OutlinedButton(
          onClick = { onIntent(EditorIntent.OnItemAddRequested) },
          modifier = Modifier.fillMaxWidth(),
          enabled = state.canAddItem,
        ) {
          Text(text = stringResource(R.string.editor_item_add))
        }
      }

      EditorDialogs(
        mode = state.mode,
        writeSession = state.writeSession,
        onReadCancel = { onIntent(EditorIntent.OnReadCancelled) },
        onWriteConfirm = { onIntent(EditorIntent.OnWriteConfirmed) },
        onWriteCancel = { onIntent(EditorIntent.OnWriteCancelled) },
      )
    }
  }
}

/** 같은 태그 갱신과 새 태그에 쓰기는 버튼을 분리해 의도하지 않은 태그에 쓰지 않도록 한다. */
@Composable
private fun EditorBottomBar(
  state: EditorState,
  onIntent: (EditorIntent) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = { onIntent(EditorIntent.OnReadRequested) },
        modifier = Modifier.weight(1f),
        enabled = state.availability == NfcAvailability.ENABLED,
      ) {
        Text(text = stringResource(R.string.editor_read))
      }

      OutlinedButton(
        onClick = { onIntent(EditorIntent.OnWriteToNewTagRequested) },
        modifier = Modifier.weight(1f),
        enabled = state.canWriteToNewTag,
      ) {
        Text(text = stringResource(R.string.editor_write_new_tag))
      }
    }

    Button(
      onClick = { onIntent(EditorIntent.OnWriteToSameTagRequested) },
      modifier = Modifier.fillMaxWidth(),
      enabled = state.canWriteToSameTag,
    ) {
      Text(text = stringResource(R.string.editor_write_same_tag))
    }
  }
}

@Composable
private fun NfcAvailabilityBanner(
  availability: NfcAvailability,
  onSettingsClick: () -> Unit,
) {
  if (availability == NfcAvailability.ENABLED) return

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = when (availability) {
          NfcAvailability.UNSUPPORTED -> stringResource(R.string.editor_nfc_unsupported)
          else -> stringResource(R.string.editor_nfc_disabled)
        },
        color = MaterialTheme.colorScheme.onErrorContainer,
      )

      if (availability == NfcAvailability.DISABLED) {
        OutlinedButton(onClick = onSettingsClick) {
          Text(text = stringResource(R.string.editor_nfc_settings_open))
        }
      }
    }
  }
}

private fun openNfcSettings(context: Context) {
  try {
    context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
  } catch (e: ActivityNotFoundException) {
    // 일부 기기는 NFC 전용 설정 화면이 없다.
    context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
  }
}

@Preview
@Composable
@NavPreview(route = EditorNavKey::class)
private fun EditorScreenPreview() {
  EditorScreen(
    state = EditorState(
      tag = EditorTagUiModel(
        uid = "04:A1:B2:C3:D4:E5:F6",
        type = NfcTagType.NTAG213,
        isWritable = true,
        status = EditorTagStatus.KV_DATA,
        isMaxSizeEstimated = false,
      ),
      items = persistentListOf(
        EditorItemUiModel(id = 0L, key = "check", value = "Y", valueBytes = 1),
        EditorItemUiModel(id = 1L, key = "memo", value = "특이사항 없음", valueBytes = 19),
      ),
      usedBytes = 48,
      maxBytes = 142,
    ),
    snackbarHostState = remember { SnackbarHostState() },
    onIntent = {},
  )
}
