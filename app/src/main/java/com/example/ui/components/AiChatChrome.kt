package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiChatMember
import com.example.data.model.AiProviderMode

@Immutable
data class AiChatPalette(
    val isDark: Boolean,
    val canvas: Color,
    val pillBg: Color,
    val cardBg: Color,
    val pillBorder: Color,
    val tabActivePill: Color,
    val starterChipBg: Color,
    val userBubble: Color,
    val userBubbleText: Color,
    val memberBubble: Color,
    val memberBubbleText: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val actionOrbBg: Color,
    val actionOrbIcon: Color,
    val sidebarBg: Color,
    val sidebarSelected: Color,
    val divider: Color,
    val sheetBg: Color,
    val reactionChipBg: Color,
    val reactionChipActiveBg: Color,
    val accent: Color
)

/**
 * Warm ivory parchment light palette (matching the editorial glass references)
 * paired with a warm obsidian-espresso adaptive dark palette.
 */
@Composable
fun rememberAiChatPalette(): AiChatPalette {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.45f
    return remember(isDark) {
        if (isDark) {
            AiChatPalette(
                isDark = true,
                canvas = Color(0xFF141311),
                pillBg = Color(0xFF21201C).copy(alpha = 0.84f),
                cardBg = Color(0xFF23221E).copy(alpha = 0.96f),
                pillBorder = Color.White.copy(alpha = 0.10f),
                tabActivePill = Color(0xFF34322C),
                starterChipBg = Color(0xFF282622),
                userBubble = Color(0xFF2C2924),
                userBubbleText = Color(0xFFF5F2EB),
                memberBubble = Color(0xFF22211D),
                memberBubbleText = Color(0xFFECE8DF),
                primaryText = Color(0xFFF5F2EB),
                secondaryText = Color(0xFFA8A29A),
                actionOrbBg = Color(0xFFF5F2EB),
                actionOrbIcon = Color(0xFF141311),
                sidebarBg = Color(0xFF1A1916),
                sidebarSelected = Color(0xFF282622),
                divider = Color.White.copy(alpha = 0.08f),
                sheetBg = Color(0xFF1E1D1A),
                reactionChipBg = Color(0xFF282622),
                reactionChipActiveBg = Color(0xFF3B362E),
                accent = Color(0xFFFB7185)
            )
        } else {
            AiChatPalette(
                isDark = false,
                canvas = Color(0xFFF7F4ED),
                pillBg = Color.White.copy(alpha = 0.80f),
                cardBg = Color.White.copy(alpha = 0.96f),
                pillBorder = Color(0xFF1C1B18).copy(alpha = 0.07f),
                tabActivePill = Color(0xFFEBE7DF),
                starterChipBg = Color(0xFFE8E2D8),
                userBubble = Color(0xFFE8E2D8),
                userBubbleText = Color(0xFF1C1B18),
                memberBubble = Color(0xFFEEEAE2),
                memberBubbleText = Color(0xFF1C1B18),
                primaryText = Color(0xFF1C1B18),
                secondaryText = Color(0xFF6B665E),
                actionOrbBg = Color(0xFF1C1917),
                actionOrbIcon = Color(0xFFFAF8F4),
                sidebarBg = Color(0xFFFBF9F4),
                sidebarSelected = Color(0xFFEBE6DC),
                divider = Color(0xFF1C1B18).copy(alpha = 0.08f),
                sheetBg = Color(0xFFFAF7F2),
                reactionChipBg = Color.White,
                reactionChipActiveBg = Color(0xFFE8E2D8),
                accent = Color(0xFFE11D48)
            )
        }
    }
}

enum class AiTopRightMode {
    SETTINGS_ONLY,
    TEMP_AND_SETTINGS,
    MORE_MENU
}

/**
 * Minimal morphing top bar matching all 4 reference states:
 * - Left: circular `=` pill opening the slide-out sidebar
 * - Center: interactive `Auto ▾` model/provider dropdown (+ optional temp badge)
 * - Right: morphs cleanly between Settings gear (Home/Loading), [Temp | Gear] pill (Drafting),
 *   and `•••` overflow menu (Active thread with replies)
 */
