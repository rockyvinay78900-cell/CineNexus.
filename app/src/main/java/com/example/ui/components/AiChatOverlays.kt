package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AiChatMember
import com.example.data.model.AiChatThread
import com.example.data.model.UserAccount

/**
 * Panel 3: Slide-out frosted Sidebar Drawer with Search, AI tool shortcuts,
 * Group chats (stacked avatars), Your chats history, and user profile footer.
 */
@Composable
fun AiSidebarDrawerOverlay(
    visible: Boolean,
    palette: AiChatPalette,
    threads: List<AiChatThread>,
    activeThreadId: String,
    activeView: Int,
    account: UserAccount?,
    onDismiss: () -> Unit,
    onSelectView: (Int) -> Unit,
    onSelectThread: (String) -> Unit,
    onNewChat: (Boolean) -> Unit,
    onDeleteThread: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredThreads = remember(threads, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) threads
        else threads.filter { it.title.contains(q, ignoreCase = true) }
    }
    val groupThreads = remember(filteredThreads) { filteredThreads.filter { it.isGroup } }
    val soloThreads = remember(filteredThreads) { filteredThreads.filterNot { it.isGroup } }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (palette.isDark) 0.56f else 0.28f))
                    .clickable(onClick = onDismiss)
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = spring(dampingRatio = 0.92f, stiffness = Spring.StiffnessMedium)
            )
        ) {
            Surface(
                color = palette.sidebarBg,
                shadowElevation = 24.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f)
                    .widthIn(max = 320.dp)
                    .testTag("ai_sidebar_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    // Search bar + compose new chat button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.sidebarSelected,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = palette.secondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search",
                                            color = palette.secondaryText,
                                            fontSize = 15.sp
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = palette.primaryText, fontSize = 15.sp),
                                        cursorBrush = SolidColor(palette.accent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ai_sidebar_search_input")
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                onNewChat(false)
                                onSelectView(0)
                                onDismiss()
                            },
                            shape = CircleShape,
                            color = palette.sidebarSelected,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_sidebar_new_chat_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "New chat",
                                    tint = palette.primaryText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item {
                            SidebarShortcutRow(
                                icon = Icons.Default.AutoAwesome,
                                label = "CineNexus AI",
                                active = activeView == 0,
                                palette = palette,
                                onClick = { onSelectView(0); onDismiss() }
                            )
                            SidebarShortcutRow(
                                icon = Icons.Default.Mood,
                                label = "For You Picks",
                                active = activeView == 1,
                                palette = palette,
                                onClick = { onSelectView(1); onDismiss() }
                            )
                            SidebarShortcutRow(
                                icon = Icons.Default.GraphicEq,
                                label = "Voice Mode",
                                active = activeView == 2,
                                palette = palette,
                                onClick = { onSelectView(2); onDismiss() }
                            )
                            SidebarShortcutRow(
                                icon = Icons.Default.MenuBook,
                                label = "Story Lab",
                                active = activeView == 3,
                                palette = palette,
                                onClick = { onSelectView(3); onDismiss() }
                            )
                            SidebarShortcutRow(
                                icon = Icons.Default.Settings,
                                label = "AI Settings",
                                active = false,
                                palette = palette,
                                onClick = { onOpenSettings(); onDismiss() }
                            )
                        }

                        if (groupThreads.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "Group chats",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.secondaryText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            items(groupThreads, key = { it.id }) { thread ->
                                SidebarThreadRow(
                                    thread = thread,
                                    selected = activeView == 0 && thread.id == activeThreadId,
                                    palette = palette,
                                    onClick = {
                                        onSelectThread(thread.id)
                                        onSelectView(0)
                                        onDismiss()
                                    },
                                    onDelete = { onDeleteThread(thread.id) }
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Your chats",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.secondaryText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        items(soloThreads, key = { it.id }) { thread ->
                            SidebarThreadRow(
                                thread = thread,
                                selected = activeView == 0 && thread.id == activeThreadId,
                                palette = palette,
                                onClick = {
                                    onSelectThread(thread.id)
                                    onSelectView(0)
                                    onDismiss()
                                },
                                onDelete = { onDeleteThread(thread.id) }
                            )
                        }
                    }

                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 8.dp))

                    // Bottom user profile bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenSettings(); onDismiss() }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!account?.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = account?.photoUrl,
                                contentDescription = account?.displayName ?: "Account",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            MemberInitialAvatar(
                                name = account?.displayName ?: "Guest",
                                color = palette.accent,
                                size = 34.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account?.displayName ?: "CineNexus Guest",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (account != null) "Google Connected" else "Saved on device",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarShortcutRow(
    icon: ImageVector,
    label: String,
    active: Boolean,
    palette: AiChatPalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) palette.sidebarSelected else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) palette.accent else palette.primaryText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = palette.primaryText
            )
        }
    }
}

