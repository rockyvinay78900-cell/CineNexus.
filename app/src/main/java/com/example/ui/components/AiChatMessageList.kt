package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.CuratedCatalogData
import com.example.data.model.AiChatMessage
import com.example.data.model.Movie
import kotlinx.coroutines.launch

private val QUICK_EMOJIS = listOf("👍", "❤️", "😂", "🔥", "🍿", "🎉")

data class AiStarterSuggestion(
    val label: String,
    val prompt: String,
    val isTemplate: Boolean = false
)

@Composable
fun AiChatMessageList(
    palette: AiChatPalette,
    messages: List<AiChatMessage>,
    isLoading: Boolean,
    isGroup: Boolean,
    isTempChat: Boolean,
    bottomScrollClearance: Dp,
    scrollButtonBottomOffset: Dp,
    onOpenMovie: (Movie) -> Unit,
    onToggleReaction: (messageId: String, emoji: String) -> Unit,
    onQuickPrompt: (String) -> Unit,
    onPrefillTemplate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var reactionTargetId by remember { mutableStateOf<String?>(null) }

    val visibleMessages = remember(messages, isGroup) {
        if (!isGroup && messages.size == 1 && !messages.first().isUser &&
            (messages.first().text.startsWith("Welcome to CineNexus") || messages.first().text == "What's on your mind today?")
        ) {
            emptyList()
        } else {
            messages
        }
    }
    val isHomeState = visibleMessages.isEmpty() && !isLoading

    val showScrollToBottom by remember {
        derivedStateOf {
            !isHomeState && listState.canScrollForward
        }
    }

    LaunchedEffect(visibleMessages.size, isLoading) {
        if (!isHomeState) {
            val total = visibleMessages.size + if (isLoading) 1 else 0
            if (total > 0) {
                listState.animateScrollToItem(total - 1)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isHomeState) {
            AiEditorialEmptyState(
                palette = palette,
                isTempChat = isTempChat,
                bottomClearance = bottomScrollClearance,
                onSelect = { item ->
                    if (item.isTemplate) onPrefillTemplate(item.prompt)
                    else onQuickPrompt(item.prompt)
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = null,
                        indication = null
                    ) { reactionTargetId = null },
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 74.dp,
                    bottom = bottomScrollClearance
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(visibleMessages, key = { it.id }) { msg ->
                    var appeared by remember(msg.id) { mutableStateOf(false) }
                    LaunchedEffect(msg.id) { appeared = true }
                    val alpha by animateFloatAsState(
                        targetValue = if (appeared) 1f else 0f,
                        animationSpec = tween(220),
                        label = "msg_alpha"
                    )
                    val translateY by animateFloatAsState(
                        targetValue = if (appeared) 0f else 18f,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                        label = "msg_rise"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                this.alpha = alpha
                                translationY = translateY
                            }
                    ) {
                        AiChatMessageRow(
                            palette = palette,
                            message = msg,
                            showReactionPicker = reactionTargetId == msg.id,
                            onRequestReactionPicker = {
                                reactionTargetId = if (reactionTargetId == msg.id) null else msg.id
                            },
                            onSelectEmoji = { emoji ->
                                onToggleReaction(msg.id, emoji)
                                reactionTargetId = null
                            },
                            onOpenMovie = onOpenMovie
                        )
                    }
                }

                if (isLoading) {
                    item(key = "ai_gathering_status") {
                        AiGatheringStatusRow(palette = palette)
                    }
                }
            }
        }

        // State 4 floating centered scroll-to-bottom pill right above the composer
        androidx.compose.animation.AnimatedVisibility(
            visible = showScrollToBottom,
            enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.78f, animationSpec = spring(dampingRatio = 0.7f)),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = scrollButtonBottomOffset)
        ) {
            Surface(
                onClick = {
                    val total = visibleMessages.size + if (isLoading) 1 else 0
                    if (total > 0) {
                        scope.launch { listState.animateScrollToItem(total - 1) }
                    }
                },
                shape = CircleShape,
                color = palette.cardBg.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, palette.pillBorder),
                modifier = Modifier
                    .size(48.dp)
                    .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.14f))
                    .testTag("ai_scroll_to_bottom_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Scroll to latest message",
                        tint = palette.primaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * State 1 calm parchment home view echoing Screen 1:
 * generous open space above left-aligned greeting + 3 warm sand starter pills.
 */
@Composable
private fun AiEditorialEmptyState(
    palette: AiChatPalette,
    isTempChat: Boolean,
    bottomClearance: Dp,
    onSelect: (AiStarterSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = remember {
        listOf(
            AiStarterSuggestion(
                label = "Pick a movie for tonight",
                prompt = "Suggest 3 crowd-pleasing movies for tonight with short bullet highlights and one twist recommendation.",
                isTemplate = false
            ),
            AiStarterSuggestion(
                label = "Compare two films",
                prompt = "Compare [movie one] vs [movie two] for [mood or audience], highlighting pacing, direction, and who should watch each.",
                isTemplate = true
            ),
            AiStarterSuggestion(
                label = "Make Movie Reel",
                prompt = "Write an engaging 60-second Movie Reel script for [film title], targeting [mood], with simple beats and one hook line.",
                isTemplate = true
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 22.dp, end = 22.dp, bottom = bottomClearance - 4.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.Start
    ) {
        if (isTempChat) {
            Surface(
                shape = CircleShape,
                color = palette.starterChipBg,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Temporary chat · Not saved",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Text(
            text = if (isTempChat) "What should we explore privately?" else "What's on your mind today?",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            ),
            color = palette.primaryText,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            suggestions.forEach { item ->
                Surface(
                    onClick = { onSelect(item) },
                    shape = CircleShape,
                    color = palette.starterChipBg,
                    modifier = Modifier.testTag("ai_starter_chip_${item.label.lowercase().replace(' ', '_')}")
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = palette.primaryText,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AiChatMessageRow(
    palette: AiChatPalette,
    message: AiChatMessage,
    showReactionPicker: Boolean,
    onRequestReactionPicker: () -> Unit,
    onSelectEmoji: (String) -> Unit,
    onOpenMovie: (Movie) -> Unit
) {
    val isFriendBubble = !message.isUser && !message.senderName.isNullOrBlank()
    val isAiReply = !message.isUser && message.senderName.isNullOrBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        AnimatedVisibility(
            visible = showReactionPicker,
            enter = fadeIn(tween(120)) + scaleIn(
                initialScale = 0.75f,
                transformOrigin = TransformOrigin(if (message.isUser) 0.9f else 0.1f, 1f),
                animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.8f)
        ) {
            Surface(
                shape = CircleShape,
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.pillBorder),
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QUICK_EMOJIS.forEach { emoji ->
                        val active = emoji in message.myReactions
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (active) palette.reactionChipActiveBg else Color.Transparent)
                                .clickable { onSelectEmoji(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        when {
            // State 3 & 4 warm sand/taupe right-aligned rounded user bubble (no tail)
            message.isUser -> {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.userBubble,
                        modifier = Modifier
                            .widthIn(max = 296.dp)
                            .combinedClickable(
                                onClick = onRequestReactionPicker,
                                onLongClick = onRequestReactionPicker
                            )
                            .testTag("ai_msg_user_${message.id}")
                    ) {
                        Text(
                            text = message.text,
                            color = palette.userBubbleText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp
                            ),
                            modifier = Modifier.padding(horizontal = 17.dp, vertical = 13.dp)
                        )
                    }
                    if (message.reactions.isNotEmpty()) {
                        ReactionBadgeCluster(
                            palette = palette,
                            reactions = message.reactions,
                            myReactions = message.myReactions,
                            onToggle = onSelectEmoji,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-6).dp, y = 14.dp)
                        )
                    }
                }
                if (message.reactions.isNotEmpty()) Spacer(Modifier.height(12.dp))
            }

            isFriendBubble -> {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MemberInitialAvatar(
                        name = message.senderName ?: "?",
                        color = Color(message.senderColorHex ?: 0xFF6366F1L),
                        size = 30.dp
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = message.senderName ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondaryText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 6.dp, bottom = 3.dp)
                        )
                        Box {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.memberBubble,
                                modifier = Modifier
                                    .widthIn(max = 264.dp)
                                    .combinedClickable(
                                        onClick = onRequestReactionPicker,
                                        onLongClick = onRequestReactionPicker
                                    )
                            ) {
                                Text(
                                    text = message.text,
                                    color = palette.memberBubbleText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                                )
                            }
                            if (message.reactions.isNotEmpty()) {
                                ReactionBadgeCluster(
                                    palette = palette,
                                    reactions = message.reactions,
                                    myReactions = message.myReactions,
                                    onToggle = onSelectEmoji,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 4.dp, y = 14.dp)
                                )
                            }
                        }
                    }
                }
                if (message.reactions.isNotEmpty()) Spacer(Modifier.height(12.dp))
            }

            // State 4 unboxed editorial AI reply directly on parchment canvas
            isAiReply -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onRequestReactionPicker
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FormattedEditorialAiText(
                        text = message.text,
                        palette = palette
                    )

                    if (message.recommendedMovieIds.isNotEmpty()) {
                        val movies = remember(message.recommendedMovieIds) {
                            message.recommendedMovieIds.mapNotNull { CuratedCatalogData.getMovieById(it) }
                        }
                        if (movies.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(movies, key = { it.id }) { movie ->
                                    AiInlineMovieCard(
                                        palette = palette,
                                        movie = movie,
                                        onClick = { onOpenMovie(movie) }
                                    )
                                }
                            }
                        }
                    }

                    if (message.reactions.isNotEmpty()) {
                        ReactionBadgeCluster(
                            palette = palette,
                            reactions = message.reactions,
                            myReactions = message.myReactions,
                            onToggle = onSelectEmoji
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReactionBadgeCluster(
    palette: AiChatPalette,
    reactions: Map<String, Int>,
    myReactions: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = palette.reactionChipBg,
        border = BorderStroke(1.dp, palette.pillBorder),
        modifier = modifier.shadow(6.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            reactions.entries.forEach { (emoji, count) ->
                val isMine = emoji in myReactions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onToggle(emoji) }
                ) {
                    Text(text = emoji, fontSize = 13.sp)
                    if (count > 1) {
                        Text(
                            text = count.toString(),
                            fontSize = 11.sp,
                            fontWeight = if (isMine) FontWeight.Bold else FontWeight.Medium,
                            color = if (isMine) palette.accent else palette.secondaryText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Rich editorial formatting matching State 4:
 * generous spacing, bold section headings, spaced bullets, numbered steps, inline bold spans.
 */
@Composable
private fun FormattedEditorialAiText(text: String, palette: AiChatPalette) {
    val lines = remember(text) { text.trim().lines() }
    val numberedRegex = remember { Regex("^(\\d+)\\.\\s+(.*)$") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        lines.forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            val isMarkdownHeading = line.startsWith("#")
            val isStandaloneBoldHeading = line.startsWith("**") && line.endsWith("**") && line.length in 5..46 && line.count { it == '*' } == 4
            val isBullet = line.startsWith("- ") || line.startsWith("• ") || line.startsWith("* ")
            val numberedMatch = numberedRegex.matchEntire(line)

            when {
                isMarkdownHeading || isStandaloneBoldHeading -> {
                    val clean = if (isMarkdownHeading) line.trimStart('#').trim() else line.removeSurrounding("**").trim()
                    Text(
                        text = clean,
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp
                        ),
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }
                isBullet -> {
                    val clean = line.drop(2).trim()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "•",
                            color = palette.primaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 24.sp
                        )
                        Text(
                            text = parseInlineBold(clean, palette.primaryText),
                            color = palette.primaryText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 24.sp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                numberedMatch != null -> {
                    val num = numberedMatch.groupValues[1]
                    val body = numberedMatch.groupValues[2]
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "$num.",
                            color = palette.primaryText,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.5.sp,
                            lineHeight = 24.sp
                        )
                        Text(
                            text = parseInlineBold(body, palette.primaryText),
                            color = palette.primaryText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 24.sp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    Text(
                        text = parseInlineBold(line, palette.primaryText),
                        color = palette.primaryText,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 24.sp)
                    )
                }
            }
        }
    }
}

private fun parseInlineBold(text: String, strongColor: Color) = buildAnnotatedString {
    val parts = text.split("**")
    parts.forEachIndexed { idx, segment ->
        if (idx % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = strongColor)) {
                append(segment)
            }
        } else {
            append(segment)
        }
    }
}

@Composable
private fun AiInlineMovieCard(
    palette: AiChatPalette,
    movie: Movie,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, palette.pillBorder),
        modifier = Modifier
            .width(236.dp)
            .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
            .testTag("ai_inline_movie_card_${movie.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(palette.memberBubble)
            ) {
                if (movie.backdropUrl.isNotBlank() || movie.posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = movie.backdropUrl.ifBlank { movie.posterUrl },
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                            )
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1C1917).copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f", movie.effectiveRating()),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (movie.posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = movie.posterUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${movie.year} · ${movie.genres.firstOrNull() ?: "Cinema"} · ${movie.runtimeMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * State 3 inline status row echoing Screen 3: crisp dark glyph + shimmered "Gathering details..."
 */
@Composable
private fun AiGatheringStatusRow(palette: AiChatPalette) {
    val infinite = rememberInfiniteTransition(label = "ai_gathering_shimmer")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "ai_gathering_phase"
    )
    val pulse = 0.88f + 0.12f * kotlin.math.sin(progress * 2f * Math.PI).toFloat()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .padding(vertical = 4.dp)
            .testTag("ai_gathering_status")
    ) {
        Canvas(
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                    rotationZ = -8f
                }
        ) {
            drawRoundRect(
                color = palette.primaryText,
                topLeft = Offset(1f, 1f),
                size = Size(size.width - 2f, size.height - 2f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = palette.canvas,
                topLeft = Offset(size.width * 0.24f, size.height * 0.24f),
                size = Size(size.width * 0.52f, size.height * 0.52f),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }
        Text(
            text = "Gathering details...",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        palette.primaryText.copy(alpha = if (progress < 0.5f) 0.92f else 0.48f),
                        palette.secondaryText.copy(alpha = 0.88f),
                        palette.primaryText.copy(alpha = if (progress >= 0.5f) 0.92f else 0.45f)
                    )
                )
            )
        )
    }
}
