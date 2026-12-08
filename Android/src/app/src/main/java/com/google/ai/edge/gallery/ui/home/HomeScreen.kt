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

package com.google.ai.edge.gallery.ui.home

// import androidx.compose.ui.tooling.preview.Preview
// import com.google.ai.edge.gallery.ui.theme.GalleryTheme
// import com.google.ai.edge.gallery.ui.preview.PreviewModelManagerViewModel
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Brush.Companion.linearGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.ai.edge.gallery.R
import com.google.ai.edge.gallery.data.BuiltInTaskId
import com.google.ai.edge.gallery.data.Category
import com.google.ai.edge.gallery.data.CategoryInfo
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.data.ModelDownloadStatusType
import com.google.ai.edge.gallery.data.Task
import com.google.ai.edge.gallery.ui.common.TaskIcon
import com.google.ai.edge.gallery.ui.common.rememberDelayedAnimationProgress
import com.google.ai.edge.gallery.ui.common.tos.AppTosDialog
import com.google.ai.edge.gallery.ui.common.tos.TosViewModel
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import com.google.ai.edge.gallery.ui.theme.customColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "AGHomeScreen"
private const val TASK_COUNT_ANIMATION_DURATION = 250
private const val ANIMATION_INIT_DELAY = 0L
private const val TOP_APP_BAR_ANIMATION_DURATION = 600
private const val TITLE_FIRST_LINE_ANIMATION_DURATION = 600
private const val TITLE_SECOND_LINE_ANIMATION_DURATION = 600
private const val TITLE_SECOND_LINE_ANIMATION_START =
  ANIMATION_INIT_DELAY + (TITLE_FIRST_LINE_ANIMATION_DURATION * 0.5).toInt()
private const val TASK_LIST_ANIMATION_START = TITLE_SECOND_LINE_ANIMATION_START + 110
private const val TASK_CARD_ANIMATION_DELAY_OFFSET = 100
private const val TASK_CARD_ANIMATION_DURATION = 600
private const val CONTENT_COMPOSABLES_ANIMATION_DURATION = 1200
private const val CONTENT_COMPOSABLES_OFFSET_Y = 16

