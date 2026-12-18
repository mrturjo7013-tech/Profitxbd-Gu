package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.BrowserSettings
import com.example.browser.SearchEngine
import com.example.browser.ThemeMode
import com.example.browser.ToolbarPosition

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: BrowserSettings,
    onUpdate: ((BrowserSettings) -> BrowserSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Search engine selector
            Text("সার্চ ইঞ্জিন", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SearchEngine.entries.forEach { engine ->
                    FilterChip(
                        selected = settings.searchEngine == engine,
                        onClick = { onUpdate { it.copy(searchEngine = engine) } },
                        label = { Text(engine.label, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Theme selector
            Text("থিম", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onUpdate { it.copy(themeMode = mode) } },
                        label = { Text(mode.labelBn, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Toolbar position
            Text("টুলবারের অবস্থান", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ToolbarPosition.entries.forEach { pos ->
                    FilterChip(
                        selected = settings.toolbarPosition == pos,
                        onClick = { onUpdate { it.copy(toolbarPosition = pos) } },
                        label = { Text(pos.labelBn, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SettingSwitchRow(
                title = "JavaScript চালু রাখুন",
                subtitle = "আধুনিক ওয়েবসাইট সঠিকভাবে চলার জন্য প্রয়োজনীয়",
                checked = settings.javaScriptEnabled,
                onCheckedChange = { enabled -> onUpdate { it.copy(javaScriptEnabled = enabled) } },
            )
            SettingSwitchRow(
                title = "থার্ড-পার্টি কুকিজ",
                subtitle = "লগইন ও সেশন ঠিক রাখার জন্য কুকিজ অনুমতি",
                checked = settings.thirdPartyCookiesEnabled,
                onCheckedChange = { enabled -> onUpdate { it.copy(thirdPartyCookiesEnabled = enabled) } },
            )
            SettingSwitchRow(
                title = "পপ-আপ ব্লক করুন",
                subtitle = "অনাকাঙ্ক্ষিত নতুন উইন্ডো বন্ধ রাখবে",
                checked = settings.blockPopups,
                onCheckedChange = { enabled -> onUpdate { it.copy(blockPopups = enabled) } },
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
