package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.CookieEntry
import com.example.browser.CookieSheetState
import com.example.browser.CookieViewMode
import com.example.browser.UrlUtils
import com.example.ui.theme.CodeSurfaceDark
import com.example.ui.theme.CodeTextDark
import com.example.ui.theme.VelaMonoFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookieInspectorSheet(
    state: CookieSheetState,
    onViewModeChange: (CookieViewMode) -> Unit,
    onLoadDomainCookies: (String) -> Unit,
    onRefresh: () -> Unit,
    onCopyAllRaw: () -> Unit,
    onCopyJson: () -> Unit,
    onCopySingle: (CookieEntry) -> Unit,
    onImportRaw: (String, Boolean) -> Unit,
    onSaveSingle: (String, String) -> Unit,
    onDeleteSingle: (String) -> Unit,
    onClearSite: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var domainInput by remember(state.targetUrl) { mutableStateOf(state.targetUrl) }
    var showImportDialog by remember { mutableStateOf(false) }
    var editingCookie by remember { mutableStateOf<CookieEntry?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showDomainEditor by remember { mutableStateOf(state.targetUrl.isBlank()) }

    val host = UrlUtils.extractHost(state.targetUrl)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cookie,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.cookies_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "${state.entries.size} টি",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = host.ifBlank { "যেকোনো সাইটের URL লিখুন" },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = VelaMonoFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showDomainEditor = !showDomainEditor },
                    )
                }
                IconButton(
                    onClick = { showDomainEditor = !showDomainEditor },
                    modifier = Modifier.testTag("cookie_domain_search_toggle"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "অন্য URL চেক করুন",
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("cookie_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reload),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            // Custom domain lookup bar
            if (showDomainEditor) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        singleLine = true,
                        label = { Text("সাইট URL (যেমন: m.facebook.com)") },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = VelaMonoFont),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cookie_domain_input"),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Button(
                        onClick = {
                            onLoadDomainCookies(domainInput)
                            showDomainEditor = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("cookie_load_domain_button"),
                    ) {
                        Text("দেখুন")
                    }
                }
            }

            // Segmented view switcher: RAW / তালিকা / JSON
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CookieViewMode.entries.forEach { mode ->
                    val selected = state.viewMode == mode
                    Surface(
                        onClick = { onViewModeChange(mode) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                        shadowElevation = if (selected) 1.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("cookie_tab_${mode.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Main Cookie Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 190.dp, max = 330.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                if (state.targetUrl.isBlank()) {
                    CookieEmptyMessage(
                        title = "কোনো ওয়েবসাইট খোলা নেই",
                        subtitle = "আগে একটি সাইটে যান অথবা উপরে যেকোনো URL লিখে কুকিজ চেক করুন।",
                    )
                } else if (state.entries.isEmpty()) {
                    CookieEmptyMessage(
                        title = "এই সাইটে কোনো কুকিজ পাওয়া যায়নি",
                        subtitle = "লগইন করার পর রিলোড করুন অথবা নিচের 'যোগ করুন' বাটন দিয়ে কুকিজ ইমপোর্ট করুন।",
                    )
                } else {
                    when (state.viewMode) {
                        CookieViewMode.RAW -> {
                            CodeBlockBox(content = state.rawCookies)
                        }
                        CookieViewMode.JSON -> {
                            CodeBlockBox(content = state.jsonCookies)
                        }
                        CookieViewMode.LIST -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 6.dp),
                            ) {
                                items(state.entries, key = { it.name }) { entry ->
                                    CookieEntryCard(
                                        entry = entry,
                                        onCopy = { onCopySingle(entry) },
                                        onEdit = { editingCookie = entry },
                                        onDelete = { onDeleteSingle(entry.name) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Primary Via-style 1-Tap Copy Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        if (state.viewMode == CookieViewMode.JSON) onCopyJson() else onCopyAllRaw()
                    },
                    enabled = state.entries.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("cookie_copy_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.viewMode == CookieViewMode.JSON) {
                            stringResource(R.string.copy_json)
                        } else {
                            "সব কুকিজ কপি করুন"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        enabled = state.targetUrl.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cookie_add_import_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("যোগ / ইমপোর্ট")
                    }
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        enabled = state.entries.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cookie_clear_site_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.clear_site_cookies))
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        ImportCookieDialog(
            onDismiss = { showImportDialog = false },
            onSaveBulk = { raw, reload ->
                onImportRaw(raw, reload)
                showImportDialog = false
            },
            onSaveSingle = { name, value ->
                onSaveSingle(name, value)
                showImportDialog = false
            },
        )
    }

    editingCookie?.let { entry ->
        EditCookieDialog(
            entry = entry,
            onDismiss = { editingCookie = null },
            onSave = { newVal ->
                onSaveSingle(entry.name, newVal)
                editingCookie = null
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("সাইটের কুকিজ মুছবেন?") },
            text = { Text("$host এর সব কুকিজ মুছে যাবে এবং লগআউট হয়ে যেতে পারে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearSite()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("বাতিল")
                }
            },
        )
    }
}

@Composable
private fun CodeBlockBox(content: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp, max = 300.dp),
        color = CodeSurfaceDark,
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
        ) {
            SelectionContainer {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = VelaMonoFont,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                    ),
                    color = CodeTextDark,
                )
            }
        }
    }
}

@Composable
private fun CookieEntryCard(
    entry: CookieEntry,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable { expanded = !expanded },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = VelaMonoFont,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy),
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "এডিট",
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_clear),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = entry.value.ifBlank { "(empty)" },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = VelaMonoFont,
                    fontSize = 11.5.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) 12 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 10.dp, bottom = 6.dp),
            )
        }
    }
}

@Composable
private fun CookieEmptyMessage(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Cookie,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            modifier = Modifier.size(40.dp),
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ImportCookieDialog(
    onDismiss: () -> Unit,
    onSaveBulk: (String, Boolean) -> Unit,
    onSaveSingle: (String, String) -> Unit,
) {
    var bulkMode by remember { mutableStateOf(true) }
    var rawText by remember { mutableStateOf("") }
    var reloadAfter by remember { mutableStateOf(true) }
    var nameText by remember { mutableStateOf("") }
    var valueText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কুকিজ যোগ / ইমপোর্ট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = { bulkMode = true },
                        shape = RoundedCornerShape(8.dp),
                        color = if (bulkMode) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f).height(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("RAW পেস্ট", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Surface(
                        onClick = { bulkMode = false },
                        shape = RoundedCornerShape(8.dp),
                        color = if (!bulkMode) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f).height(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("একক", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                if (bulkMode) {
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        label = { Text("name1=val1; name2=val2") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = VelaMonoFont),
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "সেভ করার পর পেজ রিলোড",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(checked = reloadAfter, onCheckedChange = { reloadAfter = it })
                    }
                } else {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("নাম (Key)") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = VelaMonoFont),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text("মান (Value)") },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = VelaMonoFont),
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bulkMode) onSaveBulk(rawText, reloadAfter)
                    else onSaveSingle(nameText, valueText)
                },
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("সেভ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        },
    )
}

@Composable
private fun EditCookieDialog(
    entry: CookieEntry,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember { mutableStateOf(entry.value) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = VelaMonoFont),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("নতুন মান (Value)") },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = VelaMonoFont),
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = { onSave(value) }) { Text("আপডেট") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        },
    )
}