private val PREDEFINED_CATEGORY_ORDER = listOf(Category.LLM.id, Category.EXPERIMENTAL.id)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  modelManagerViewModel: ModelManagerViewModel,
  tosViewModel: TosViewModel,
  navigateToTaskScreen: (Task) -> Unit,
  onModelsClicked: () -> Unit,
  onNotificationsClicked: () -> Unit,
  enableAnimation: Boolean,
  modifier: Modifier = Modifier,
  openChatAtStartup: Boolean = false,
  onOpenChatAtStartup: (Task) -> Unit = navigateToTaskScreen,
  onSubmitPrompt: (Task, Model, String) -> Unit = { task, _, _ -> navigateToTaskScreen(task) },
) {
  val uiState by modelManagerViewModel.uiState.collectAsState()
  var showSettingsDialog by remember { mutableStateOf(false) }
  var showTosDialog by remember { mutableStateOf(!tosViewModel.getIsTosAccepted()) }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val isDevBuild = context.packageName.endsWith(".dev")

  val tasks = uiState.tasks
  val startupChatTask =
    remember(tasks) {
      tasks.firstOrNull { it.id == BuiltInTaskId.LLM_CHAT && it.models.isNotEmpty() }
    }
  val chatModels = startupChatTask?.models.orEmpty()
  val selectedChatModel =
    chatModels.firstOrNull { it.name == uiState.selectedModel.name }
      ?: chatModels.firstOrNull {
        uiState.modelDownloadStatus[it.name]?.status == ModelDownloadStatusType.SUCCEEDED
      }
      ?: chatModels.firstOrNull()
  var prompt by remember { mutableStateOf("") }
  val keyboardController = LocalSoftwareKeyboardController.current
  var didOpenStartupChat by remember { mutableStateOf(false) }

  LaunchedEffect(
    openChatAtStartup,
    showTosDialog,
    uiState.loadingModelAllowlist,
    startupChatTask,
  ) {
    if (
      openChatAtStartup &&
        !showTosDialog &&
        !uiState.loadingModelAllowlist &&
        startupChatTask != null &&
        !didOpenStartupChat
    ) {
      didOpenStartupChat = true
      onOpenChatAtStartup(startupChatTask)
    }
  }

  val categoryMap: Map<String, CategoryInfo> =
    remember(tasks) { tasks.associateBy { it.category.id }.mapValues { it.value.category } }
  val sortedCategories =
    remember(categoryMap) {
      categoryMap.keys
        .toList()
        .sortedWith { a, b ->
          val indexA = PREDEFINED_CATEGORY_ORDER.indexOf(a)
          val indexB = PREDEFINED_CATEGORY_ORDER.indexOf(b)
          // Check if both categories are in the predefined order
          if (indexA != -1 && indexB != -1) {
            indexA.compareTo(indexB)
          }
          // Check if only category 'a' is in the predefined order
          else if (indexA != -1) {
            -1
          }
          // Check if only category 'b' is in the predefined order
          else if (indexB != -1) {
            1
          }
          // If neither is in the predefined order, sort by label
          else {
            val ca = categoryMap[a]!!
            val cb = categoryMap[b]!!
            val caLabel = getCategoryLabel(context = context, category = ca)
            val cbLabel = getCategoryLabel(context = context, category = cb)
            caLabel.compareTo(cbLabel)
          }
        }
        .map { categoryMap[it]!! }
    }

  // Show home screen content when TOS has been accepted.
  val openingChatAtStartup =
    openChatAtStartup &&
      !showTosDialog &&
      !uiState.loadingModelAllowlist &&
      startupChatTask != null &&
      !didOpenStartupChat

  if (!showTosDialog && !openingChatAtStartup) {
    // The code below manages the display of the model allowlist loading indicator with a debounced
    // delay. It ensures that a progress indicator is only shown if the loading operation
    // (represented by `uiState.loadingModelAllowlist`) takes longer than 200 milliseconds.
    // If the loading completes within 200ms, the indicator is never shown,
    // preventing a "flicker" and improving the perceived responsiveness of the UI.
    // The `loadingModelAllowlistDelayed` state is used to control the actual
    // visibility of the indicator based on this debounced logic.
    var loadingModelAllowlistDelayed by remember { mutableStateOf(false) }
    // This effect runs whenever uiState.loadingModelAllowlist changes
    LaunchedEffect(uiState.loadingModelAllowlist) {
      if (uiState.loadingModelAllowlist) {
        // If loading starts, wait for 200ms
        delay(200)
        // After 200ms, check if loadingModelAllowlist is still true
        if (uiState.loadingModelAllowlist) {
          loadingModelAllowlistDelayed = true
        }
      } else {
        // If loading finishes, immediately hide the indicator
        loadingModelAllowlistDelayed = false
      }
    }

    // Label and spinner to show when in the process of loading model allowlist.
    if (loadingModelAllowlistDelayed) {
      Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        CircularProgressIndicator(
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          strokeWidth = 3.dp,
          modifier = Modifier.padding(end = 8.dp).size(20.dp),
        )
        Text(
          stringResource(R.string.loading_model_list),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
    // Main UI when allowlist is done loading.
    if (!loadingModelAllowlistDelayed && !uiState.loadingModelAllowlist) {
      val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

      val requestPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
          isGranted: Boolean ->
          if (isGranted) {
            // FCM SDK (and your app) can post notifications.
          }
        }

      LaunchedEffect(Unit) {
        delay(2000)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          if (
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
              PackageManager.PERMISSION_GRANTED
          ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          }
        }
      }

      // Close the menu when back button is pressed.
      BackHandler(drawerState.isOpen) { scope.launch { drawerState.close() } }

      ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
          ModalDrawerSheet {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(modifier = Modifier.fillMaxWidth()) {
                SquareDrawerItem(
                  label = stringResource(R.string.drawer_settings_label),
                  description = stringResource(R.string.drawer_settings_description),
                  icon = Icons.Rounded.Settings,
                  onClick = {
                    showSettingsDialog = true
                    scope.launch { drawerState.close() }
                  },
                  modifier = Modifier.weight(1f),
                  iconBrush =
                    linearGradient(
                      colors =
                        listOf(
                          MaterialTheme.customColors.taskBgGradientColors[2][0],
                          MaterialTheme.customColors.taskBgGradientColors[2][1],
                        )
                    ),
                )
                Spacer(modifier = Modifier.width(16.dp))
                SquareDrawerItem(
                  label = stringResource(R.string.drawer_models_label),
                  description = stringResource(R.string.drawer_models_description),
                  icon = Icons.AutoMirrored.Rounded.ListAlt,
                  onClick = {
                    scope.launch { drawerState.close() }
                    scope.launch {
                      delay(50)
                      onModelsClicked()
                    }
                  },
                  modifier = Modifier.weight(1f),
                  iconBrush =
                    linearGradient(
                      colors =
                        listOf(
                          MaterialTheme.customColors.taskBgGradientColors[1][0],
                          MaterialTheme.customColors.taskBgGradientColors[1][1],
                        )
                    ),
                )
              }
              Spacer(modifier = Modifier.height(16.dp))
              Row(modifier = Modifier.fillMaxWidth()) {
              }
            }
          }
        },
        gesturesEnabled = drawerState.isOpen,
      ) {
        Scaffold(
          containerColor = Color.Black,
          topBar = {
            // Top bar animation:
            //
            // Fade in and move down at the same time.
            val progress =
              if (!enableAnimation) 1f
              else
                rememberDelayedAnimationProgress(
                  initialDelay = ANIMATION_INIT_DELAY - 50,
                  animationDurationMs = TOP_APP_BAR_ANIMATION_DURATION,
                  animationLabel = "top bar",
                )
            Box(
              modifier =
                Modifier.graphicsLayer {
                  alpha = progress
                  translationY = ((-16).dp * (1 - progress)).toPx()
                }
            ) {
              FpAiTopBar(
                onMenuClick = {
                  scope.launch { drawerState.apply { if (isClosed) open() else close() } }
                },
                onModelsClick = onModelsClicked,
              )
            }
          },
          bottomBar = {
            FpPromptComposer(
              value = prompt,
              onValueChange = { prompt = it },
              onAttachClick = {
                startupChatTask?.let { task ->
                  selectedChatModel?.let(modelManagerViewModel::selectModel)
                  navigateToTaskScreen(task)
                }
              },
              onVoiceClick = {
                startupChatTask?.let { task ->
                  selectedChatModel?.let(modelManagerViewModel::selectModel)
                  navigateToTaskScreen(task)
                }
              },
              onSendClick = {
                val task = startupChatTask
                val model = selectedChatModel
                val message = prompt.trim()
                if (task != null && model != null && message.isNotEmpty()) {
                  modelManagerViewModel.selectModel(model)
                  modelManagerViewModel.addTextInputHistory(message)
                  keyboardController?.hide()
                  prompt = ""
                  onSubmitPrompt(task, model, message)
                }
              },
            )
          },
        ) { innerPadding ->
          HomeScreenBody(
            innerPadding = innerPadding,
            chatModels = chatModels,
            selectedChatModel = selectedChatModel,
            modelManagerViewModel = modelManagerViewModel,
            onModelsClicked = onModelsClicked,
            startupChatTask = startupChatTask,
            tasks = tasks,
            sortedCategories = sortedCategories,
            tasksByCategory = uiState.tasksByCategory,
            enableAnimation = enableAnimation,
            navigateToTaskScreen = navigateToTaskScreen,
          )
        }
      }
    }
  }

  // Show TOS dialog for users to accept.
  if (showTosDialog) {
    AppTosDialog(
      onTosAccepted = {
        showTosDialog = false
        tosViewModel.acceptTos()
      }
    )
  }

  // Settings dialog.
  if (showSettingsDialog) {
    SettingsDialog(
      curThemeOverride = modelManagerViewModel.readThemeOverride(),
      curFirebaseAnalytics = modelManagerViewModel.readFirebaseAnalytics(),
      modelManagerViewModel = modelManagerViewModel,
      onDismissed = { showSettingsDialog = false },
    )
  }

  if (uiState.loadingModelAllowlistError.isNotEmpty()) {
    AlertDialog(
      icon = {
        Icon(
          Icons.Rounded.Error,
          contentDescription = stringResource(R.string.cd_error),
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(uiState.loadingModelAllowlistError) },
      text = { Text(stringResource(R.string.error_internet_connection)) },
      onDismissRequest = { modelManagerViewModel.loadModelAllowlist() },
      confirmButton = {
        TextButton(onClick = { modelManagerViewModel.loadModelAllowlist() }) {
          Text(stringResource(R.string.retry))
        }
      },
      dismissButton = {
        TextButton(onClick = { modelManagerViewModel.clearLoadModelAllowlistError() }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }
}

@Composable
private fun HomeScreenBody(
  innerPadding: PaddingValues,
  chatModels: List<Model>,
  selectedChatModel: Model?,
  modelManagerViewModel: ModelManagerViewModel,
  onModelsClicked: () -> Unit,
  startupChatTask: Task?,
  tasks: List<Task>,
  sortedCategories: List<CategoryInfo>,
  tasksByCategory: Map<String, List<Task>>,
  enableAnimation: Boolean,
  navigateToTaskScreen: (Task) -> Unit,
) {
  val scope = rememberCoroutineScope()
  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = Modifier.fillMaxSize().background(Color.Black),
  ) {
    FpLightingBackdrop(modifier = Modifier.matchParentSize())
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier =
        Modifier.fillMaxSize()
          .padding(top = innerPadding.calculateTopPadding())
          .verticalScroll(rememberScrollState()),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        var selectedCategoryIndex by remember { mutableIntStateOf(0) }

        ModelPicker(
          models = chatModels,
          selectedModel = selectedChatModel,
          onModelSelected = modelManagerViewModel::selectModel,
          modifier = Modifier.padding(top = 8.dp),
        )

        FpAiHero(
          developerName = stringResource(R.string.app_developer),
          modifier = Modifier.padding(top = 20.dp),
        )

        QuickActionRow(
          onAction = { action ->
            if (action == QuickAction.MORE) {
              onModelsClicked()
            } else {
              val matchedTask = findQuickActionTask(action, tasks)
              (matchedTask ?: startupChatTask)?.let(navigateToTaskScreen)
            }
          },
          modifier = Modifier.padding(top = 24.dp, bottom = 28.dp),
        )

        val pagerState = rememberPagerState(pageCount = { sortedCategories.size })
        LaunchedEffect(pagerState.settledPage) {
          selectedCategoryIndex = pagerState.settledPage
        }
        if (sortedCategories.size > 1) {
          Text(
            text = stringResource(R.string.home_explore_features),
            modifier = Modifier.padding(start = 24.dp, bottom = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
          CategoryTabHeader(
            sortedCategories = sortedCategories,
            selectedIndex = selectedCategoryIndex,
            enableAnimation = enableAnimation,
            onCategorySelected = { index ->
              selectedCategoryIndex = index
              scope.launch { pagerState.animateScrollToPage(page = index) }
            },
          )
        }

        TaskList(
          pagerState = pagerState,
          sortedCategories = sortedCategories,
          tasksByCategories = tasksByCategory,
          enableAnimation = enableAnimation,
          navigateToTaskScreen = navigateToTaskScreen,
        )

        Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 16.dp))
      }
    }
  }
}

