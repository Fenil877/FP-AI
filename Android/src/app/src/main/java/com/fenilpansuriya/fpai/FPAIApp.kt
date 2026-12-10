/*
 * Copyright 2025 Fenil Pansuriya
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

package com.fenilpansuriya.fpai

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.fenilpansuriya.fpai.ui.modelmanager.ModelManagerViewModel
import com.fenilpansuriya.fpai.ui.navigation.GalleryNavHost
import com.fenilpansuriya.fpai.ui.common.tos.TosViewModel

/** Top level composable representing the main screen of the application. */
@Composable
fun FPAIApp(
  navController: NavHostController = rememberNavController(),
  modelManagerViewModel: ModelManagerViewModel,
  tosViewModel: TosViewModel = hiltViewModel(),
) {
  GalleryNavHost(navController = navController, modelManagerViewModel = modelManagerViewModel, tosViewModel = tosViewModel)
}
