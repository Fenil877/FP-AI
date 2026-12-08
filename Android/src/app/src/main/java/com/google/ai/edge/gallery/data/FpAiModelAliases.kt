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

import java.util.Locale

/** Branding aliases for known upstream models; canonical model names and IDs remain unchanged. */
object FpAiModelAliases {
  fun displayName(modelId: String): String? {
    val identity = normalize(modelId)
    return when {
      "deepseekr1distillqwen15b" in identity -> "FP Reason"
      "gemma4e4b" in identity -> "FP Ultra"
      "gemma4e2b" in identity -> "FP Flash"
      "gemma3ne4b" in identity -> "FP Pro"
      "gemma3ne2b" in identity -> "FP Plus"
      "qwen2515b" in identity -> "FP Pro Plus"
      "gemma31b" in identity -> "FP Lite"
      else -> null
    }
  }

  private fun normalize(value: String): String =
    value.lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)
}