@Composable
private fun FpAiTopBar(onMenuClick: () -> Unit, onModelsClick: () -> Unit) {
  val browseModelsLabel = stringResource(R.string.drawer_models_label)
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .statusBarsPadding()
        .height(68.dp)
        .background(Color.Black)
        .padding(horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) {
      Icon(
        imageVector = Icons.Rounded.Menu,
        contentDescription = stringResource(R.string.cd_menu),
        tint = Color.White,
      )
    }
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Image(
        painter = painterResource(R.drawable.logo),
        contentDescription = null,
        modifier = Modifier.size(44.dp),
      )
      Text(
        text = stringResource(R.string.app_name),
        color = Color.White,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
      )
    }
    IconButton(
      onClick = onModelsClick,
      modifier = Modifier.size(48.dp).semantics { contentDescription = browseModelsLabel },
    ) {
      Icon(
        imageVector = Icons.Rounded.WorkspacePremium,
        contentDescription = null,
        tint = Color(0xFF28C7FF),
      )
    }
  }
}

@Composable
private fun ModelPicker(
  models: List<Model>,
  selectedModel: Model?,
  onModelSelected: (Model) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
    Row(
      modifier =
        Modifier.clip(RoundedCornerShape(32.dp))
          .background(Color(0xE6050B14))
          .border(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(listOf(Color(0xFF0877E8), Color(0xFF23D7FF))),
            shape = RoundedCornerShape(32.dp),
          )
          .clickable { expanded = true }
          .padding(horizontal = 18.dp, vertical = 11.dp)
          .semantics(mergeDescendants = true) { role = Role.Button },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Inventory2,
        contentDescription = null,
        tint = Color(0xFF24C8FF),
        modifier = Modifier.size(23.dp),
      )
      Text(
        text = selectedModel?.let(::fpModelDisplayName) ?: stringResource(R.string.home_choose_model),
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
      )
      Icon(
        imageVector = Icons.Rounded.KeyboardArrowDown,
        contentDescription = null,
        tint = Color(0xFF9CEBFF),
        modifier = Modifier.size(24.dp),
      )
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.heightIn(max = 360.dp).background(Color(0xFF08111E)),
    ) {
      models.forEach { model ->
        DropdownMenuItem(
          text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(fpModelDisplayName(model), color = Color.White)
              if (model.downloadInfo.sizeInBytes > 0) {
                Text(
                  text =
                    if (model.downloadInfo.sizeInBytes >= 1_000_000_000L) {
                      "${model.downloadInfo.sizeInBytes / 1_000_000_000L} GB"
                    } else {
                      "${model.downloadInfo.sizeInBytes / 1_000_000L} MB"
                    },
                  color = Color(0xFF91A9C3),
                  style = MaterialTheme.typography.labelSmall,
                )
              }
            }
          },
          onClick = {
            onModelSelected(model)
            expanded = false
          },
        )
      }
    }
  }
}