@Composable
fun AiFloatingTopBar(
    palette: AiChatPalette,
    rightMode: AiTopRightMode,
    providerMode: AiProviderMode,
    isTempChat: Boolean,
    isGroup: Boolean,
    members: List<AiChatMember>,
    titleBadge: String? = null,
    onOpenSidebar: () -> Unit,
    onSelectProvider: (AiProviderMode) -> Unit,
    onToggleTempChat: () -> Unit,
    onOpenInvite: () -> Unit,
    onRename: () -> Unit,
    onClearChat: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }

    val providerLabel = when (providerMode) {
        AiProviderMode.FIREBASE -> "Auto"
        AiProviderMode.GEMINI_KEY -> "Gemini"
        AiProviderMode.GROQ_KEY -> "Groq"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to palette.canvas.copy(alpha = 0.96f),
                        0.66f to palette.canvas.copy(alpha = 0.72f),
                        1f to palette.canvas.copy(alpha = 0f)
                    )
                )
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left circular `=` menu pill
            Surface(
                onClick = onOpenSidebar,
                shape = CircleShape,
                color = palette.pillBg,
                border = BorderStroke(1.dp, palette.pillBorder),
                modifier = Modifier
                    .size(48.dp)
                    .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
                    .testTag("ai_sidebar_menu_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    StaggeredLinesIcon(color = palette.primaryText)
                }
            }

            // Center `Auto ▾` model/provider dropdown or active view badge
            Box(contentAlignment = Alignment.Center) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { providerMenuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("ai_provider_dropdown_button")
                ) {
                    Text(
                        text = titleBadge ?: providerLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp
                        ),
                        color = palette.primaryText
                    )
                    if (titleBadge == null) {
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Choose AI model",
                            tint = palette.primaryText.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (isTempChat && titleBadge == null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(palette.accent, CircleShape)
                        )
                    }
                }

                DropdownMenu(
                    expanded = providerMenuExpanded,
                    onDismissRequest = { providerMenuExpanded = false },
                    containerColor = palette.sheetBg
                ) {
                    AiProviderMode.entries.forEach { mode ->
                        val selected = mode == providerMode
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = when (mode) {
                                        AiProviderMode.FIREBASE -> "Auto · Firebase AI"
                                        AiProviderMode.GEMINI_KEY -> "Gemini API Key"
                                        AiProviderMode.GROQ_KEY -> "Groq Fast Key"
                                    },
                                    color = palette.primaryText,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            trailingIcon = if (selected) {
                                { Icon(Icons.Default.Check, contentDescription = null, tint = palette.primaryText, modifier = Modifier.size(16.dp)) }
                            } else null,
                            onClick = {
                                providerMenuExpanded = false
                                onSelectProvider(mode)
                            }
                        )
                    }
                }
            }

            // Right context-morphing frosted pill
            Box(contentAlignment = Alignment.CenterEnd) {
                if (isGroup && members.isNotEmpty() && titleBadge == null) {
                    Surface(
                        onClick = onOpenInvite,
                        shape = CircleShape,
                        color = palette.pillBg,
                        border = BorderStroke(1.dp, palette.pillBorder),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                            .testTag("ai_group_avatars_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            StackedMemberAvatars(
                                members = members,
                                avatarSize = 24.dp,
                                borderColor = palette.pillBg,
                                maxVisible = 3
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = palette.pillBg,
                        border = BorderStroke(1.dp, palette.pillBorder),
                        modifier = Modifier
                            .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
                    ) {
                        AnimatedContent(
                            targetState = rightMode,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                                    .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.90f))
                            },
                            label = "ai_topbar_right_morph"
                        ) { mode ->
                            when (mode) {
                                AiTopRightMode.SETTINGS_ONLY -> {
                                    IconButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier.testTag("ai_top_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "AI Settings",
                                            tint = palette.primaryText,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                                AiTopRightMode.TEMP_AND_SETTINGS -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        IconButton(
                                            onClick = onToggleTempChat,
                                            modifier = Modifier.testTag("ai_top_temp_chat_button")
                                        ) {
                                            DashedBubbleIcon(
                                                color = if (isTempChat) palette.accent else palette.primaryText,
                                                filled = isTempChat
                                            )
                                        }
                                        IconButton(
                                            onClick = onOpenSettings,
                                            modifier = Modifier.testTag("ai_top_settings_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Settings,
                                                contentDescription = "AI Settings",
                                                tint = palette.primaryText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                AiTopRightMode.MORE_MENU -> {
                                    Box {
                                        IconButton(
                                            onClick = { moreMenuExpanded = true },
                                            modifier = Modifier.testTag("ai_more_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreHoriz,
                                                contentDescription = "Conversation options",
                                                tint = palette.primaryText,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = moreMenuExpanded,
                                            onDismissRequest = { moreMenuExpanded = false },
                                            containerColor = palette.sheetBg
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Share / Invite Group", color = palette.primaryText) },
                                                leadingIcon = { Icon(Icons.Default.Share, null, tint = palette.primaryText, modifier = Modifier.size(18.dp)) },
                                                onClick = { moreMenuExpanded = false; onOpenInvite() }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        if (isTempChat) "Exit Temporary Chat" else "Temporary Chat",
                                                        color = palette.primaryText
                                                    )
                                                },
                                                leadingIcon = { DashedBubbleIcon(color = palette.primaryText, filled = isTempChat, size = 18.dp) },
                                                onClick = { moreMenuExpanded = false; onToggleTempChat() }
                                            )
                                            if (!isTempChat) {
                                                DropdownMenuItem(
                                                    text = { Text("Rename Chat", color = palette.primaryText) },
                                                    leadingIcon = { Icon(Icons.Default.Edit, null, tint = palette.primaryText, modifier = Modifier.size(18.dp)) },
                                                    onClick = { moreMenuExpanded = false; onRename() }
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = { Text("Clear Messages", color = palette.primaryText) },
                                                leadingIcon = { Icon(Icons.Default.DeleteOutline, null, tint = palette.primaryText, modifier = Modifier.size(18.dp)) },
                                                onClick = { moreMenuExpanded = false; onClearChat() }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("AI Settings", color = palette.primaryText) },
                                                leadingIcon = { Icon(Icons.Default.Settings, null, tint = palette.primaryText, modifier = Modifier.size(18.dp)) },
                                                onClick = { moreMenuExpanded = false; onOpenSettings() }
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
    }
}

@Composable
private fun StaggeredLinesIcon(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val stroke = 2.dp.toPx()
        val y1 = size.height * 0.28f
        val y2 = size.height * 0.50f
        val y3 = size.height * 0.72f
        drawLine(color, Offset(size.width * 0.14f, y1), Offset(size.width * 0.72f, y1), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.14f, y2), Offset(size.width * 0.86f, y2), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.30f, y3), Offset(size.width * 0.76f, y3), stroke, StrokeCap.Round)
    }
}

@Composable
fun DashedBubbleIcon(color: Color, filled: Boolean = false, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
        val strokeWidth = 1.8.dp.toPx()
        if (filled) {
            drawOval(
                color = color.copy(alpha = 0.18f),
                topLeft = Offset(2f, 2f),
                size = Size(this.size.width - 4f, this.size.height - 5f)
            )
        }
        drawRoundRect(
            color = color,
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(this.size.width - strokeWidth * 2, this.size.height - strokeWidth * 2.4f),
            cornerRadius = CornerRadius(this.size.width * 0.44f, this.size.height * 0.44f),
            style = Stroke(width = strokeWidth, pathEffect = dash, cap = StrokeCap.Round)
        )
    }
}

/**
 * Upper floating frosted composer matching all 4 reference states:
 * - State 1 & 4: single-line glass pill `[+ | Message CineNexus | mic | dark waveform orb]`
 * - State 2: expands smoothly upward into a rounded white card with multi-line template text
 *   and bottom toolbar `[+ | ... | mic | dark ↑ Send orb]`
 * - State 3 (loading): mic icon tucks away and dark orb morphs cleanly into a Stop square (`■`)
 */
@Composable
fun AiFloatingComposer(
    palette: AiChatPalette,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isLoading: Boolean,
    isExpanded: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onOpenPlusMenu: () -> Unit,
    onMicClick: () -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onOpenVoiceMode: () -> Unit,
    activeSenderChip: AiChatMember? = null,
    onClearSenderChip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val hasText = value.isNotBlank()
    val cardMode = (isExpanded || value.contains('\n') || value.length > 42) && !isLoading
    val orbState = when {
        isLoading -> ComposerOrbState.STOP
        hasText -> ComposerOrbState.SEND
        else -> ComposerOrbState.WAVEFORM
    }
    val orbScale by animateFloatAsState(
        targetValue = if (orbState == ComposerOrbState.SEND) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "ai_orb_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (cardMode) palette.cardBg else palette.pillBg,
        animationSpec = tween(180),
        label = "ai_composer_bg"
    )

    val cornerRadius = if (cardMode) 26.dp else 30.dp

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor,
        border = BorderStroke(1.dp, palette.pillBorder),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .shadow(
                elevation = if (cardMode) 14.dp else 10.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
    ) {
        if (cardMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeSenderChip != null) {
                    SenderChipPill(activeSenderChip, onClearSenderChip)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp, max = 160.dp)
                        .padding(end = 8.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.secondaryText
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        textStyle = TextStyle(
                            color = palette.primaryText,
                            fontSize = 16.sp,
                            lineHeight = 23.sp
                        ),
                        cursorBrush = SolidColor(palette.primaryText),
                        maxLines = 7,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Default
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { onFocusChange(it.isFocused) }
                            .testTag("ai_chat_input")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onOpenPlusMenu,
                        modifier = Modifier.testTag("ai_composer_plus_button")
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Quick actions",
                            tint = palette.primaryText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMicClick,
                            modifier = Modifier.testTag("ai_composer_mic_button")
                        ) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = "Voice dictation",
                                tint = palette.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(2.dp))
                        ComposerActionOrb(
                            palette = palette,
                            orbState = orbState,
                            scale = orbScale,
                            onSend = onSend,
                            onStop = onStop,
                            onOpenVoiceMode = onOpenVoiceMode
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(start = 4.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenPlusMenu,
                    modifier = Modifier.testTag("ai_composer_plus_button")
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Quick actions",
                        tint = palette.primaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (activeSenderChip != null) {
                    SenderChipPill(activeSenderChip, onClearSenderChip)
                    Spacer(Modifier.width(6.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                            color = palette.secondaryText,
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.primaryText,
                            fontSize = 15.5.sp,
                            lineHeight = 21.sp
                        ),
                        cursorBrush = SolidColor(palette.primaryText),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { if (hasText && !isLoading) onSend() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { onFocusChange(it.isFocused) }
                            .testTag("ai_chat_input")
                    )
                }

                if (!isLoading) {
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier.testTag("ai_composer_mic_button")
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Voice dictation",
                            tint = palette.primaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                ComposerActionOrb(
                    palette = palette,
                    orbState = orbState,
                    scale = orbScale,
                    onSend = onSend,
                    onStop = onStop,
                    onOpenVoiceMode = onOpenVoiceMode
                )
            }
        }
    }
}

private enum class ComposerOrbState {
    WAVEFORM,
    SEND,
    STOP
}

@Composable
private fun ComposerActionOrb(
    palette: AiChatPalette,
    orbState: ComposerOrbState,
    scale: Float,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onOpenVoiceMode: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(palette.actionOrbBg)
            .clickable {
                when (orbState) {
                    ComposerOrbState.STOP -> onStop()
                    ComposerOrbState.SEND -> onSend()
                    ComposerOrbState.WAVEFORM -> onOpenVoiceMode()
                }
            }
            .testTag("ai_chat_send_button"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = orbState,
            transitionSpec = {
                (scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = 0.62f)) + fadeIn(tween(120)))
                    .togetherWith(scaleOut(targetScale = 0.65f) + fadeOut(tween(90)))
            },
            label = "ai_orb_morph"
        ) { state ->
            when (state) {
                ComposerOrbState.STOP -> {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop response",
                        tint = palette.actionOrbIcon,
                        modifier = Modifier.size(18.dp)
                    )
                }
                ComposerOrbState.SEND -> {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Send prompt",
                        tint = palette.actionOrbIcon,
                        modifier = Modifier.size(20.dp)
                    )
                }
                ComposerOrbState.WAVEFORM -> {
                    AnimatedWaveformGlyph(
                        color = palette.actionOrbIcon,
                        active = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SenderChipPill(member: AiChatMember, onClear: (() -> Unit)?) {
    Surface(
        onClick = { onClear?.invoke() },
        shape = CircleShape,
        color = Color(member.colorHex).copy(alpha = 0.16f)
    ) {
        Text(
            text = "${member.name} ×",
            color = Color(member.colorHex),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Lower floating frosted 4-tab bar matching all 4 reference screenshots:
 * `[ Chat | For You | Story | More ]` + detached circular action button on the right
 * that morphs between Temporary Chat (dashed bubble) on empty threads and New Chat (`✎`) on active ones.
 */
@Composable
fun AiBottomFloatingBar(
    palette: AiChatPalette,
    activeView: Int,
    hasConversation: Boolean,
    isTempChat: Boolean,
    onSelectView: (Int) -> Unit,
    onOpenMore: () -> Unit,
    onDetachedAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 4-tab frosted capsule
        Surface(
            shape = CircleShape,
            color = palette.pillBg,
            border = BorderStroke(1.dp, palette.pillBorder),
            modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.09f), spotColor = Color.Black.copy(alpha = 0.08f))
                .testTag("ai_bottom_floating_tabs")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AiTabPillItem(
                    label = "Chat",
                    selected = activeView == 0,
                    palette = palette,
                    icon = {
                        Icon(
                            imageVector = if (activeView == 0) Icons.Default.ChatBubble else Icons.Default.ChatBubbleOutline,
                            contentDescription = "Chat",
                            tint = palette.primaryText,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    onClick = { onSelectView(0) },
                    modifier = Modifier.weight(1f).testTag("ai_tab_chat")
                )
                AiTabPillItem(
                    label = "For You",
                    selected = activeView == 1,
                    palette = palette,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Mood,
                            contentDescription = "For You",
                            tint = palette.primaryText,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    onClick = { onSelectView(1) },
                    modifier = Modifier.weight(1f).testTag("ai_tab_for_you")
                )
                AiTabPillItem(
                    label = "Story",
                    selected = activeView == 3,
                    palette = palette,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Story Lab",
                            tint = palette.primaryText,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    onClick = { onSelectView(3) },
                    modifier = Modifier.weight(1f).testTag("ai_tab_story")
                )
                AiTabPillItem(
                    label = "More",
                    selected = activeView == 2,
                    palette = palette,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = "More tools",
                            tint = palette.primaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onOpenMore,
                    modifier = Modifier.weight(1f).testTag("ai_tab_more")
                )
            }
        }

        // Detached circular floating action button (Temporary Chat <-> New Chat)
        Surface(
            onClick = onDetachedAction,
            shape = CircleShape,
            color = palette.pillBg,
            border = BorderStroke(
                width = if (isTempChat && !hasConversation) 1.5.dp else 1.dp,
                color = if (isTempChat && !hasConversation) palette.accent.copy(alpha = 0.65f) else palette.pillBorder
            ),
            modifier = Modifier
                .size(60.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.09f), spotColor = Color.Black.copy(alpha = 0.08f))
                .testTag("ai_detached_action_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = hasConversation,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.66f)) + fadeIn(tween(140)))
                            .togetherWith(scaleOut(targetScale = 0.72f) + fadeOut(tween(100)))
                    },
                    label = "ai_detached_fab_morph"
                ) { showNewChat ->
                    if (showNewChat) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "New chat",
                            tint = palette.primaryText,
                            modifier = Modifier.size(26.dp)
                        )
                    } else {
                        DashedBubbleIcon(
                            color = if (isTempChat) palette.accent else palette.primaryText,
                            filled = isTempChat,
                            size = 22.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTabPillItem(
    label: String,
    selected: Boolean,
    palette: AiChatPalette,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) palette.tabActivePill else Color.Transparent,
        animationSpec = tween(180),
        label = "ai_tab_bg"
    )
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            icon()
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = palette.primaryText.copy(alpha = if (selected) 1f else 0.80f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StackedMemberAvatars(
    members: List<AiChatMember>,
    avatarSize: Dp = 26.dp,
    borderColor: Color = Color.White,
    maxVisible: Int = 3,
    modifier: Modifier = Modifier
) {
    val shown = members.take(maxVisible)
    val overlap = avatarSize * 0.34f
    val totalWidth = avatarSize + (avatarSize - overlap) * (shown.size - 1).coerceAtLeast(0)

    Box(
        modifier = modifier
            .width(totalWidth)
            .height(avatarSize),
        contentAlignment = Alignment.CenterStart
    ) {
        shown.forEachIndexed { idx, member ->
            val offsetX = (avatarSize - overlap) * idx
            MemberInitialAvatar(
                name = member.name,
                color = Color(member.colorHex),
                size = avatarSize,
                modifier = Modifier
                    .offset(x = offsetX)
                    .border(1.8.dp, borderColor, CircleShape)
            )
        }
    }
}

@Composable
fun MemberInitialAvatar(
    name: String,
    color: Color,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    val initials = remember(name) {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(1).uppercase()
            else -> "?"
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontSize = (size.value * 0.38f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AnimatedWaveformGlyph(color: Color, active: Boolean) {
    val transition = rememberInfiniteTransition(label = "ai_waveform_bars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 620 else 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ai_waveform_phase"
    )
    val baseHeights = listOf(7f, 13f, 17f, 11f, 7f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        baseHeights.forEachIndexed { idx, base ->
            val wave = kotlin.math.sin((phase * 2f * Math.PI) + idx * 1.05).toFloat()
            val mod = if (active) 0.55f + 0.45f * kotlin.math.abs(wave) else 0.88f + 0.12f * wave
            Box(
                modifier = Modifier
                    .width(2.2.dp)
                    .height((base * mod).dp)
                    .background(color, CircleShape)
            )
        }
    }
}
