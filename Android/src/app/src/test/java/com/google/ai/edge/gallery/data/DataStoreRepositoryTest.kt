/*
 * Copyright 2026 Google LLC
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

package com.google.ai.edge.gallery.data

import androidx.datastore.core.DataStore
import com.google.ai.edge.gallery.proto.BenchmarkResults
import com.google.ai.edge.gallery.proto.CutoutCollection
import com.google.ai.edge.gallery.proto.Settings
import com.google.ai.edge.gallery.proto.Skills
import com.google.ai.edge.gallery.proto.UserData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DataStoreRepositoryTest {
  @Test
  fun ownerProfileDefaultsAndPersistsAcrossRepositoryRecreation() {
    val userDataStore = InMemoryDataStore(UserData.getDefaultInstance())
    val repository = createRepository(userDataStore)

    assertEquals(FpAiUserProfile(), repository.readOwnerProfile())

    val savedProfile = FpAiUserProfile(name = "Avery", about = "Uses FP AI offline.")
    repository.saveOwnerProfile(savedProfile)

    assertEquals(savedProfile, createRepository(userDataStore).readOwnerProfile())
  }

  @Test
  fun ownerProfileRejectsBlankNames() {
    val repository = createRepository(InMemoryDataStore(UserData.getDefaultInstance()))

    assertThrows(IllegalArgumentException::class.java) {
      repository.saveOwnerProfile(FpAiUserProfile(name = "  "))
    }
  }

  private fun createRepository(userDataStore: DataStore<UserData>) =
    DefaultDataStoreRepository(
      dataStore = InMemoryDataStore(Settings.getDefaultInstance()),
      userDataDataStore = userDataStore,
      cutoutDataStore = InMemoryDataStore(CutoutCollection.getDefaultInstance()),
      benchmarkResultsDataStore = InMemoryDataStore(BenchmarkResults.getDefaultInstance()),
      skillsDataStore = InMemoryDataStore(Skills.getDefaultInstance()),
    )
}

private class InMemoryDataStore<T>(initial: T) : DataStore<T> {
  private val state = MutableStateFlow(initial)
  override val data: Flow<T> = state

  override suspend fun updateData(transform: suspend (t: T) -> T): T {
    val updated = transform(state.value)
    state.value = updated
    return updated
  }
}