private fun fpModelDisplayName(model: Model): String =
  model.displayName.ifBlank { model.name }

@Composable
private fun FpAiHero(developerName: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Image(
      painter = painterResource(R.drawable.logo),
      contentDescription = stringResource(R.string.app_name),
      modifier = Modifier.size(196.dp),
    )
    Text(
      text = "FP AI",
      color = Color.White,
      style =
        MaterialTheme.typography.displaySmall.copy(
          fontSize = 48.sp,
          fontStyle = FontStyle.Italic,
          fontWeight = FontWeight.Light,
          letterSpacing = 5.sp,
        ),
    )
    Text(
      text = developerName,
      modifier = Modifier.padding(top = 8.dp),
      color = Color(0xFF75D9FF),
      style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.2.sp),
      textAlign = TextAlign.Center,
    )
    Box(
      modifier =
        Modifier.fillMaxWidth(0.82f)
          .padding(top = 18.dp)
          .height(1.dp)
          .background(
            Brush.horizontalGradient(
              listOf(Color.Transparent, Color(0xFF0877E8), Color(0xFF43DFFF), Color(0xFF0877E8), Color.Transparent)
            )
          )
    )
  }
}

private enum class QuickAction {
  CODING,
  IMAGE,
  WRITE,
  GAME_DEV,
  MORE,
}