@Composable
private fun SidebarThreadRow(
    thread: AiChatThread,
    selected: Boolean,
    palette: AiChatPalette,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) palette.sidebarSelected else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = thread.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = palette.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (thread.isGroup && thread.members.isNotEmpty()) {
                StackedMemberAvatars(
                    members = thread.members,
                    avatarSize = 20.dp,
                    borderColor = if (selected) palette.sidebarSelected else palette.sidebarBg,
                    maxVisible = 3
                )
            }
            if (selected) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete chat",
                        tint = palette.secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Panel 2: Spring-animated Invite & Share bottom sheet matching the reference share sheet:
 * - Preview card (`Join "<Thread Title>"`)
 * - Member avatars + inline Add Friend input (switches thread to Group Chat!)
 * - Real native Share Sheet (`Intent.ACTION_SEND`), Copy Link, New Group, Copy Transcript
 */
@Composable
fun AiInviteShareSheetOverlay(
    visible: Boolean,
    palette: AiChatPalette,
    thread: AiChatThread?,
    onDismiss: () -> Unit,
    onAddMember: (String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onPostAsMember: (AiChatMember) -> Unit,
    onNewGroupChat: () -> Unit,
    onBanner: (String) -> Unit
) {
    val context = LocalContext.current
    var newMemberName by remember { mutableStateOf("") }
    val shareLink = "https://cinenexus.app/chat/${thread?.id ?: "movie-night"}"
    val threadTitle = thread?.title ?: "Movie Night"

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (palette.isDark) 0.56f else 0.30f))
                    .clickable(onClick = onDismiss)
            )
        }

        AnimatedVisibility(
            visible = visible && thread != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(180)
            )
        ) {
            Surface(
                color = palette.sheetBg,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                shadowElevation = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_invite_share_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp)
                            .height(4.dp)
                            .background(palette.divider, CircleShape)
                    )

                    // Preview header card matching Panel 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.sidebarSelected,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Join \"$threadTitle\"",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "cinenexus.app · Invite friends to movie chat",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryText
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.secondaryText)
                        }
                    }

                    // Group members horizontal strip + add member input
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!thread?.members.isNullOrEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(thread!!.members, key = { it.id }) { member ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .widthIn(min = 56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                onPostAsMember(member)
                                                onDismiss()
                                            }
                                            .padding(vertical = 4.dp, horizontal = 4.dp)
                                    ) {
                                        Box {
                                            MemberInitialAvatar(
                                                name = member.name,
                                                color = Color(member.colorHex),
                                                size = 46.dp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .align(Alignment.TopEnd)
                                                    .clip(CircleShape)
                                                    .background(palette.actionOrbBg)
                                                    .clickable { onRemoveMember(member.id) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Remove ${member.name}",
                                                    tint = palette.actionOrbIcon,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.sidebarSelected,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.PersonAdd, null, tint = palette.secondaryText, modifier = Modifier.size(18.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (newMemberName.isEmpty()) {
                                            Text("Add friend name (e.g. Maya)", color = palette.secondaryText, fontSize = 14.sp)
                                        }
                                        BasicTextField(
                                            value = newMemberName,
                                            onValueChange = { newMemberName = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = palette.primaryText, fontSize = 14.sp),
                                            cursorBrush = SolidColor(palette.accent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("ai_invite_name_input")
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = {
                                    if (newMemberName.isNotBlank()) {
                                        onAddMember(newMemberName)
                                        newMemberName = ""
                                    }
                                },
                                shape = CircleShape,
                                color = palette.accent,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_invite_add_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = "Add member", tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }

                    // Quick real share / copy action circles matching Panel 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ShareCircleAction(
                            icon = Icons.Default.Share,
                            label = "Share",
                            bg = Color(0xFF0EA5E9),
                            iconTint = Color.White,
                            palette = palette
                        ) {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Join \"$threadTitle\" on CineNexus")
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Join my CineNexus movie chat \"$threadTitle\": $shareLink"
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Invite to Movie Chat"))
                        }

                        ShareCircleAction(
                            icon = Icons.Default.ContentCopy,
                            label = "Copy Link",
                            bg = palette.sidebarSelected,
                            iconTint = palette.primaryText,
                            palette = palette
                        ) {
                            copyToClipboard(context, "CineNexus Invite", shareLink)
                            onBanner("Invite link copied!")
                        }

                        ShareCircleAction(
                            icon = Icons.Default.GroupAdd,
                            label = "New Group",
                            bg = Color(0xFF10B981),
                            iconTint = Color.White,
                            palette = palette
                        ) {
                            onNewGroupChat()
                            onDismiss()
                        }

                        ShareCircleAction(
                            icon = Icons.Default.MenuBook,
                            label = "Copy Chat",
                            bg = palette.sidebarSelected,
                            iconTint = palette.primaryText,
                            palette = palette
                        ) {
                            val transcript = thread?.messages.orEmpty().joinToString("\n\n") { m ->
                                val speaker = when {
                                    m.isUser -> "You"
                                    !m.senderName.isNullOrBlank() -> m.senderName
                                    else -> "CineNexus AI"
                                }
                                "$speaker: ${m.text}"
                            }
                            copyToClipboard(context, threadTitle, transcript)
                            onBanner("Chat transcript copied!")
                        }
                    }

                    Text(
                        text = "Note: Group threads stay saved on this device until you share the link.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryText,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareCircleAction(
    icon: ImageVector,
    label: String,
    bg: Color,
    iconTint: Color,
    palette: AiChatPalette,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = bg,
            modifier = Modifier
                .size(54.dp)
                .shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(22.dp))
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.primaryText,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Lightweight `+` composer quick-actions sheet.
 */
@Composable
fun AiPlusActionsOverlay(
    visible: Boolean,
    palette: AiChatPalette,
    onDismiss: () -> Unit,
    onSelectPrompt: (String) -> Unit,
    onOpenForYou: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenStoryLab: () -> Unit,
    onOpenInvite: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(150)), exit = fadeOut(tween(130))) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable(onClick = onDismiss)
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring(dampingRatio = 0.84f)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(160))
        ) {
            Surface(
                color = palette.sheetBg,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                shadowElevation = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Quick actions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText
                    )
                    SidebarShortcutRow(Icons.Default.GroupAdd, "Invite friends to movie chat", false, palette) {
                        onDismiss(); onOpenInvite()
                    }
                    SidebarShortcutRow(Icons.Default.Mood, "Open For You mood tuner", false, palette) {
                        onDismiss(); onOpenForYou()
                    }
                    SidebarShortcutRow(Icons.Default.GraphicEq, "Start Voice Mode", false, palette) {
                        onDismiss(); onOpenVoice()
                    }
                    SidebarShortcutRow(Icons.Default.MenuBook, "Open Story Lab dossier", false, palette) {
                        onDismiss(); onOpenStoryLab()
                    }
                    HorizontalDivider(color = palette.divider)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val quick = listOf(
                            "Best 2024 thrillers",
                            "Plan a sci-fi marathon",
                            "Hidden gem Indian dramas"
                        )
                        items(quick) { p ->
                            Surface(
                                onClick = { onDismiss(); onSelectPrompt(p) },
                                shape = CircleShape,
                                color = palette.sidebarSelected
                            ) {
                                Text(
                                    text = p,
                                    color = palette.primaryText,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating "More" tab sheet keeping the main 4-tab bar ultra-minimal while preserving
 * Voice Mode, Group Chats, Invite Friends, Temporary Chat, and AI Settings one tap away.
 */
@Composable
fun AiMoreSheetOverlay(
    visible: Boolean,
    palette: AiChatPalette,
    isTempChat: Boolean,
    onDismiss: () -> Unit,
    onOpenVoice: () -> Unit,
    onNewGroupChat: () -> Unit,
    onOpenInvite: () -> Unit,
    onToggleTempChat: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(150)), exit = fadeOut(tween(130))) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (palette.isDark) 0.52f else 0.24f))
                    .clickable(onClick = onDismiss)
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring(dampingRatio = 0.84f)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(160))
        ) {
            Surface(
                color = palette.sheetBg,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_more_sheet")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 8.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(palette.divider, CircleShape)
                    )
                    Text(
                        text = "More tools",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    SidebarShortcutRow(Icons.Default.GraphicEq, "Voice Mode", false, palette) {
                        onDismiss(); onOpenVoice()
                    }
                    SidebarShortcutRow(Icons.Default.GroupAdd, "New Group Chat", false, palette) {
                        onDismiss(); onNewGroupChat()
                    }
                    SidebarShortcutRow(Icons.Default.PersonAdd, "Invite friends to chat", false, palette) {
                        onDismiss(); onOpenInvite()
                    }
                    Surface(
                        onClick = { onDismiss(); onToggleTempChat() },
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DashedBubbleIcon(
                                color = if (isTempChat) palette.accent else palette.primaryText,
                                filled = isTempChat,
                                size = 20.dp
                            )
                            Text(
                                text = if (isTempChat) "Exit Temporary Chat" else "Start Temporary Chat",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.primaryText
                            )
                        }
                    }
                    HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                    SidebarShortcutRow(Icons.Default.Settings, "AI Provider & Settings", false, palette) {
                        onDismiss(); onOpenSettings()
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}
