package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppContent
import com.example.data.model.CommunityPost
import com.example.data.model.DeviceSpec
import com.example.data.model.DeviceSubmission
import com.example.data.model.SensitivityNumbers
import com.example.data.model.SubmissionStatus
import com.example.data.model.UiState
import com.example.ui.components.GoldNeonButton
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange

@Composable
fun AdminScreen(
    devices: List<DeviceSpec>,
    postsState: UiState<List<CommunityPost>>,
    submissionsState: UiState<List<DeviceSubmission>>,
    content: AppContent,
    onBack: () -> Unit,
    onSaveDevice: (DeviceSpec, existingId: String?, onDone: () -> Unit) -> Unit,
    onDeleteDevice: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onUpdatePost: (postId: String, title: String, body: String, numbers: SensitivityNumbers, onDone: () -> Unit) -> Unit,
    onReviewSubmission: (DeviceSubmission, approve: Boolean) -> Unit,
    onUpdateContent: (headline: String, announcement: String, tip: String, creatorNote: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var tab by remember { mutableIntStateOf(0) }
    var showAddDevice by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<CommunityPost?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text(
                    "ADMIN PANEL",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = ChakraPetchFamily),
                    color = GoldPrimary
                )
                Text(
                    "Manage phones, posts, requests & content",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Phones") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Posts") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Inbox") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Content") })
        }

        when (tab) {
            0 -> {
                val cloudDevices = devices.filter { it.source == "CLOUD" }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GoldNeonButton(
                            text = "Add New Phone Model",
                            testTag = "admin_add_device_button",
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF140D00))
                            },
                            onClick = { showAddDevice = true }
                        )
                    }
                    item {
                        Text(
                            "Cloud-Added Models (${cloudDevices.size}) • Verified Built-in (${devices.size - cloudDevices.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(cloudDevices, key = { it.id }) { dev ->
                        TacticalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dev.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${dev.ramOptionsGb.joinToString("/")}GB • ${dev.refreshRateHz}Hz • ${dev.touchSamplingHz}Hz",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteDevice(dev.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete phone", tint = NeonCrimson)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val posts = (postsState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (posts.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No community posts to moderate.")
                            }
                        }
                    }
                    items(posts, key = { it.id }) { post ->
                        TacticalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(post.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "By ${post.authorName} • ${post.deviceName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { editingPost = post }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit post", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { onDeletePost(post.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = NeonCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val subs = (submissionsState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (subs.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No pending device submissions.")
                            }
                        }
                    }
                    items(subs, key = { it.id }) { sub ->
                        TacticalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sub.brand} ${sub.model}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "By ${sub.authorName} • ${sub.ramGb}GB • ${sub.refreshRateHz}Hz • ${sub.touchSamplingHz}Hz",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SpecBadge(
                                    sub.parsedStatus.label.uppercase(),
                                    when (sub.parsedStatus) {
                                        SubmissionStatus.APPROVED -> EmeraldSuccess
                                        SubmissionStatus.REJECTED -> NeonCrimson
                                        SubmissionStatus.PENDING -> NeonOrange
                                    }
                                )
                            }
                            if (!sub.notes.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(sub.notes, style = MaterialTheme.typography.bodySmall)
                            }
                            if (sub.parsedStatus == SubmissionStatus.PENDING) {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onReviewSubmission(sub, true) }) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Approve & Add")
                                    }
                                    TextButton(onClick = { onReviewSubmission(sub, false) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reject", color = NeonCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                var headline by remember(content.headline) { mutableStateOf(content.headline) }
                var announcement by remember(content.announcement) { mutableStateOf(content.announcement) }
                var tip by remember(content.featuredTip) { mutableStateOf(content.featuredTip) }
                var note by remember(content.creatorNote) { mutableStateOf(content.creatorNote) }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = headline,
                            onValueChange = { headline = it.take(120) },
                            label = { Text("Headline") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = announcement,
                            onValueChange = { announcement = it.take(400) },
                            label = { Text("Announcement") },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = tip,
                            onValueChange = { tip = it.take(300) },
                            label = { Text("Featured Tip") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(240) },
                            label = { Text("Creator Note") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        GoldNeonButton(
                            text = "Publish Live Content",
                            testTag = "admin_publish_content_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onUpdateContent(headline, announcement, tip, note) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDevice) {
        AddDeviceDialog(
            onDismiss = { showAddDevice = false },
            onSave = { spec ->
                onSaveDevice(spec, null) { showAddDevice = false }
            }
        )
    }

    editingPost?.let { post ->
        EditPostDialog(
            post = post,
            onDismiss = { editingPost = null },
            onSave = { title, body, numbers ->
                onUpdatePost(post.id, title, body, numbers) { editingPost = null }
            }
        )
    }
}

@Composable
private fun AddDeviceDialog(
    onDismiss: () -> Unit,
    onSave: (DeviceSpec) -> Unit
) {
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var ram by remember { mutableStateOf("8,12") }
    var hz by remember { mutableStateOf("120") }
    var touch by remember { mutableStateOf("240") }
    var chipset by remember { mutableStateOf("") }
    var offset by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Phone to Cloud Catalog") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, singleLine = true)
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, singleLine = true)
                OutlinedTextField(value = chipset, onValueChange = { chipset = it }, label = { Text("Chipset") }, singleLine = true)
                OutlinedTextField(value = ram, onValueChange = { ram = it }, label = { Text("RAM GB (comma-separated)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hz, onValueChange = { hz = it.filter(Char::isDigit).take(3) },
                        label = { Text("Hz") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = touch, onValueChange = { touch = it.filter(Char::isDigit).take(4) },
                        label = { Text("Touch Hz") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
                OutlinedTextField(
                    value = offset,
                    onValueChange = { offset = it.take(3) },
                    label = { Text("Base Offset (-25..25)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                enabled = brand.isNotBlank() && model.isNotBlank(),
                onClick = {
                    val ramList = ram.split(",").mapNotNull { it.trim().toLongOrNull()?.coerceIn(2L, 24L) }.ifEmpty { listOf(8L) }
                    onSave(
                        DeviceSpec(
                            brand = brand.trim(),
                            model = model.trim(),
                            chipset = chipset.trim().ifBlank { "Verified Spec" },
                            ramOptionsGb = ramList,
                            refreshRateHz = (hz.toLongOrNull() ?: 60L).coerceIn(60L, 240L),
                            touchSamplingHz = (touch.toLongOrNull() ?: 120L).coerceIn(60L, 1000L),
                            screenInches = 6.67,
                            dpiHint = 450L,
                            baseGeneralOffset = (offset.toLongOrNull() ?: 0L).coerceIn(-25L, 25L),
                            releaseYear = 2025L
                        )
                    )
                }
            ) { Text("Save Device") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditPostDialog(
    post: CommunityPost,
    onDismiss: () -> Unit,
    onSave: (String, String, SensitivityNumbers) -> Unit
) {
    var title by remember { mutableStateOf(post.title) }
    var body by remember { mutableStateOf(post.body) }
    var gen by remember { mutableStateOf("${post.general}") }
    var red by remember { mutableStateOf("${post.redDot}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Post Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it.take(80) }, label = { Text("Title") })
                OutlinedTextField(value = body, onValueChange = { body = it.take(600) }, label = { Text("Body") }, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = gen, onValueChange = { gen = it.filter(Char::isDigit).take(3) }, label = { Text("General") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = red, onValueChange = { red = it.filter(Char::isDigit).take(3) }, label = { Text("Red Dot") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().length >= 3 && body.trim().length >= 5,
                onClick = {
                    onSave(
                        title,
                        body,
                        post.numbers.copy(
                            general = (gen.toIntOrNull() ?: post.general.toInt()).coerceIn(0, 200),
                            redDot = (red.toIntOrNull() ?: post.redDot.toInt()).coerceIn(0, 200)
                        )
                    )
                }
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