@Composable
private fun QuickActionRow(onAction: (QuickAction) -> Unit, modifier: Modifier = Modifier) {
  val actions =
    listOf(
      QuickAction.CODING to (R.string.home_action_coding to Icons.Rounded.Code),
      QuickAction.IMAGE to (R.string.home_action_image to Icons.Rounded.Image),
      QuickAction.WRITE to (R.string.home_action_write to Icons.Rounded.Article),
      QuickAction.GAME_DEV to (R.string.home_action_game_dev to Icons.Rounded.SportsEsports),
      QuickAction.MORE to (R.string.home_action_more to Icons.Rounded.GridView),
    )
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    actions.forEach { (action, labelAndIcon) ->
      val (labelRes, icon) = labelAndIcon
      Column(
        modifier =
          Modifier.weight(1f)
            .height(78.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF07111F), Color(0xFF03070D))))
            .border(1.dp, Color(0xFF17365D), RoundedCornerShape(22.dp))
            .clickable { onAction(action) }
            .padding(horizontal = 3.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color(0xFF16BFFF),
          modifier = Modifier.size(27.dp),
        )
        Text(
          text = stringResource(labelRes),
          color = Color.White,
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp, stepSize = 1.sp),
        )
      }
    }
  }
}

private fun findQuickActionTask(action: QuickAction, tasks: List<Task>): Task? {
  val terms =
    when (action) {
      QuickAction.CODING -> listOf("code", "coding")
      QuickAction.IMAGE -> listOf("image", "photo")
      QuickAction.WRITE -> listOf("writing", "write", "text")
      QuickAction.GAME_DEV -> listOf("game")
      QuickAction.MORE -> return null
    }
  return tasks.firstOrNull { task ->
    val searchable = "${task.id} ${task.label} ${task.shortDescription}".lowercase()
    terms.any(searchable::contains)
  }
}

