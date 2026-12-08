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
import com.google.ai.edge.gallery.data.FpAiUserProfile
import com.google.ai.edge.gallery.data.Model
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FpAiAssistantModulesTest {
  private val model = Model(name = "test-model")

  @Test
  fun composesBasePromptWithOptionalContributions() = runBlocking {
    val context = FpAiPromptContext(taskId = BuiltInTaskId.LLM_CHAT, model = model)
    val result =
      FpAiAssistantPromptComposer.compose(
        basePrompt = "Existing task instructions",
        context = context,
        modules = listOf(FpAiPromptModule { "Optional module instructions" }),
      )

    assertEquals("Existing task instructions\n\nOptional module instructions", result)
  }

  @Test
  fun personaIsLimitedToAssistantTasks() = runBlocking {
    val chatContext = FpAiPromptContext(taskId = BuiltInTaskId.LLM_CHAT, model = model)
    val agentContext = FpAiPromptContext(taskId = BuiltInTaskId.LLM_AGENT_CHAT, model = model)
    val otherContext = FpAiPromptContext(taskId = "custom_task", model = model)

    assertTrue(FpAiPersonaModule.systemPromptContribution(chatContext).orEmpty().contains("FP AI"))
    assertTrue(FpAiPersonaModule.systemPromptContribution(agentContext).orEmpty().contains("FP AI"))
    assertNull(FpAiPersonaModule.systemPromptContribution(otherContext))
  }

  @Test
  fun personaUsesSavedProfileAndLanguageSpecificIntroductions() = runBlocking {
    val profile = FpAiUserProfile(name = "Avery", about = "Prefers short answers.")
    val prompt =
      FpAiPersonaModule.systemPromptContribution(
        FpAiPromptContext(
          taskId = BuiltInTaskId.LLM_CHAT,
          model = model,
          ownerProfile = profile,
        )
      )

    assertTrue(prompt.orEmpty().contains("I am FP AI, developed by Fenil Pansuriya."))
    assertTrue(prompt.orEmpty().contains("मैं FP AI हूँ"))
    assertTrue(prompt.orEmpty().contains("હું FP AI છું"))
    assertTrue(prompt.orEmpty().contains("The user's name is Avery"))
    assertTrue(prompt.orEmpty().contains("Prefers short answers."))
  }
}
