package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityPost
import com.example.data.model.CompareItem
import com.example.data.model.GeneratedProfile
import com.example.data.model.Playstyle
import com.example.data.model.PostComment
import com.example.data.model.SensitivityNumbers
import com.example.data.model.UiState
import com.example.ui.components.GoldNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    postsState: UiState<List<CommunityPost>>,
    commentsState: UiState<List<PostComment>>,
    activeCommentPostId: String?,
    likedPostIds: Set<String>,
    playstyleFilter: Playstyle?,
    currentUserId: String,
    isAdmin: Boolean,
    defaultGenerated: GeneratedProfile,
    onFilterChange: (Playstyle?) -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (postId: String, text: String, onDone: () -> Unit) -> Unit,
    onDeleteComment: (postId: String, commentId: String) -> Unit,
    onDeletePost: (String) -> Unit,
    onCreatePost: (title: String, body: String, deviceName: String, brand: String, ramGb: Int, playstyle: Playstyle, numbers: SensitivityNumbers, onDone: () -> Unit) -> Unit,
    onPinCompare: (CompareItem) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SectionHeader(
                title = "Community",
                subtitle = "Player-shared starting points",
                trailing = {
                    Surface(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("community_new_post_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Create post",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Post",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill("All", playstyleFilter == null) { onFilterChange(null) }
                Playstyle.entries.forEach { style ->
                    FilterPill(style.displayName, playstyleFilter == style) { onFilterChange(style) }
                }
            }
        }

        when (postsState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldPrimary)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(postsState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val filtered = postsState.data.filter { post ->
                    playstyleFilter == null || post.parsedPlaystyle == playstyleFilter
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No community posts yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Be the first to share your tuned starting point!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            GoldNeonButton(
                                text = "Create First Post",
                                onClick = { showCreateDialog = true }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { post ->
                            CommunityPostCard(
                                post = post,
                                isLiked = post.id in likedPostIds,
                                canDelete = post.authorId == currentUserId || isAdmin,
                                onToggleLike = { onToggleLike(post) },
                                onOpenComments = { onOpenComments(post.id) },
                                onDelete = { onDeletePost(post.id) },
                                onCopy = {
                                    copyToClipboard(
                                        context,
                                        post.title,
                                        post.numbers.toClipboardText(post.deviceName, post.ramGb.toInt(), post.parsedPlaystyle)
                                    )
                                    onNotify("Copied ${post.deviceName} preset")
                                },
                                onCompare = {
                                    onPinCompare(
                                        CompareItem(
                                            id = "post_${post.id}",
                                            label = post.title.take(18),
                                            deviceName = post.deviceName,
                                            ramGb = post.ramGb.toInt(),
                                            playstyle = post.parsedPlaystyle,
                                            numbers = post.numbers
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePostDialog(
            initial = defaultGenerated,
            onDismiss = { showCreateDialog = false },
            onPublish = { title, body ->
                onCreatePost(
                    title,
                    body,
                    defaultGenerated.device.fullName,
                    defaultGenerated.device.brand,
                    defaultGenerated.ramGb,
                    defaultGenerated.playstyle,
                    defaultGenerated.numbers
                ) { showCreateDialog = false }
            }
        )
    }

    if (activeCommentPostId != null) {
        var commentText by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { onOpenComments(null) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text("Comments", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                when (commentsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                    is UiState.Error -> Text(commentsState.message, color = MaterialTheme.colorScheme.error)
                    is UiState.Success -> {
                        if (commentsState.data.isEmpty()) {
                            Text(
                                "No comments yet. Start the discussion!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(commentsState.data, key = { it.id }) { comment ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    comment.authorName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(comment.body, style = MaterialTheme.typography.bodyMedium)
                                            }
                                            if (comment.authorId == currentUserId || isAdmin) {
                                                IconButton(onClick = { onDeleteComment(activeCommentPostId, comment.id) }) {
                                                    Icon(
                                                        Icons.Rounded.Delete,
                                                        contentDescription = "Delete comment",
                                                        modifier = Modifier.size(18.dp),
                                                        tint = NeonCrimson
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
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it.take(400) },
                        placeholder = { Text("Write a comment...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        enabled = commentText.isNotBlank(),
                        onClick = {
                            onAddComment(activeCommentPostId, commentText) { commentText = "" }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("comment_send_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send comment",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        modifier = Modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    isLiked: Boolean,
    canDelete: Boolean,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onCompare: () -> Unit
) {
    TacticalCard(modifier = Modifier.fillMaxWidth().testTag("post_card_${post.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        post.authorName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${post.deviceName} • ${post.ramGb}GB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SpecBadge(post.parsedPlaystyle.displayName, NeonOrange)
        }

        Spacer(Modifier.height(10.dp))
        Text(post.title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            post.body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CompactStatPill("GEN", post.general.toInt(), GoldPrimary, Modifier.weight(1f))
            CompactStatPill("RED", post.redDot.toInt(), NeonOrange, Modifier.weight(1f))
            CompactStatPill("2X", post.scope2x.toInt(), NeonCrimson, Modifier.weight(1f))
            CompactStatPill("4X", post.scope4x.toInt(), GoldPrimary, Modifier.weight(1f))
            CompactStatPill("SNP", post.sniperScope.toInt(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onToggleLike,
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier.height(48.dp).testTag("like_post_${post.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Icon(
                            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isLiked) "Unlike" else "Like",
                            tint = if (isLiked) NeonCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${post.likesCount}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    onClick = onOpenComments,
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier.height(48.dp).testTag("comments_post_${post.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Icon(
                            Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${post.commentsCount}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Row {
                IconButton(onClick = onCompare) {
                    Icon(Icons.Rounded.CompareArrows, contentDescription = "Compare this post", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy sensitivity numbers", modifier = Modifier.size(20.dp))
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = NeonCrimson, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatPill(label: String, value: Int, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$value", style = MaterialTheme.typography.labelLarge.copy(fontFamily = ChakraPetchFamily), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CreatePostDialog(
    initial: GeneratedProfile,
    onDismiss: () -> Unit,
    onPublish: (title: String, body: String) -> Unit
) {
    var title by remember { mutableStateOf("${initial.device.model} ${initial.playstyle.displayName}") }
    var body by remember { mutableStateOf("Starting point tuned for ${initial.ramGb}GB RAM (${initial.device.refreshRateHz}Hz). Adjust General ±5 after testing.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Your Setup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Attaching active profile: ${initial.device.fullName} (${initial.ramGb}GB • ${initial.playstyle.displayName})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(600) },
                    label = { Text("Description & Tips") },
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().length >= 3 && body.trim().length >= 5,
                onClick = { onPublish(title, body) }
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