@Composable
private fun FpPromptComposer(
  value: String,
  onValueChange: (String) -> Unit,
  onAttachClick: () -> Unit,
  onVoiceClick: () -> Unit,
  onSendClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(Color.Black)
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .border(
          width = 1.5.dp,
          brush = Brush.horizontalGradient(listOf(Color(0xFF12A8FF), Color(0xFF31D8FF), Color(0xFF0877E8))),
          shape = RoundedCornerShape(30.dp),
        )
        .background(Color(0xEE030911), RoundedCornerShape(30.dp))
        .padding(horizontal = 18.dp, vertical = 12.dp),
  ) {
    TextField(
      value = value,
      onValueChange = onValueChange,
      modifier = Modifier.fillMaxWidth(),
      placeholder = {
        Text(
          stringResource(R.string.home_prompt_placeholder),
          color = Color(0xFF8DA8C8),
          style = MaterialTheme.typography.titleMedium,
        )
      },
      maxLines = 3,
      textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
      colors =
        TextFieldDefaults.colors(
          focusedContainerColor = Color.Transparent,
          unfocusedContainerColor = Color.Transparent,
          disabledContainerColor = Color.Transparent,
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
          cursorColor = Color(0xFF31D8FF),
        ),
    )
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onAttachClick,
        modifier = Modifier.size(46.dp).background(Color(0xFF07172B), CircleShape),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.home_attach_action),
          tint = Color.White,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onVoiceClick,
          modifier = Modifier.size(46.dp).background(Color(0xFF07172B), CircleShape),
        ) {
          Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = stringResource(R.string.home_voice_action),
            tint = Color.White,
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        IconButton(
          onClick = onSendClick,
          enabled = value.isNotBlank(),
          modifier =
            Modifier.size(48.dp)
              .background(
                if (value.isNotBlank()) Color(0xFF078DFF) else Color(0xFF16263A),
                CircleShape,
              ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = stringResource(R.string.cd_send_prompt_icon),
            tint = Color.White,
          )
        }
      }
    }
  }
}

@Composable
private fun FpLightingBackdrop(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val width = size.width
    val height = size.height
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x19006DFF), Color.Transparent),
          center = Offset(width * 0.5f, height * 0.42f),
          radius = width * 0.62f,
        )
    )

    val curves =
      listOf(
        Path().apply {
          moveTo(-width * 0.08f, height * 0.12f)
          cubicTo(width * 0.02f, height * 0.22f, width * 0.02f, height * 0.31f, width * 0.25f, height * 0.39f)
        },
        Path().apply {
          moveTo(width * 1.08f, height * 0.29f)
          cubicTo(width * 0.98f, height * 0.38f, width * 0.94f, height * 0.44f, width * 0.76f, height * 0.52f)
        },
        Path().apply {
          moveTo(-width * 0.08f, height * 0.69f)
          cubicTo(width * 0.04f, height * 0.78f, width * 0.13f, height * 0.79f, width * 0.29f, height * 0.91f)
        },
        Path().apply {
          moveTo(width * 1.08f, height * 0.68f)
          cubicTo(width * 0.95f, height * 0.78f, width * 0.9f, height * 0.82f, width * 0.74f, height * 0.92f)
        },
      )
    curves.forEachIndexed { index, path ->
      val glow = if (index % 2 == 0) Color(0x40318DFF) else Color(0x4031BFFF)
      drawPath(path, glow, style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round))
      drawPath(path, Color(0xB2088CFF), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
      drawPath(path, Color(0xCC45DFFF), style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round))
    }
  }
}

