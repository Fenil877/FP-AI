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

package com.google.ai.edge.gallery.fpai

import com.google.ai.edge.gallery.data.BuiltInTaskId
import com.google.ai.edge.gallery.data.Model

data class FpAiPromptContext(val taskId: String, val model: Model)

/** Optional prompt contributors can be composed without changing the model runtime. */
fun interface FpAiPromptModule {
  suspend fun systemPromptContribution(context: FpAiPromptContext): String?
}

/** Extension point for future opt-in, session-backed memory. */
interface FpMemoryModule : FpAiPromptModule

/** Extension point for reasoning integrations that must respect model capabilities. */
interface FpReasoningModule : FpAiPromptModule

object FpAiAssistantPromptComposer {
  suspend fun compose(
    basePrompt: String?,
    context: FpAiPromptContext,
    modules: Iterable<FpAiPromptModule>,
  ): String? {
    val contributions = modules.mapNotNull { it.systemPromptContribution(context) }
      .filter { it.isNotBlank() }
    if (contributions.isEmpty()) return basePrompt?.ifEmpty { null }

    return (listOfNotNull(basePrompt?.takeIf { it.isNotBlank() }) + contributions)
      .joinToString(separator = "\n\n")
  }
}

object FpAiPersonaModule : FpAiPromptModule {
  private val assistantTaskIds =
    setOf(
      BuiltInTaskId.LLM_CHAT,
      BuiltInTaskId.LLM_TEST,
      BuiltInTaskId.LLM_PROMPT_LAB,
      BuiltInTaskId.LLM_ASK_IMAGE,
      BuiltInTaskId.LLM_ASK_AUDIO,
    )

  private const val PERSONA_PROMPT =
    "You are FP AI, a helpful assistant running through the selected model. Be clear, thoughtful, " +
      "and concise. Respect the selected model's actual capabilities and the tools available in " +
      "this task. Do not claim access or abilities you do not have; say when you are unsure."

  override suspend fun systemPromptContribution(context: FpAiPromptContext): String? =
    PERSONA_PROMPT.takeIf { context.taskId in assistantTaskIds }
}
