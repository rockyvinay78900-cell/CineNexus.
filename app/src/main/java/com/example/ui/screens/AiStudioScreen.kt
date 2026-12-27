package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.AiChatMember
import com.example.data.model.AiProviderMode
import com.example.data.model.Movie
import com.example.ui.CineNexusViewModel
import com.example.ui.components.AiBottomFloatingBar
import com.example.ui.components.AiChatMessageList
import com.example.ui.components.AiFloatingComposer
import com.example.ui.components.AiFloatingTopBar
import com.example.ui.components.AiInviteShareSheetOverlay
import com.example.ui.components.AiMoreSheetOverlay
import com.example.ui.components.AiPlusActionsOverlay
import com.example.ui.components.AiSidebarDrawerOverlay
import com.example.ui.components.AiTopRightMode
import com.example.ui.components.CineNexusCard
import com.example.ui.components.rememberAiChatPalette
import java.util.Locale

@Composable
fun AiStudioScreen(
    viewModel: CineNexusViewModel,
    onOpenMovie: (Movie) -> Unit,
    onOpenSettings: () -> Unit,
    initialTab: Int = 0,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val aiState by viewModel.aiStudio.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val creds by viewModel.credentialsStatus.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val palette = rememberAiChatPalette()

    var activeView by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    LaunchedEffect(initialTab) { activeView = initialTab.coerceIn(0, 3) }

    var showSidebar by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var composerText by remember { mutableStateOf("") }
    var composerFocused by remember { mutableStateOf(false) }
    var activeSenderMember by remember { mutableStateOf<AiChatMember?>(null) }

    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0
    val activeThread = aiState.activeThread
    val isGroup = activeThread?.isGroup == true
    val members = activeThread?.members.orEmpty()
    val activeMessages = activeThread?.messages ?: aiState.chatMessages
    val hasConversation = remember(activeMessages, isGroup) {
        if (!isGroup && activeMessages.size == 1 && !activeMessages.first().isUser &&
            (activeMessages.first().text.startsWith("Welcome to CineNexus") || activeMessages.first().text == "What's on your mind today?")
        ) false else activeMessages.isNotEmpty()
    }

    LaunchedEffect(aiState.activeThreadId, aiState.isTempChat) {
        activeSenderMember = null
    }

    val needsKeySetup = when (prefs.aiProviderMode) {
        AiProviderMode.FIREBASE -> false
        AiProviderMode.GEMINI_KEY -> !creds.hasUserGeminiKey
        AiProviderMode.GROQ_KEY -> !creds.hasUserGroqKey
    }

    val topRightMode = when {
        aiState.chatLoading -> AiTopRightMode.SETTINGS_ONLY
        (composerFocused || composerText.isNotBlank()) && activeView == 0 -> AiTopRightMode.TEMP_AND_SETTINGS
        hasConversation && activeView == 0 -> AiTopRightMode.MORE_MENU
        else -> AiTopRightMode.SETTINGS_ONLY
    }

    // Back stack priority: overlays -> sub-views -> clear focus -> default back
    BackHandler(enabled = showSidebar || showInviteSheet || showPlusMenu || showMoreSheet || activeView != 0 || composerFocused) {
        when {
            showInviteSheet -> showInviteSheet = false
            showMoreSheet -> showMoreSheet = false
            showPlusMenu -> showPlusMenu = false
            showSidebar -> showSidebar = false
            composerFocused -> {
                focusManager.clearFocus()
                composerFocused = false
            }
            activeView != 0 -> activeView = 0
        }
    }

    // Speech & TTS engines
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale.US
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                if (activeView == 2) {
                    viewModel.submitVoiceQuery(spoken) { reply ->
                        tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "voice_reply")
                    }
                } else {
                    composerText = spoken
                    composerFocused = true
                }
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask CineNexus AI about any film")
            }
            runCatching { speechLauncher.launch(intent) }
                .onFailure { viewModel.postBanner("On-device speech recognizer unavailable. Type below instead.") }
        } else {
            viewModel.postBanner("Microphone permission declined. You can still type your question.")
        }
    }

    fun launchMicInput() {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask CineNexus AI")
            }
            runCatching { speechLauncher.launch(intent) }
                .onFailure { viewModel.postBanner("Speech recognizer unavailable. Type below instead.") }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val contentScale by animateFloatAsState(
        targetValue = if (showSidebar) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
        label = "ai_sidebar_parallax_scale"
    )
    val contentShiftX by animateFloatAsState(
        targetValue = if (showSidebar) 44f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
        label = "ai_sidebar_parallax_shift"
    )

    val viewBadge = when (activeView) {
        1 -> "For You"
        2 -> "Voice Mode"
        3 -> "Story Lab"
        else -> null
    }

    val bottomScrollClearance = when {
        activeView == 0 && isKeyboardOpen -> 112.dp
        activeView == 0 -> 158.dp
        else -> 98.dp
    }
    val scrollPillOffset = if (isKeyboardOpen) 96.dp else 148.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount > 28f && !showSidebar && !showInviteSheet && !showMoreSheet) {
                        showSidebar = true
                    } else if (dragAmount < -28f && showSidebar) {
                        showSidebar = false
                    }
                }
            }
            .testTag("ai_studio_screen")
    ) {
        // Main content layer with subtle parallax recess when sidebar opens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    translationX = contentShiftX
                }
        ) {
            AnimatedContent(
                targetState = activeView,
                transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(140))) },
                label = "ai_view_swap"
            ) { view ->
                when (view) {
                    0 -> {
                        AiChatMessageList(
                            palette = palette,
                            messages = activeMessages,
                            isLoading = aiState.chatLoading,
                            isGroup = isGroup,
                            isTempChat = aiState.isTempChat,
                            bottomScrollClearance = bottomScrollClearance,
                            scrollButtonBottomOffset = scrollPillOffset,
                            onOpenMovie = onOpenMovie,
                            onToggleReaction = { msgId, emoji ->
                                viewModel.toggleMessageReaction(msgId, emoji)
                            },
                            onQuickPrompt = { prompt ->
                                viewModel.sendAiChat(prompt, asMember = activeSenderMember, triggerAiReply = true)
                            },
                            onPrefillTemplate = { template ->
                                composerText = template
                                composerFocused = true
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    1 -> AiForYouView(
                        viewModel = viewModel,
                        topPadding = 74.dp,
                        bottomPadding = bottomScrollClearance,
                        onOpenMovie = onOpenMovie
                    )
                    2 -> AiVoiceView(
                        viewModel = viewModel,
                        topPadding = 74.dp,
                        bottomPadding = bottomScrollClearance,
                        onMicTap = ::launchMicInput,
                        onSpeak = { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_reply") },
                        onStopSpeak = { tts?.stop() }
                    )
                    else -> AiStoryLabView(
                        viewModel = viewModel,
                        topPadding = 74.dp,
                        bottomPadding = bottomScrollClearance
                    )
                }
            }

            // Missing API key pill floating below `Auto ▾`
            if (needsKeySetup && activeView == 0) {
                Surface(
                    onClick = onOpenSettings,
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 68.dp)
                ) {
                    Text(
                        text = "${prefs.aiProviderMode.label} needs an API key · Tap to set",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Top floating morphing pill bar (`=`, `Auto ▾`, morphing right pill)
            AiFloatingTopBar(
                palette = palette,
                rightMode = topRightMode,
                providerMode = prefs.aiProviderMode,
                isTempChat = aiState.isTempChat,
                isGroup = isGroup && activeView == 0,
                members = members,
                titleBadge = viewBadge,
                onOpenSidebar = { showSidebar = true },
                onSelectProvider = { viewModel.setAiProviderMode(it) },
                onToggleTempChat = { viewModel.toggleTempChat() },
                onOpenInvite = { showInviteSheet = true },
                onRename = { showRenameDialog = true },
                onClearChat = { viewModel.clearActiveAiThread() },
                onOpenSettings = onOpenSettings,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Soft bottom scrim gradient so scrolled text softly blurs behind BOTH stacked floating bars
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(if (activeView == 0 && !isKeyboardOpen) 168.dp else 112.dp)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to palette.canvas.copy(alpha = 0f),
                                0.36f to palette.canvas.copy(alpha = 0.50f),
                                0.72f to palette.canvas.copy(alpha = 0.80f),
                                1f to palette.canvas.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Dual stacked bottom floating bars
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeView == 0) {
                    AiFloatingComposer(
                        palette = palette,
                        value = composerText,
                        onValueChange = { composerText = it },
                        placeholder = if (activeSenderMember != null) {
                            "Post as ${activeSenderMember!!.name}…"
                        } else {
                            "Message CineNexus"
                        },
                        isLoading = aiState.chatLoading,
                        isExpanded = composerFocused,
                        onFocusChange = { composerFocused = it },
                        onOpenPlusMenu = { showPlusMenu = true },
                        onMicClick = ::launchMicInput,
                        onSend = {
                            val txt = composerText
                            composerText = ""
                            focusManager.clearFocus()
                            composerFocused = false
                            viewModel.sendAiChat(
                                prompt = txt,
                                asMember = activeSenderMember,
                                triggerAiReply = activeSenderMember == null || txt.contains("@ai", ignoreCase = true) || txt.contains("?")
                            )
                        },
                        onStop = { viewModel.cancelAiChat() },
                        onOpenVoiceMode = { activeView = 2 },
                        activeSenderChip = activeSenderMember,
                        onClearSenderChip = { activeSenderMember = null }
                    )
                }

                // Lower 4-tab floating pill bar steps aside when keyboard opens (State 2)
                AnimatedVisibility(
                    visible = !isKeyboardOpen,
                    enter = fadeIn(tween(160)) + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut(tween(110)) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    AiBottomFloatingBar(
                        palette = palette,
                        activeView = activeView,
                        hasConversation = hasConversation || activeView != 0,
                        isTempChat = aiState.isTempChat,
                        onSelectView = { activeView = it },
                        onOpenMore = { showMoreSheet = true },
                        onDetachedAction = {
                            if (hasConversation || activeView != 0) {
                                viewModel.createNewAiChat(isGroup = false)
                                activeView = 0
                            } else {
                                viewModel.toggleTempChat()
                            }
                        }
                    )
                }
            }
        }

        // Slide-out sidebar drawer (chats + tucked Group Chats)
        AiSidebarDrawerOverlay(
            visible = showSidebar,
            palette = palette,
            threads = aiState.threads,
            activeThreadId = aiState.activeThreadId,
            activeView = activeView,
            account = account,
            onDismiss = { showSidebar = false },
            onSelectView = { activeView = it },
            onSelectThread = { viewModel.selectAiThread(it) },
            onNewChat = { group -> viewModel.createNewAiChat(isGroup = group) },
            onDeleteThread = { viewModel.deleteAiThread(it) },
            onOpenSettings = onOpenSettings
        )

        // More tab floating sheet (Voice, Group Chats, Invite, Temporary Chat, Settings)
        AiMoreSheetOverlay(
            visible = showMoreSheet,
            palette = palette,
            isTempChat = aiState.isTempChat,
            onDismiss = { showMoreSheet = false },
            onOpenVoice = { activeView = 2 },
            onNewGroupChat = {
                viewModel.createNewAiChat(isGroup = true, initialTitle = "Movie Night Group")
                activeView = 0
            },
            onOpenInvite = { showInviteSheet = true },
            onToggleTempChat = { viewModel.toggleTempChat() },
            onOpenSettings = onOpenSettings
        )

        // Invite & Share sheet
        AiInviteShareSheetOverlay(
            visible = showInviteSheet,
            palette = palette,
            thread = activeThread,
            onDismiss = { showInviteSheet = false },
            onAddMember = { viewModel.addMemberToActiveThread(it) },
            onRemoveMember = { viewModel.removeMemberFromActiveThread(it) },
            onPostAsMember = { activeSenderMember = it },
            onNewGroupChat = {
                viewModel.createNewAiChat(isGroup = true, initialTitle = "Movie Night Group")
                activeView = 0
            },
            onBanner = { viewModel.postBanner(it) }
        )

        // Composer `+` quick actions sheet
        AiPlusActionsOverlay(
            visible = showPlusMenu,
            palette = palette,
            onDismiss = { showPlusMenu = false },
            onSelectPrompt = { prompt ->
                viewModel.sendAiChat(prompt, asMember = activeSenderMember, triggerAiReply = true)
            },
            onOpenForYou = { activeView = 1 },
            onOpenVoice = { activeView = 2 },
            onOpenStoryLab = { activeView = 3 },
            onOpenInvite = { showInviteSheet = true }
        )

        // Inline thread rename dialog
        if (showRenameDialog && activeThread != null && !aiState.isTempChat) {
            var draftTitle by remember(activeThread.id) { mutableStateOf(activeThread.title) }
            AlertDialog(
                onDismissRequest = { showRenameDialog = false },
                title = { Text("Rename Chat") },
                text = {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        singleLine = true,
                        label = { Text("Chat title") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.renameAiThread(activeThread.id, draftTitle)
                        showRenameDialog = false
                    }) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun AiForYouView(
    viewModel: CineNexusViewModel,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpenMovie: (Movie) -> Unit
) {
    val aiState by viewModel.aiStudio.collectAsStateWithLifecycle()
    var selectedMood by remember { mutableStateOf("Epic Spectacle") }
    var selectedLang by remember { mutableStateOf("All") }
    var maxRuntime by remember { mutableIntStateOf(0) }

    val moods = listOf("Epic Spectacle", "Mind-Bending Sci-Fi", "Edge-of-Seat Thriller", "Heartfelt & Inspiring", "World Cinema Classic")
    val langs = listOf("All", "Telugu", "Hindi", "Tamil", "Malayalam", "English", "Korean", "Japanese")
    val runtimes = listOf(0 to "Any Length", 150 to "Under 2.5h", 135 to "Under 2h 15m")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mood Tuner", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(moods) { m -> FilterChip(selected = selectedMood == m, onClick = { selectedMood = m }, label = { Text(m) }) }
                    }
                    Text("Language", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(langs) { l -> FilterChip(selected = selectedLang == l, onClick = { selectedLang = l }, label = { Text(l) }) }
                    }
                    Text("Runtime Preference", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(runtimes) { (mins, label) -> FilterChip(selected = maxRuntime == mins, onClick = { maxRuntime = mins }, label = { Text(label) }) }
                    }
                    Button(
                        onClick = { viewModel.requestMoodRecommendations(selectedMood, selectedLang, maxRuntime) },
                        enabled = !aiState.moodLoading,
                        modifier = Modifier.fillMaxWidth().testTag("ai_for_you_generate_button")
                    ) {
                        if (aiState.moodLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Generate Mood Picks")
                    }
                }
            }
        }
        aiState.moodError?.let { err ->
            item { Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        if (aiState.moodPicks.isNotEmpty()) {
            item {
                Text("Tailored Picks (${aiState.moodProviderLabel})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            items(aiState.moodPicks, key = { it.movieId }) { pick ->
                val movie = CuratedCatalogData.getMovieById(pick.movieId)
                CineNexusCard(modifier = Modifier.fillMaxWidth(), onClick = { movie?.let(onOpenMovie) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(pick.title, style = MaterialTheme.typography.titleMedium)
                            Text(pick.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                            Text(
                                text = "${pick.matchScore}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiVoiceView(
    viewModel: CineNexusViewModel,
    topPadding: Dp,
    bottomPadding: Dp,
    onMicTap: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit
) {
    val aiState by viewModel.aiStudio.collectAsStateWithLifecycle()
    var manualPrompt by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onMicTap,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(84.dp).testTag("ai_voice_mic_orb")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Mic, contentDescription = "Speak to CineNexus AI", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
                        }
                    }
                    Text("Tap to Ask with Voice", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Uses Android Speech Recognition & Text-to-Speech paired with your configured AI provider.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = manualPrompt,
                    onValueChange = { manualPrompt = it },
                    label = { Text("Or type a voice query") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val q = manualPrompt
                        manualPrompt = ""
                        viewModel.submitVoiceQuery(q, onSpeak)
                    },
                    enabled = manualPrompt.isNotBlank() && !aiState.voiceLoading
                ) { Text("Ask") }
            }
        }
        if (aiState.voiceLoading) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Generating spoken answer...", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        aiState.voiceError?.let { err ->
            item { Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        if (aiState.voiceResponse.isNotBlank()) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (aiState.voiceTranscript.isNotBlank()) {
                            Text("You asked: \"${aiState.voiceTranscript}\"", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(aiState.voiceResponse, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onSpeak(aiState.voiceResponse) }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Replay Audio")
                            }
                            OutlinedButton(onClick = onStopSpeak) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Stop")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiStoryLabView(
    viewModel: CineNexusViewModel,
    topPadding: Dp,
    bottomPadding: Dp
) {
    val aiState by viewModel.aiStudio.collectAsStateWithLifecycle()
    var selectedMovieId by remember { mutableStateOf(aiState.storyLabMovieId) }
    var selectedMode by remember { mutableStateOf(aiState.storyLabMode) }
    val modes = listOf("themes" to "Deep Themes", "what_if" to "What If? Twist", "reel" to "60s Reel Script")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pick a Film for Story Lab", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CuratedCatalogData.curatedMovies.take(16), key = { it.id }) { m ->
                            FilterChip(selected = selectedMovieId == m.id, onClick = { selectedMovieId = m.id }, label = { Text(m.title) })
                        }
                    }
                    Text("Analysis Mode", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(modes) { (id, label) -> FilterChip(selected = selectedMode == id, onClick = { selectedMode = id }, label = { Text(label) }) }
                    }
                    Button(
                        onClick = { viewModel.runStoryLab(selectedMovieId, selectedMode) },
                        enabled = !aiState.storyLabLoading,
                        modifier = Modifier.fillMaxWidth().testTag("story_lab_generate_button")
                    ) {
                        if (aiState.storyLabLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Generate in Story Lab")
                    }
                }
            }
        }
        aiState.storyLabError?.let { err ->
            item { Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        if (aiState.storyLabOutput.isNotBlank()) {
            item {
                CineNexusCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Story Lab Dossier", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(aiState.storyLabOutput, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