@Composable
private fun CategoryTabHeader(
  sortedCategories: List<CategoryInfo>,
  selectedIndex: Int,
  enableAnimation: Boolean,
  onCategorySelected: (Int) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()

  val progress =
    if (!enableAnimation) 1f
    else
      rememberDelayedAnimationProgress(
        initialDelay = TASK_LIST_ANIMATION_START,
        animationDurationMs = CONTENT_COMPOSABLES_ANIMATION_DURATION,
        animationLabel = "task card animation",
      )

  LazyRow(
    state = listState,
    modifier =
      Modifier.fillMaxWidth().padding(bottom = 32.dp).graphicsLayer {
        alpha = progress
        translationY = (CONTENT_COMPOSABLES_OFFSET_Y.dp * (1 - progress)).toPx()
      },
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "spacer_start") { Spacer(modifier = Modifier.width(8.dp)) }
    itemsIndexed(items = sortedCategories) { index, category ->
      Row(
        modifier =
          Modifier.height(40.dp)
            .clip(CircleShape)
            .background(
              color =
                if (selectedIndex == index) MaterialTheme.customColors.tabHeaderBgColor
                else Color.Transparent
            )
            .selectable(
              selected = (selectedIndex == index),
              role = Role.Tab,
              onClick = {
                onCategorySelected(index)

                // Scroll to clicked item when the item is not fully inside view.
                scope.launch {
                  val visibleItems = listState.layoutInfo.visibleItemsInfo
                  val targetItem = visibleItems.find {
                    // +1 because the first item is the item keyed at spacer_start.
                    it.index == index + 1
                  }
                  if (
                    targetItem == null ||
                      targetItem.offset < 0 ||
                      targetItem.offset + targetItem.size > listState.layoutInfo.viewportSize.width
                  ) {
                    listState.animateScrollToItem(index = index)
                  }
                }
              },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          getCategoryLabel(context = context, category = category),
          modifier = Modifier.padding(horizontal = 16.dp),
          style = MaterialTheme.typography.labelLarge,
          color =
            if (selectedIndex == index) Color.White else Color(0xFF9FB5D0),
        )
      }
    }
    item(key = "spacer_end") { Spacer(modifier = Modifier.width(8.dp)) }
  }
}

