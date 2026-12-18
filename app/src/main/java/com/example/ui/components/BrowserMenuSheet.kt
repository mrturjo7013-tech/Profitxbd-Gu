package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.browser.BrowserTab
import com.example.browser.ThemeMode

private data class MenuAction(
    val label: String,
    val icon: ImageVector,
    val highlighted: Boolean = false,
    val active: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMenuSheet(
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    themeMode: ThemeMode,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onCookies: () -> Unit,
    onToggleBookmark: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onToggleDesktop: () -> Unit,
    onNewIncognito: () -> Unit,
    onFindInPage: () -> Unit,
    onShare: () -> Unit,
    onCopyUrl: () -> Unit,
    onCycleTheme: () -> Unit,
    onClearData: () -> Unit,
    onSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val actions = listOf(
        MenuAction("কুকিজ", Icons.Outlined.Cookie, highlighted = true, testTag = "menu_cookies", onClick = onCookies),
        MenuAction(
            label = if (isBookmarked) "সংরক্ষিত" else "বুকমার্ক +",
            icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkAdd,
            active = isBookmarked,
            testTag = "menu_toggle_bookmark",
            onClick = onToggleBookmark,
        ),
        MenuAction("বুকমার্ক", Icons.Outlined.Bookmarks, testTag = "menu_bookmarks", onClick = onBookmarks),
        MenuAction("ইতিহাস", Icons.Outlined.History, testTag = "menu_history", onClick = onHistory),
        MenuAction("ডেস্কটপ", Icons.Outlined.DesktopWindows, active = activeTab.isDesktopMode, testTag = "menu_desktop", onClick = onToggleDesktop),
        MenuAction("ইনকগনিটো", Icons.Rounded.Shield, active = activeTab.isIncognito, testTag = "menu_incognito", onClick = onNewIncognito),
        MenuAction("খুঁজুন", Icons.Outlined.FindInPage, testTag = "menu_find", onClick = onFindInPage),
        MenuAction("শেয়ার", Icons.Outlined.Share, testTag = "menu_share", onClick = onShare),
        MenuAction("লিংক কপি", Icons.Outlined.ContentCopy, testTag = "menu_copy_url", onClick = onCopyUrl),
        MenuAction(themeMode.labelBn, Icons.Outlined.DarkMode, testTag = "menu_theme", onClick = onCycleTheme),
        MenuAction("ডেটা মুছুন", Icons.Outlined.CleaningServices, testTag = "menu_clear_data", onClick = onClearData),
        MenuAction("সেটিংস", Icons.Outlined.Settings, testTag = "menu_settings", onClick = onSettings),
    )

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
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            // Compact navigation strip (Back, Forward, Reload, Home)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onDismiss(); onBack() }, enabled = activeTab.canGoBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "পিছনে",
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = { onDismiss(); onForward() }, enabled = activeTab.canGoForward) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "সামনে",
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = { onDismiss(); onReload() }, enabled = !activeTab.isHome) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "রিলোড",
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = { onDismiss(); onHome() }) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = "হোম",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))
            if (!activeTab.isHome) {
                Surface(
                    onClick = onCookies,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("menu_quick_copy_cookies_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Cookie,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "এই সাইটের কুকিজ দেখুন ও কপি করুন",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "RAW স্ট্রিং, তালিকা ও JSON ফরম্যাটে",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))
            }

            actions.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    rowItems.forEach { action ->
                        MenuGridTile(
                            action = action,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MenuGridTile(
    action: MenuAction,
    modifier: Modifier = Modifier,
) {
    val bg = when {
        action.highlighted -> MaterialTheme.colorScheme.primaryContainer
        action.active -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
    }
    val tint = when {
        action.highlighted -> MaterialTheme.colorScheme.primary
        action.active -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = action.onClick)
            .testTag(action.testTag)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(
                    width = if (action.highlighted || action.active) 1.dp else 0.dp,
                    color = tint.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (action.highlighted || action.active) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (action.highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
