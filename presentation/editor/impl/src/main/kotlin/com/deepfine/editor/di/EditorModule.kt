package com.deepfine.editor.di

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.deepfine.editor.EditorNavKey
import com.deepfine.editor.ui.EditorScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
object EditorModule {
  @IntoSet
  @Provides
  fun provideEditorEntryBuilder(): EntryProviderScope<NavKey>.() -> Unit = {
    entry<EditorNavKey> {
      EditorScreen(viewModel = hiltViewModel())
    }
  }
}
