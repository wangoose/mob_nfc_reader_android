/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.deepfine.navigator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshots.SnapshotStateMap

/**
 * Local for storing results in a [ResultStore]
 */
object LocalResultStore {
  private val LocalResultStore: ProvidableCompositionLocal<ResultStore?> =
    compositionLocalOf { null }

  /**
   * The current [ResultStore]
   */
  val current: ResultStore
    @Composable
    get() = LocalResultStore.current ?: error("No ResultStore has been provided")

  /**
   * Provides a [ResultStore] to the composition
   */
  infix fun provides(
    store: ResultStore,
  ): ProvidedValue<ResultStore?> = LocalResultStore.provides(store)
}

/**
 * Provides a [ResultStore] that will be remembered across configuration changes.
 */
@Composable
fun rememberResultStore(): ResultStore = remember {
  ResultStore()
}

/**
 * A store for passing results between multiple sets of screens.
 *
 * It provides a solution for state based results.
 */
class ResultStore {
  /**
   * Map from the result key to a mutable state of the result.
   */
  val resultStateMap: SnapshotStateMap<String, MutableState<Any?>> = mutableStateMapOf()

  /**
   * Retrieves the current result of the given resultKey.
   */

  inline fun <reified T> getResultState(resultKey: String = T::class.toString()): MutableState<T?> {
    @Suppress("UNCHECKED_CAST")
    val result = resultStateMap.getOrPut(resultKey) {
      mutableStateOf(null)
    } as MutableState<T?>

    return result
  }

  /**
   * Sets the result for the given resultKey.
   */
  inline fun <reified T> setResult(resultKey: String = T::class.toString(), result: T) {
    resultStateMap[resultKey] = mutableStateOf(result)
  }

  /**
   * Removes all results associated with the given key from the store.
   */
  inline fun <reified T> removeResult(resultKey: String = T::class.toString()) {
    resultStateMap.remove(resultKey)
  }
}

/** Saver to save and restore the NavController across config change and process death. */
private fun resultStoreSaver(): Saver<ResultStore, *> = Saver(
  save = { it.resultStateMap },
  restore = { ResultStore().apply { resultStateMap.putAll(it) } },
)
