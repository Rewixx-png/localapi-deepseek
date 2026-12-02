package dev.localapi.deepseek.ui

import dev.localapi.deepseek.AppScreen
import dev.localapi.deepseek.AppState
import dev.localapi.deepseek.ChatMessage
import dev.localapi.deepseek.ChatSummaryItem
import dev.localapi.deepseek.InstructionValidationError
import dev.localapi.deepseek.SandboxNotice
import dev.localapi.deepseek.SaveInstructionOutcome
import dev.localapi.deepseek.SavedInstruction
import dev.localapi.deepseek.SavedInstructionStore
import dev.localapi.deepseek.SettingsPane
import dev.localapi.deepseek.ToolBlockData

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val PARTIAL_DIRECTIVE_RE = Regex(
    "(?:`\\s*)?\\[\\[(?:EXEC|SEND|BROWSER|BROWSE):[\\s\\S]*$",
    RegexOption.IGNORE_CASE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(state: AppState) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    var showSystemSheet by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<ChatSummaryItem?>(null) }
    var stickToBottom by remember(state.currentChatId) { mutableStateOf(true) }
    val viewportTopWindowY = remember { mutableFloatStateOf(0f) }

    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 16 } }
    val canScrollDown by remember { derivedStateOf { listState.canScrollForward } }
    val itemGap = if (state.compact) 10.dp else 14.dp

    val contextTokens = remember(
        state.messages.size,
        state.composerDraft,
        state.systemPrompt,
        state.agentMode,
        state.agentFiles.size,
        state.streamContent.length,
        state.streamReasoning.length,
        state.sandboxState.running
    ) {
        state.estimateContextTokens()
    }

    BackHandler(enabled = drawerState.isOpen || showSystemSheet) {
        if (showSystemSheet) showSystemSheet = false
        else if (drawerState.isOpen) scope.launch { drawerState.close() }
    }

    LaunchedEffect(listState.isScrollInProgress, canScrollDown) {
        if (!canScrollDown) {
            stickToBottom = true
        } else if (listState.isScrollInProgress) {
            stickToBottom = false
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.lastOrNull()?.role == "user") {
            stickToBottom = true
        }
    }

    LaunchedEffect(
        state.messages.size,
        state.streaming,
        state.streamContent.length,
        state.streamReasoning.length
    ) {
        val total = state.messages.size + if (state.streaming) 1 else 0
        if (total > 0 && stickToBottom) {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (lastVisible < total - 1) {
                listState.scrollToItem(total - 1)
            }
            listState.scrollBy(10_000f)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.widthIn(max = 330.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxHeight().padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Local API DeepSeek", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        IconButton(onClick = { scope.launch { drawerState.close() } }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Закрыть")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    ExtendedFloatingActionButton(
                        onClick = {
                            scope.launch { drawerState.close() }
                            state.newDraftChat(state.agentMode)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(if (state.agentMode) "Новый чат агента" else "Новый чат") }
                    )

                    Spacer(Modifier.height(10.dp))
                    NavigationDrawerItem(
                        selected = state.agentMode,
                        onClick = {
                            scope.launch { drawerState.close() }
                            state.setAgentModeEnabled(!state.agentMode)
                        },
                        icon = { Icon(Icons.Rounded.SmartToy, contentDescription = null) },
                        label = { Text(if (state.agentMode) "Перейти в обычные чаты" else "Режим агента (Ubuntu)") }
                    )

                    Spacer(Modifier.height(14.dp))
                    Text(
                        if (state.agentMode) "ЧАТЫ АГЕНТА" else "ИСТОРИЯ ЧАТОВ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (state.chatList.isEmpty()) {
                            item {
                                Text(
                                    if (state.agentMode) "Чатов агента пока нет." else "История пуста.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            itemsIndexed(state.chatList, key = { _, item -> item.id }) { _, item ->
                                val selected = item.id == state.currentChatId
                                NavigationDrawerItem(
                                    selected = selected,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        state.loadChat(item.id)
                                    },
                                    label = {
                                        Column {
                                            Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${AppState.timeAgo(item.updatedAt)} · ${item.messageCount} сообщ.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    badge = {
                                        IconButton(onClick = { deleteCandidate = item }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Удалить", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            state.settingsReturn = AppScreen.CHAT
                            state.settingsPane = SettingsPane.ROOT
                            state.screen = AppScreen.SETTINGS
                        },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text("Настройки") },
                        badge = {
                            if (state.appVersion.isNotEmpty()) {
                                Text("v${state.appVersion}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                val topColor by animateColorAsState(
                    if (isScrolled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(220),
                    label = "topbar_bg"
                )
                TopAppBar(
                    title = {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    focus.clearFocus()
                                    state.showModelSheet = true
                                }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                        ) {
                            AnimatedContent(
                                targetState = state.currentChatTitle,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                                label = "chat_title_anim"
                            ) { title ->
                                Text(
                                    title,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    state.modelShortLabel(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                                if (state.thinking) {
                                    Icon(
                                        Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                if (state.search) {
                                    Icon(
                                        Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    "· ≈ ${formatSpaceInt(contextTokens)} ток.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            focus.clearFocus()
                            state.refreshChats()
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Чаты")
                        }
                    },
                    actions = {
                        val hasInstruction = state.systemPrompt.isNotBlank()
                        IconButton(onClick = {
                            focus.clearFocus()
                            showSystemSheet = true
                        }) {
                            Box {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = "Параметры чата",
                                    tint = if (hasInstruction) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (hasInstruction) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .border(1.5.dp, topColor, CircleShape)
                                    )
                                }
                            }
                        }
                        FilledTonalIconButton(
                            onClick = { state.newDraftChat(state.agentMode) },
                            modifier = Modifier.padding(end = 6.dp).size(38.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Новый чат", modifier = Modifier.size(20.dp))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = topColor)
                )
            },
            bottomBar = {
                ChatComposerBar(state = state)
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(visible = !state.online) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Нет доступа к интернету", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                TextButton(onClick = { state.setOnlineEnabled(true) }) {
                                    Text("Включить", color = MaterialTheme.colorScheme.onErrorContainer)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.agentMode) {
                        AgentDockStrip(state)
                    }

                    if (state.messages.isEmpty() && !state.streaming) {
                        EmptyChatHero(
                            state = state,
                            onOpenOptions = {
                                focus.clearFocus()
                                showSystemSheet = true
                            },
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    viewportTopWindowY.floatValue = coords.positionInWindow().y
                                },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(itemGap)
                        ) {
                            itemsIndexed(
                                items = state.messages,
                                key = { _, it -> it.uid },
                                contentType = { _, it -> it.role }
                            ) { index, msg ->
                                val prevRole = if (index > 0) state.messages[index - 1].role else null
                                val showDividerAbove = index > 0 && (
                                    msg.role == "user" || (msg.role == "assistant" && prevRole == "user")
                                )
                                val isLastMsg = index == state.messages.lastIndex

                                Column(modifier = Modifier.fillMaxWidth().animateItem()) {
                                    if (showDividerAbove) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(bottom = itemGap),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    }
                                    when (msg.role) {
                                        "user" -> UserMessageBlock(msg, state)
                                        "tool" -> msg.toolBlock?.let {
                                            ToolExecutionCard(it, onStop = { state.cancelAgentExec() })
                                        }
                                        "notice" -> msg.notice?.let { SandboxNoticeRow(it) }
                                        else -> AssistantMessageBlock(
                                            m = msg,
                                            state = state,
                                            streaming = false,
                                            isLatest = isLastMsg && !state.streaming,
                                            viewportTopProvider = { viewportTopWindowY.floatValue },
                                            scrollTickProvider = { listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset }
                                        )
                                    }
                                }
                            }
                            if (state.streaming) {
                                item(key = "streaming_assistant", contentType = "streaming") {
                                    val prevIsUser = state.messages.lastOrNull()?.role == "user"
                                    Column(modifier = Modifier.fillMaxWidth().animateItem()) {
                                        if (prevIsUser) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(bottom = itemGap),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            )
                                        }
                                        AssistantMessageBlock(
                                            m = ChatMessage(
                                                uid = -1L,
                                                role = "assistant",
                                                content = state.streamContent,
                                                reasoning = state.streamReasoning
                                            ),
                                            state = state,
                                            streaming = true,
                                            isLatest = true,
                                            viewportTopProvider = { viewportTopWindowY.floatValue },
                                            scrollTickProvider = { listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = canScrollDown,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 2 } + scaleIn(
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    ),
                    exit = fadeOut(tween(150)) + slideOutVertically { it / 2 } + scaleOut(),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                ) {
                    val fabContainer by animateColorAsState(
                        if (state.streaming) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                        label = "scroll_fab_bg"
                    )
                    val fabContent by animateColorAsState(
                        if (state.streaming) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                        label = "scroll_fab_fg"
                    )
                    SmallFloatingActionButton(
                        onClick = {
                            stickToBottom = true
                            val last = (state.messages.size + if (state.streaming) 1 else 0) - 1
                            if (last >= 0) {
                                scope.launch {
                                    listState.animateScrollToItem(last)
                                    listState.scrollBy(10_000f)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        containerColor = fabContainer,
                        contentColor = fabContent
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Вниз")
                    }
                }
            }
        }
    }

    if (showSystemSheet) {
        ChatOptionsSheet(state = state, onDismiss = { showSystemSheet = false })
    }

    deleteCandidate?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Удалить чат?") },
            text = { Text("«${item.title}» и все сообщения будут удалены.") },
            confirmButton = {
                TextButton(onClick = {
                    state.deleteChat(item.id)
                    deleteCandidate = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun AgentDockStrip(state: AppState) {
    val sb = state.sandboxState
    val pulseTransition = rememberInfiniteTransition(label = "sb_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )
    val sbInteraction = remember { MutableInteractionSource() }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Агент · /workspace", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (state.agentFiles.isEmpty()) "ZIP прикрепляется скрепкой"
                        else "${state.agentFiles.count { it.selected }} из ${state.agentFiles.size} файлов в контексте",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val dotColor = when {
                    sb.installing -> Color(0xFFFFCB6B)
                    sb.running -> Color(0xFF5EE68A)
                    sb.installed -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                }
                val sbText = when {
                    sb.installing -> "Загрузка ${sb.progressPercent.coerceAtLeast(0)}%"
                    sb.running -> "Ubuntu · вкл"
                    sb.installed -> "Ubuntu · готова"
                    else -> "Ubuntu · скачать"
                }
                Surface(
                    onClick = { state.refreshSandbox(); state.showSandboxSheet = true },
                    interactionSource = sbInteraction,
                    modifier = Modifier.springBounce(sbInteraction),
                    shape = CircleShape,
                    color = if (sb.running) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .alpha(if (sb.running || sb.installing) pulseAlpha else 1f)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            sbText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sb.running) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = { state.openTerminal() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Terminal, contentDescription = "Терминал", modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = { state.refreshAgentRoot(); state.showWorkspaceSheet = true }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Folder, contentDescription = "Workspace", modifier = Modifier.size(19.dp))
                }
            }
        }

        AnimatedVisibility(visible = state.agentFiles.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.agentFiles.forEach { f ->
                    val fInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { state.toggleAgentFile(f.name) },
                        interactionSource = fInteraction,
                        shape = RoundedCornerShape(12.dp),
                        color = if (f.selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .springBounce(fInteraction)
                            .border(
                                1.dp,
                                if (f.selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                (if (f.selected) "✓ " else "") + f.name,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 170.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                AppState.formatFileSize(f.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { state.deleteAgentFile(f.name) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Удалить", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyChatHero(state: AppState, onOpenOptions: () -> Unit, modifier: Modifier = Modifier) {
    val activeInstruction = state.activeSavedInstruction()
    val suggestions = if (state.agentMode) {
        listOf("Проверь, что лежит в /workspace", "Запусти диагностику окружения", "Установи утилиты через install-base")
    } else {
        listOf("Объясни сложную тему простыми словами", "Напиши быстрый скрипт на Python", "Сделай план проекта по шагам")
    }
    val heroPulse = rememberInfiniteTransition(label = "hero_breathe")
    val iconScale by heroPulse.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "hero_scale"
    )
    Column(
        modifier = modifier.padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .scale(iconScale)
                .size(74.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (state.agentMode) Icons.Rounded.SmartToy else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            if (state.agentMode) "Агент Ubuntu готов" else "Начните диалог",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (state.agentMode) "Отдельная история · QEMU песочница + браузер"
            else "${state.modelShortLabel()} · ${if (state.thinking) "рассуждения включены" else "быстрый режим"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (state.systemPrompt.isNotBlank() || state.savedInstructions.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            val pillLabel = when {
                activeInstruction != null -> "Инструкция: ${activeInstruction.name}"
                state.systemPrompt.isNotBlank() -> "Системная инструкция активна"
                else -> "Инструкции (${state.savedInstructions.size})"
            }
            TonalActionPill(
                label = pillLabel,
                icon = Icons.Rounded.Tune,
                active = state.systemPrompt.isNotBlank(),
                onClick = onOpenOptions
            )
        }
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            suggestions.forEach { hint ->
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { state.sendMessage(hint) },
                    interactionSource = interaction,
                    modifier = Modifier.springBounce(interaction),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            if (state.agentMode) Icons.Rounded.Terminal else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserMessageBlock(m: ChatMessage, state: AppState) {
    val scale = LocalTextScale.current
    val timeText = remember(m.ts) { AppState.formatTimeShort(m.ts) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "User",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "• $timeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (m.images.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp).horizontalScroll(rememberScrollState())
            ) {
                m.images.forEach { dataUrl ->
                    val bmp by produceState<ImageBitmap?>(
                        initialValue = state.getCachedImageBitmap(dataUrl),
                        key1 = dataUrl
                    ) {
                        if (value == null) {
                            state.decodeImageBitmapAsync(dataUrl) { value = it }
                        }
                    }
                    bmp?.let { image ->
                        Image(
                            bitmap = image,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { state.previewImageDataUrl = dataUrl }
                        )
                    }
                }
            }
        }

        if (m.content.isNotEmpty()) {
            SelectionContainer {
                Text(
                    m.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (15.5f * scale).sp,
                        lineHeight = (22.5f * scale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun AssistantMessageBlock(
    m: ChatMessage,
    state: AppState,
    streaming: Boolean,
    isLatest: Boolean,
    viewportTopProvider: () -> Float,
    scrollTickProvider: () -> Int
) {
    val scale = LocalTextScale.current
    var reasoningOpen by remember(m.uid) { mutableStateOf(false) }
    var copiedMsg by remember(m.uid) { mutableStateOf(false) }
    val timeText = remember(m.ts) { AppState.formatTimeShort(m.ts) }
    val shownText = remember(m.content, state.agentMode, streaming) {
        if (state.agentMode) {
            val cleaned = AppState.stripDirectives(m.content)
            if (streaming) cleaned.replace(PARTIAL_DIRECTIVE_RE, "").trim() else cleaned
        } else {
            m.content
        }
    }
    val browseQuery = remember(m.content, state.agentMode, streaming) {
        if (!streaming && state.agentMode) AppState.extractBrowse(m.content) else ""
    }
    val mediaBitmaps by produceState<List<Pair<String, ImageBitmap>>>(
        initialValue = if (!streaming && state.agentMode) state.getCachedAgentMedia(m.content).orEmpty() else emptyList(),
        key1 = m.content,
        key2 = state.currentChatId,
        key3 = streaming
    ) {
        if (!streaming && state.agentMode) {
            state.loadAgentMediaBitmapsAsync(m.content) { value = it }
        } else {
            value = emptyList()
        }
    }
    val chevronRot by animateFloatAsState(if (reasoningOpen) 180f else 0f, ExpressiveSpring, label = "reas_chev")

    LaunchedEffect(copiedMsg) {
        if (copiedMsg) {
            delay(1400)
            copiedMsg = false
        }
    }

    val stageLabel = when {
        !streaming -> ""
        state.streamStage == "uploading" -> "Загрузка…"
        state.search && state.streamStage == "searching" && state.streamReasoning.isEmpty() && state.streamContent.isEmpty() -> "Поиск в интернете…"
        state.streamReasoning.isNotEmpty() && state.streamContent.isEmpty() -> "Думает…"
        state.streamStage == "reasoning" && state.streamContent.isEmpty() -> "Думает…"
        else -> "Пишет…"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text("Model", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.width(6.dp))
            Text(
                "• $timeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Text(
                    state.modelShortLabel(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (streaming) {
                Spacer(Modifier.width(8.dp))
                ExpressiveLoader(size = 15.dp)
                Spacer(Modifier.width(6.dp))
                AnimatedContent(
                    targetState = stageLabel,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically { it / 3 }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically { -it / 3 })
                    },
                    label = "stage_anim"
                ) { lbl ->
                    Text(
                        lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (m.reasoning.isNotEmpty()) {
            val activelyThinking = streaming && shownText.isEmpty()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 420f))
                    .padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { reasoningOpen = !reasoningOpen }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp).rotate(chevronRot),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        val headerText = when {
                            activelyThinking -> "Размышления · думает…"
                            m.reasoningMs > 0 -> "Размышления · ${AppState.formatDuration(m.reasoningMs)}"
                            else -> "Размышления"
                        }
                        Text(
                            headerText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        if (activelyThinking) {
                            ExpressiveLoader(size = 12.dp)
                        }
                    }
                    AnimatedVisibility(visible = reasoningOpen) {
                        SelectionContainer {
                            Text(
                                m.reasoning,
                                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = (13f * scale).sp, lineHeight = (19f * scale).sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (shownText.isNotEmpty() || (streaming && m.reasoning.isEmpty())) {
            MarkdownMessageContent(
                rawText = shownText,
                textScale = scale,
                streaming = streaming,
                onCopy = { state.copyText(it) },
                onOpenUrl = { state.openUrl(it) },
                onPreviewHtml = { state.hostActions?.openHtmlPreview(it) },
                viewportTopProvider = viewportTopProvider,
                scrollTickProvider = scrollTickProvider
            )
        }

        mediaBitmaps.forEach { (_, bmp) ->
            Spacer(Modifier.height(8.dp))
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(RoundedCornerShape(16.dp))
            )
        }

        if (browseQuery.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            TonalActionPill(
                label = "Открыть в браузере: $browseQuery",
                icon = Icons.Rounded.Public,
                onClick = { state.openUrl(AppState.browserBrowseUrl(browseQuery)) }
            )
        }

        if (!streaming && m.sources.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ИСТОЧНИКИ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    m.sources.forEach { s ->
                        Text(
                            s.title.ifEmpty { s.url },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { state.openUrl(s.url) }
                        )
                    }
                }
            }
        }

        m.error?.let { err ->
            Spacer(Modifier.height(6.dp))
            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        if (!streaming && !m.hasToolCall && (shownText.isNotEmpty() || m.cancelled)) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (shownText.isNotEmpty()) {
                    val copyInteraction = remember { MutableInteractionSource() }
                    val copyBg by animateColorAsState(
                        if (copiedMsg) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = "msg_copy_bg"
                    )
                    val copyFg by animateColorAsState(
                        if (copiedMsg) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "msg_copy_fg"
                    )
                    Surface(
                        onClick = {
                            state.copyText(shownText)
                            copiedMsg = true
                        },
                        interactionSource = copyInteraction,
                        modifier = Modifier.springBounce(copyInteraction),
                        shape = CircleShape,
                        color = copyBg,
                        contentColor = copyFg
                    ) {
                        AnimatedContent(
                            targetState = copiedMsg,
                            transitionSpec = {
                                (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (fadeOut(tween(110)) + scaleOut(targetScale = 0.92f))
                            },
                            label = "msg_copy_anim"
                        ) { isCopied ->
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    if (isCopied) "Скопировано" else "Копировать",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
                if (isLatest && !state.streaming) {
                    TonalActionPill(
                        label = "Повторить",
                        icon = Icons.Rounded.Refresh,
                        onClick = { state.regenerateLast() }
                    )
                }
                if (m.elapsedMs > 0) {
                    Text(
                        AppState.formatDuration(m.elapsedMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (m.tokPerSec > 0) {
                    Text(
                        "${String.format(Locale.forLanguageTag("ru"), "%.0f", m.tokPerSec)} tok/s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (m.cancelled) {
                    Text("Остановлено", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ToolExecutionCard(tb: ToolBlockData, onStop: () -> Unit = {}) {
    var open by remember(tb.id) { mutableStateOf(tb.running) }
    val ok = tb.exitCode == "0"
    val chevronRot by animateFloatAsState(if (open) 180f else 0f, ExpressiveSpring, label = "tool_chev")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E1318),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 420f))
            .border(1.dp, Color(0xFF252D37), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = Color(0xFF8B949E),
                    modifier = Modifier.size(18.dp).rotate(chevronRot)
                )
                Spacer(Modifier.width(6.dp))
                Text(tb.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color(0xFF7BD88F))
                Spacer(Modifier.weight(1f))
                if (tb.running) {
                    ExpressiveLoader(size = 14.dp, color = Color(0xFF7BD88F), containerColor = Color(0xFF1A2B22))
                    Spacer(Modifier.width(6.dp))
                    Text("выполняется…", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8B949E))
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onStop,
                        shape = CircleShape,
                        color = Color(0xFF421A1D)
                    ) {
                        Text(
                            "Стоп",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF9B9B)
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = if (ok) Color(0xFF173A26) else Color(0xFF421A1D)
                    ) {
                        Text(
                            if (tb.exitCode == "—") "прервано" else "exit ${tb.exitCode}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ok) Color(0xFF7BD88F) else Color(0xFFFF9B9B)
                        )
                    }
                }
            }
            AnimatedVisibility(visible = open) {
                Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                    HorizontalDivider(color = Color(0xFF252D37))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "$ ${tb.command}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color(0xFFE6EDF3)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tb.output.ifEmpty { if (tb.running) "ожидание…" else "(пусто)" },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.5.sp),
                        color = Color(0xFFC9D1D9)
                    )
                }
            }
        }
    }
}

@Composable
private fun SandboxNoticeRow(n: SandboxNotice) {
    val dot = when (n.kind) {
        "started" -> Color(0xFF5EE68A)
        "error" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }
    val time = remember(n.ts) { AppState.formatTimeShort(n.ts) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(7.dp))
        Text("${n.text} · $time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChatComposerBar(state: AppState) {
    val hasInput = state.composerDraft.isNotBlank() || state.pendingAttachments.isNotEmpty()
    val sendRadius by animateDpAsState(
        if (state.streaming) 15.dp else 22.dp,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "send_shape"
    )
    val pillBorderColor by animateColorAsState(
        when {
            state.streaming -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            hasInput -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "composer_border"
    )
    val sendInteraction = remember { MutableInteractionSource() }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(spring(dampingRatio = 0.82f, stiffness = 420f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            AnimatedVisibility(visible = state.pendingAttachments.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.pendingAttachments.forEach { att ->
                        Box(modifier = Modifier.size(64.dp)) {
                            Image(
                                bitmap = att.preview.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { state.previewImageDataUrl = att.dataUrl }
                            )
                            IconButton(
                                onClick = { state.pendingAttachments.remove(att) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Убрать", modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, pillBorderColor, RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    IconButton(
                        onClick = {
                            if (state.agentMode) state.hostActions?.pickAgentZip()
                            else state.hostActions?.pickImages()
                        },
                        enabled = state.online,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            if (state.agentMode) Icons.Rounded.AttachFile else Icons.Rounded.Image,
                            contentDescription = if (state.agentMode) "Прикрепить ZIP" else "Прикрепить фото",
                            tint = if (state.pendingAttachments.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp, max = 140.dp)
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.composerDraft.isEmpty()) {
                            Text(
                                if (state.agentMode) "Задача агенту…" else "Сообщение",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = state.composerDraft,
                            onValueChange = { state.composerDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                        )
                    }

                    AnimatedVisibility(
                        visible = state.streaming || hasInput,
                        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        val fabColor by animateColorAsState(
                            if (state.streaming) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            label = "send_bg"
                        )
                        val fabFg by animateColorAsState(
                            if (state.streaming) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                            label = "send_fg"
                        )
                        Surface(
                            onClick = {
                                if (state.streaming) state.cancelStream()
                                else if (state.online) state.sendMessage()
                            },
                            interactionSource = sendInteraction,
                            enabled = state.streaming || state.online,
                            shape = RoundedCornerShape(sendRadius),
                            color = fabColor,
                            contentColor = fabFg,
                            modifier = Modifier.size(44.dp).springBounce(sendInteraction)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = state.streaming,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.7f) + fadeIn(tween(150))) togetherWith
                                            (scaleOut(targetScale = 0.7f) + fadeOut(tween(110)))
                                    },
                                    label = "send_icon_anim"
                                ) { isStreaming ->
                                    Icon(
                                        if (isStreaming) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = if (isStreaming) "Остановить" else "Отправить",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatOptionsSheet(state: AppState, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val nameFocus = remember { FocusRequester() }
    val contentFocus = remember { FocusRequester() }

    var editorOpen by remember { mutableStateOf(state.savedInstructions.isEmpty()) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var nameDraft by remember { mutableStateOf("") }
    var promptDraft by remember { mutableStateOf(if (state.savedInstructions.isEmpty()) state.systemPrompt else "") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<SavedInstruction?>(null) }

    val activePreset = state.activeSavedInstruction()

    fun openNewEditor(prefillPrompt: String = "") {
        editingId = null
        nameDraft = ""
        promptDraft = prefillPrompt
        nameError = null
        contentError = null
        editorOpen = true
        scope.launch { sheetScroll.animateScrollTo(0) }
    }

    fun openEditEditor(item: SavedInstruction) {
        editingId = item.id
        nameDraft = item.name
        promptDraft = item.content
        nameError = null
        contentError = null
        editorOpen = true
        scope.launch { sheetScroll.animateScrollTo(0) }
    }

    fun closeEditor() {
        editingId = null
        nameDraft = ""
        promptDraft = ""
        nameError = null
        contentError = null
        editorOpen = false
    }

    fun submitEditor() {
        val nErr = SavedInstructionStore.validateName(state.savedInstructions, nameDraft, editingId)
        val cErr = SavedInstructionStore.validateContent(promptDraft)
        nameError = nErr?.message
        contentError = cErr?.message
        if (nErr != null) {
            runCatching { nameFocus.requestFocus() }
            return
        }
        if (cErr != null) {
            runCatching { contentFocus.requestFocus() }
            return
        }
        val isNew = editingId == null
        when (val outcome = state.saveInstruction(nameDraft, promptDraft, editId = editingId, activate = isNew)) {
            is SaveInstructionOutcome.Saved -> closeEditor()
            is SaveInstructionOutcome.Error -> {
                if (outcome.error == InstructionValidationError.EMPTY_CONTENT) {
                    contentError = outcome.error.message
                    runCatching { contentFocus.requestFocus() }
                } else {
                    nameError = outcome.error.message
                    runCatching { nameFocus.requestFocus() }
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(sheetScroll)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Параметры чата", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!state.isWebSession()) {
                    TonalActionPill(
                        label = state.modelShortLabel(),
                        icon = Icons.Rounded.Bolt,
                        active = true,
                        onClick = { onDismiss(); state.showModelSheet = true }
                    )
                }
                TonalActionPill(
                    label = if (state.thinking) "Рассуждения вкл" else "Рассуждения выкл",
                    icon = Icons.Rounded.Bolt,
                    active = state.thinking,
                    onClick = { state.updateThinking(!state.thinking) }
                )
                TonalActionPill(
                    label = "Поиск",
                    icon = Icons.Rounded.Search,
                    active = state.search,
                    onClick = { state.updateSearch(!state.search) }
                )
            }

            if (state.agentMode) {
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        state.showToolsSheet = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Инструменты агента")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Системные инструкции", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = when {
                            activePreset != null -> "Активна: ${activePreset.name}"
                            state.systemPrompt.isNotBlank() -> "Активна (без названия)"
                            else -> "Не выбрана"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.systemPrompt.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TonalActionPill(
                    label = "Новая",
                    icon = Icons.Rounded.Add,
                    active = editorOpen && editingId == null,
                    onClick = {
                        if (editorOpen && editingId == null && state.savedInstructions.isNotEmpty()) {
                            closeEditor()
                        } else {
                            openNewEditor()
                        }
                    }
                )
            }

            if (state.systemPrompt.isNotBlank() && activePreset == null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Текущая инструкция (не сохранена)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { state.clearSystemPrompt() }) {
                                Text("Отключить")
                            }
                        }
                        Text(
                            state.systemPrompt.replace('\n', ' '),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!editorOpen) {
                            FilledTonalButton(
                                onClick = { openNewEditor(prefillPrompt = state.systemPrompt) },
                                shape = CircleShape
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Дать название и сохранить")
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = editorOpen) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (editingId == null) "Новая инструкция" else "Редактирование инструкции",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.savedInstructions.isNotEmpty() || editingId != null) {
                                IconButton(onClick = { closeEditor() }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть редактор", modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { next ->
                                nameDraft = next
                                    .replace('\n', ' ')
                                    .replace('\r', ' ')
                                    .take(SavedInstructionStore.MAX_NAME_LENGTH)
                                nameError = null
                            },
                            modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            label = { Text("Название инструкции *") },
                            placeholder = { Text("Например: Код-ревью, Переводчик, Кратко") },
                            isError = nameError != null,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        nameError ?: "Обязательно укажите название",
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("${nameDraft.trim().length}/${SavedInstructionStore.MAX_NAME_LENGTH}")
                                }
                            }
                        )

                        OutlinedTextField(
                            value = promptDraft,
                            onValueChange = {
                                promptDraft = it
                                contentError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 104.dp, max = 200.dp)
                                .focusRequester(contentFocus),
                            shape = RoundedCornerShape(16.dp),
                            label = { Text("Текст системной инструкции *") },
                            placeholder = { Text("Например: отвечай кратко, по делу и с примерами кода") },
                            isError = contentError != null,
                            supportingText = contentError?.let { err -> { Text(err) } }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.savedInstructions.isNotEmpty() || editingId != null) {
                                TextButton(onClick = { closeEditor() }) {
                                    Text("Отмена")
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = { submitEditor() },
                                shape = CircleShape
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (editingId == null) "Сохранить и выбрать" else "Сохранить")
                            }
                        }
                    }
                }
            }

            if (state.savedInstructions.isNotEmpty()) {
                val totalRows = state.savedInstructions.size + 1
                Column(modifier = Modifier.fillMaxWidth()) {
                    val noneActive = state.systemPrompt.isBlank()
                    SavedInstructionRow(
                        index = 0,
                        count = totalRows,
                        title = "Без инструкции",
                        preview = "Обычный режим без системного промпта",
                        selected = noneActive,
                        onSelect = { if (!noneActive) state.clearSystemPrompt() },
                        onEdit = null,
                        onDelete = null
                    )
                    state.savedInstructions.forEachIndexed { idx, item ->
                        val isSelected = item.id == state.activeInstructionId
                        SavedInstructionRow(
                            index = idx + 1,
                            count = totalRows,
                            title = item.name,
                            preview = item.content.replace('\n', ' '),
                            selected = isSelected,
                            onSelect = { if (!isSelected) state.selectSavedInstruction(item) },
                            onEdit = { openEditEditor(item) },
                            onDelete = { deleteCandidate = item }
                        )
                    }
                }
            } else if (!editorOpen) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Нет сохранённых инструкций",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "Сохраните системную инструкцию с названием, чтобы быстро выбирать её для чатов.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(onClick = { openNewEditor() }, shape = CircleShape) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Создать инструкцию")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    deleteCandidate?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Удалить инструкцию?") },
            text = { Text("Инструкция «${item.name}» будет удалена из сохранённых.") },
            confirmButton = {
                TextButton(onClick = {
                    if (editingId == item.id) closeEditor()
                    state.deleteSavedInstruction(item.id)
                    deleteCandidate = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun SavedInstructionRow(
    index: Int,
    count: Int,
    title: String,
    preview: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = groupedItemShape(index, count)
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "instr_row_bg"
    )
    val borderColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else Color.Transparent,
        label = "instr_row_border"
    )

    Surface(
        onClick = onSelect,
        interactionSource = interaction,
        shape = shape,
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (index > 0) Modifier.padding(top = 2.dp) else Modifier)
            .springBounce(interaction)
            .border(1.dp, borderColor, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = if (onEdit != null) 6.dp else 14.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        width = if (selected) 0.dp else 1.5.dp,
                        color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onEdit != null && onDelete != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Редактировать",
                            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Удалить",
                            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatSpaceInt(v: Int): String =
    v.coerceAtLeast(0).toString().reversed().chunked(3).joinToString(" ").reversed()