@Composable
private fun TaskList(
  pagerState: PagerState,
  sortedCategories: List<CategoryInfo>,
  tasksByCategories: Map<String, List<Task>>,
  enableAnimation: Boolean,
  navigateToTaskScreen: (Task) -> Unit,
) {
  // Model list animation:
  //
  // 1.  Slide Up: The entire column of task cards translates upwards,
  // 2.  Fade in one by one: The task card fade in one by one. See TaskCard for details.
  val progress =
    if (!enableAnimation) {
      1f
    } else {
      rememberDelayedAnimationProgress(
        initialDelay = TASK_LIST_ANIMATION_START,
        animationDurationMs = CONTENT_COMPOSABLES_ANIMATION_DURATION,
        animationLabel = "task card animation",
      )
    }

  // Tracks when the initial animation is done.
  //
  var initialAnimationDone by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    // Use 5 iterations to make sure all visible task cards are animated.
    delay(((TASK_CARD_ANIMATION_DURATION + TASK_CARD_ANIMATION_DELAY_OFFSET) * 5).toLong())
    initialAnimationDone = true
  }

  HorizontalPager(
    state = pagerState,
    verticalAlignment = Alignment.Top,
    contentPadding = PaddingValues(horizontal = 20.dp),
  ) { pageIndex ->
    val tasks = tasksByCategories[sortedCategories[pageIndex].id].orEmpty()
    Column(
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier =
        Modifier.fillMaxWidth().padding(4.dp).graphicsLayer {
          translationY = (CONTENT_COMPOSABLES_OFFSET_Y.dp * (1 - progress)).toPx()
        },
    ) {
      for (i in tasks.indices step 2) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // First item in the row
          TaskCard(
            task = tasks[i],
            index = i,
            animate =
              (pageIndex == 0 || pageIndex == 1) && !initialAnimationDone && enableAnimation,
            onClick = { navigateToTaskScreen(tasks[i]) },
            modifier = Modifier.weight(1f),
            square = true,
          )

          // Second item in the row, if it exists
          if (i + 1 < tasks.size) {
            TaskCard(
              task = tasks[i + 1],
              index = i + 1,
              animate =
                (pageIndex == 0 || pageIndex == 1) && !initialAnimationDone && enableAnimation,
              onClick = { navigateToTaskScreen(tasks[i + 1]) },
              modifier = Modifier.weight(1f),
              square = true,
            )
          } else {
            // Add a spacer to fill the remaining space if there's only one item in the last row
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun TaskCard(
  task: Task,
  index: Int,
  animate: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  description: String = "",
  square: Boolean = false,
) {
  // Observes the model count and updates the model count label with a fade-in/fade-out animation
  // whenever the count changes.
  val modelCount by remember {
    derivedStateOf {
      val trigger = task.updateTrigger.value
      if (trigger >= 0) {
        task.models.size
      } else {
        0
      }
    }
  }
  val modelCountLabel =
    pluralStringResource(R.plurals.task_card_models_count, modelCount, modelCount)
  var curModelCountLabel by remember { mutableStateOf("") }
  var modelCountLabelVisible by remember { mutableStateOf(true) }

  LaunchedEffect(modelCountLabel) {
    if (curModelCountLabel.isEmpty()) {
      curModelCountLabel = modelCountLabel
    } else {
      modelCountLabelVisible = false
      delay(TASK_COUNT_ANIMATION_DURATION.toLong())
      curModelCountLabel = modelCountLabel
      modelCountLabelVisible = true
    }
  }

  // Task card animation:
  //
  // This animation makes the task cards appear with a delayed fade-in effect. Each card will become
  // visible sequentially, starting after an initial delay and then with an additional offset for
  // subsequent cards.
  val progress =
    if (animate)
      rememberDelayedAnimationProgress(
        initialDelay = TASK_LIST_ANIMATION_START + index * TASK_CARD_ANIMATION_DELAY_OFFSET,
        animationDurationMs = TASK_CARD_ANIMATION_DURATION,
        animationLabel = "task card animation",
      )
    else 1f

  val descText = if (description.isNotEmpty()) description else task.shortDescription
  val baseCbTask = stringResource(R.string.cd_task_card, task.label, task.models.size)
  val cbTask = if (descText.isNotEmpty()) "$baseCbTask, $descText" else baseCbTask
  Card(
    modifier =
      modifier
        .clip(RoundedCornerShape(24.dp))
        .clickable(onClick = onClick)
        .graphicsLayer { alpha = progress }
        .semantics(mergeDescendants = true) {
          contentDescription = cbTask
          role = Role.Button
        },
    colors = CardDefaults.cardColors(containerColor = Color(0xE808101B)),
  ) {
    if (square) {
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        TaskIcon(task = task, width = 40.dp)
        Column() {
          Text(
            curModelCountLabel,
            color = Color(0xFF9FB5D0),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          )
          // Reserve two lines for the label so all grid tiles share the same height, even when a
          // long label (e.g. "Instant Media Search") wraps.
          Text(
            task.label,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            minLines = 2,
            maxLines = 2,
          )
          Text(
            task.shortDescription,
            color = Color(0xFF9FB5D0),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 14.sp),
            minLines = 2,
            maxLines = 2,
            autoSize =
              TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 12.sp, stepSize = 1.sp),
          )
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Icon.
        TaskIcon(task = task, width = 40.dp)

        // Title and description.
        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              task.label,
              color = Color.White,
              style = MaterialTheme.typography.titleMedium,
            )
            if (task.newFeature) {
              Box(
                modifier =
                  Modifier.offset(y = (-6).dp, x = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.customColors.newFeatureContainerColor)
                    .padding(horizontal = 12.dp)
                    .height(26.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  stringResource(R.string.new_badge),
                  color = MaterialTheme.customColors.newFeatureTextColor,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
          Text(
            description,
            color = Color(0xFF9FB5D0),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 15.sp),
          )
        }
      }
    }
  }
}

private fun getCategoryLabel(context: Context, category: CategoryInfo): String {
  val stringRes = category.labelStringRes
  val label = category.label
  if (stringRes != null) {
    return context.getString(stringRes)
  } else if (label != null) {
    return label
  }
  return context.getString(R.string.category_unlabeled)
}
