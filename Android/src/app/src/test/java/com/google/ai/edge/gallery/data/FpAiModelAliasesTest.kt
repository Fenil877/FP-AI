/*
 * Copyright 2025 Google LLC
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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FpAiModelAliasesTest {
  @Test
  fun mapsOnlyKnownUpstreamFamiliesToBrandAliases() {
    assertEquals(
      "FP Lite",
      FpAiModelAliases.displayName("litert-community/Gemma3-1B-IT"),
    )
    assertEquals(
      "FP Plus",
      FpAiModelAliases.displayName("google/gemma-3n-E2B-it-litert-preview"),
    )
    assertEquals(
      "FP Pro",
      FpAiModelAliases.displayName("google/gemma-3n-E4B-it-litert-preview"),
    )
    assertEquals(
      "FP Pro Plus",
      FpAiModelAliases.displayName("litert-community/Qwen2.5-1.5B-Instruct"),
    )
    assertEquals(
      "FP Flash",
      FpAiModelAliases.displayName("google/gemma-4-E2B-it-litert"),
    )
    assertEquals(
      "FP Ultra",
      FpAiModelAliases.displayName("google/gemma-4-E4B-it-litert"),
    )
    assertEquals(
      "FP Reason",
      FpAiModelAliases.displayName("deepseek-ai/DeepSeek-R1-Distill-Qwen-1.5B"),
    )
  }

  @Test
  fun leavesUnmappedModelsUnchanged() {
    assertNull(FpAiModelAliases.displayName("local/custom"))
  }
}
