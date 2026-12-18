package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ContentPasteGo
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.SearchEngine
import com.example.browser.UrlUtils
import com.example.data.BookmarkEntity
import com.example.ui.theme.IncognitoAccent
import com.example.ui.theme.IncognitoBg
import com.example.ui.theme.IncognitoOnSurface
import com.example.ui.theme.IncognitoSurface
import com.example.ui.theme.VelaDisplayFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeStartPage(
    speedDial: List<BookmarkEntity>,
    searchEngine: SearchEngine,
    isIncognito: Boolean,
    onSearchClick: () -> Unit,
    onPasteAndGo: () -> Unit,
    onShortcutClick: (BookmarkEntity) -> Unit,
    onShortcutLongClick: (BookmarkEntity) -> Unit,
    onAddShortcutClick: () -> Unit,
    onOpenCookies: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isIncognito) IncognitoBg else MaterialTheme.colorScheme.background
    val glowPrimary = if (isIncognito) IncognitoAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    val glowSecondary = if (isIncognito) Color(0xFF4C1D95).copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
    val titleColor = if (isIncognito) IncognitoOnSurface else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (isIncognito) IncognitoAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowPrimary, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.16f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowSecondary, Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.72f),
                        radius = size.width * 0.65f,
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.82f, size.height * 0.72f),
                )
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(68.dp))

            // Brand mark
            VelaLogoMark(
                isIncognito = isIncognito,
                modifier = Modifier.size(62.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isIncognito) "Vela Private" else "Vela",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = VelaDisplayFont,
                    letterSpacing = (-1).sp,
                ),
                color = titleColor,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isIncognito) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = IncognitoAccent,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = if (isIncognito) {
                        "ইনকগনিটো মোড · ইতিহাস সেভ হবে না"
                    } else {
                        "দ্রুত ব্রাউজিং ও সহজ কুকিজ টুল"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Sleek Via-inspired pill search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("home_search_bar")
                    .clip(RoundedCornerShape(30.dp))
                    .clickable(onClick = onSearchClick),
                shape = RoundedCornerShape(30.dp),
                color = if (isIncognito) IncognitoSurface else MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 1.dp,
                            color = if (isIncognito) {
                                IncognitoAccent.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = RoundedCornerShape(30.dp),
                        )
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isIncognito) IncognitoAccent.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.primaryContainer,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = searchEngine.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = VelaDisplayFont,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isIncognito) IncognitoAccent else MaterialTheme.colorScheme.primary,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isIncognito) IncognitoOnSurface.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    IconButton(
                        onClick = onPasteAndGo,
                        modifier = Modifier.testTag("home_paste_go_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPasteGo,
                            contentDescription = stringResource(R.string.cd_paste_go),
                            tint = if (isIncognito) IncognitoAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isIncognito) IncognitoAccent
                                else MaterialTheme.colorScheme.primary,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = if (isIncognito) IncognitoBg else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Speed Dial 4-column grid
            val maxPerRow = 4
            val allTiles = speedDial.take(11)
            val rows = (allTiles.map { it as BookmarkEntity? } + null).chunked(maxPerRow)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        rowItems.forEach { item ->
                            if (item != null) {
                                SpeedDialTile(
                                    bookmark = item,
                                    isIncognito = isIncognito,
                                    onClick = { onShortcutClick(item) },
                                    onLongClick = { onShortcutLongClick(item) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                AddShortcutTile(
                                    isIncognito = isIncognito,
                                    onClick = onAddShortcutClick,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        repeat(maxPerRow - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(38.dp))

            // Quick utility pills row (highlighting signature Cookie tool!)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                QuickHomeChip(
                    icon = Icons.Outlined.Cookie,
                    label = "কুকিজ টুল",
                    highlighted = true,
                    isIncognito = isIncognito,
                    testTag = "home_cookies_chip",
                    onClick = onOpenCookies,
                )
                QuickHomeChip(
                    icon = Icons.Outlined.Bookmarks,
                    label = stringResource(R.string.bookmarks_title),
                    highlighted = false,
                    isIncognito = isIncognito,
                    testTag = "home_bookmarks_chip",
                    onClick = onOpenBookmarks,
                )
                QuickHomeChip(
                    icon = Icons.Outlined.History,
                    label = stringResource(R.string.history_title),
                    highlighted = false,
                    isIncognito = isIncognito,
                    testTag = "home_history_chip",
                    onClick = onOpenHistory,
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpeedDialTile(
    bookmark: BookmarkEntity,
    isIncognito: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(bookmark.accentColorHex)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(54.dp),
            shape = RoundedCornerShape(18.dp),
            color = if (isIncognito) IncognitoSurface else MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = if (isIncognito) IncognitoAccent.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(18.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = if (isIncognito) 0.28f else 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = UrlUtils.initialBadge(bookmark.title, bookmark.url),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = VelaDisplayFont,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (isIncognito) IncognitoOnSurface else accent,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = bookmark.title,
            style = MaterialTheme.typography.labelMedium,
            color = if (isIncognito) IncognitoOnSurface.copy(alpha = 0.9f)
            else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AddShortcutTile(
    isIncognito: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("add_speed_dial_tile")
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isIncognito) IncognitoSurface.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                )
                .border(
                    width = 1.dp,
                    color = if (isIncognito) IncognitoAccent.copy(alpha = 0.25f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(18.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "শর্টকাট যোগ করুন",
                tint = if (isIncognito) IncognitoAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = "যোগ করুন",
            style = MaterialTheme.typography.labelMedium,
            color = if (isIncognito) IncognitoOnSurface.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickHomeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    isIncognito: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val container = when {
        highlighted && isIncognito -> IncognitoAccent.copy(alpha = 0.2f)
        highlighted -> MaterialTheme.colorScheme.primaryContainer
        isIncognito -> IncognitoSurface
        else -> MaterialTheme.colorScheme.surface
    }
    val content = when {
        highlighted && isIncognito -> IncognitoAccent
        highlighted -> MaterialTheme.colorScheme.primary
        isIncognito -> IncognitoOnSurface
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = container,
        tonalElevation = if (highlighted) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = if (highlighted) content.copy(alpha = 0.25f)
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(24.dp),
                )
                .padding(PaddingValues(horizontal = 15.dp, vertical = 12.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
            )
        }
    }
}

@Composable
private fun VelaLogoMark(
    isIncognito: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = if (isIncognito) IncognitoAccent else MaterialTheme.colorScheme.primary
    val accent = if (isIncognito) Color(0xFFD8B4FE) else Color(0xFF2DD4BF)
    val circleBg = if (isIncognito) IncognitoSurface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = circleBg, radius = w * 0.5f)
        drawCircle(
            color = primary.copy(alpha = 0.18f),
            radius = w * 0.5f,
            style = Stroke(width = 2.dp.toPx()),
        )
        // Main origami sail
        val sailPath = Path().apply {
            moveTo(w * 0.44f, h * 0.19f)
            lineTo(w * 0.76f, h * 0.64f)
            lineTo(w * 0.44f, h * 0.64f)
            close()
        }
        drawPath(sailPath, color = primary)

        // Left smaller sail
        val leftSail = Path().apply {
            moveTo(w * 0.40f, h * 0.32f)
            lineTo(w * 0.40f, h * 0.64f)
            lineTo(w * 0.22f, h * 0.64f)
            close()
        }
        drawPath(leftSail, color = accent)

        // Hull base
        val hull = Path().apply {
            moveTo(w * 0.20f, h * 0.70f)
            lineTo(w * 0.80f, h * 0.70f)
            lineTo(w * 0.67f, h * 0.81f)
            lineTo(w * 0.33f, h * 0.81f)
            close()
        }
        drawPath(hull, color = primary.copy(alpha = 0.85f))
    }
}
