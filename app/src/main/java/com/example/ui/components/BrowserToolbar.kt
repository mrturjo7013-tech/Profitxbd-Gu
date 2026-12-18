package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.browser.BrowserTab
import com.example.browser.UrlUtils
import com.example.ui.theme.IncognitoAccent
import com.example.ui.theme.IncognitoBg
import com.example.ui.theme.IncognitoOnSurface
import com.example.ui.theme.IncognitoSurface
import com.example.ui.theme.SecureGreen
import com.example.ui.theme.VelaDisplayFont

@Composable
fun BrowserToolbar(
    activeTab: BrowserTab,
    tabCount: Int,
    isTopPosition: Boolean,
    onBackClick: () -> Unit,
    onForwardClick: () -> Unit,
    onHomeClick: () -> Unit,
    onAddressClick: () -> Unit,
    onCookieClick: () -> Unit,
    onReloadOrStopClick: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isIncognito = activeTab.isIncognito
    val surfaceColor = if (isIncognito) IncognitoBg else MaterialTheme.colorScheme.surface
    val pillColor = if (isIncognito) IncognitoSurface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
    val iconColor = if (isIncognito) IncognitoOnSurface else MaterialTheme.colorScheme.onSurface
    val disabledColor = iconColor.copy(alpha = 0.30f)
    val accent = if (isIncognito) IncognitoAccent else MaterialTheme.colorScheme.primary

    val progressFraction by animateFloatAsState(
        targetValue = (activeTab.progress.coerceIn(0, 100)) / 100f,
        animationSpec = tween(durationMillis = 180),
        label = "page_progress",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = surfaceColor,
        tonalElevation = 2.dp,
        shadowElevation = if (isTopPosition) 2.dp else 6.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!isTopPosition) {
                if (activeTab.isLoading) {
                    ProgressLine(progress = progressFraction, color = accent)
                } else {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = if (isIncognito) 0.25f else 0.7f,
                        ),
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val showExtendedNav = maxWidth >= 430.dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .height(60.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    // Back button
                    IconButton(
                        onClick = onBackClick,
                        enabled = activeTab.canGoBack,
                        modifier = Modifier.testTag("toolbar_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = if (activeTab.canGoBack) iconColor else disabledColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    // Show Forward & Home directly on wider screens; on compact phones keep address bar spacious
                    if (showExtendedNav) {
                        IconButton(
                            onClick = onForwardClick,
                            enabled = activeTab.canGoForward,
                            modifier = Modifier.testTag("toolbar_forward_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.cd_forward),
                                tint = if (activeTab.canGoForward) iconColor else disabledColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (!activeTab.isHome) {
                            IconButton(
                                onClick = onHomeClick,
                                modifier = Modifier.testTag("toolbar_home_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = stringResource(R.string.cd_home),
                                    tint = iconColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Spacious center Address Pill with 1-tap Cookie icon inside!
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .border(
                                width = 1.dp,
                                color = if (isIncognito) IncognitoAccent.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(22.dp),
                            )
                            .clickable(onClick = onAddressClick)
                            .testTag("toolbar_address_bar"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // 1-tap Cookie inspector button on the left of the URL pill
                            IconButton(
                                onClick = onCookieClick,
                                modifier = Modifier.testTag("toolbar_cookie_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Cookie,
                                    contentDescription = stringResource(R.string.cd_cookies),
                                    tint = when {
                                        isIncognito -> IncognitoAccent
                                        activeTab.isSecure -> SecureGreen
                                        else -> accent
                                    },
                                    modifier = Modifier.size(19.dp),
                                )
                            }

                            // Domain / Search text
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = if (activeTab.isHome) 12.dp else 0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (!activeTab.isHome && activeTab.isSecure) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (isIncognito) IncognitoAccent else SecureGreen,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                Text(
                                    text = if (activeTab.isHome) {
                                        stringResource(R.string.search_hint)
                                    } else {
                                        UrlUtils.extractHost(activeTab.url)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (activeTab.isHome) FontWeight.Normal else FontWeight.Medium,
                                    ),
                                    color = if (activeTab.isHome) iconColor.copy(alpha = 0.6f) else iconColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            // Reload / Stop button when on a webpage
                            if (!activeTab.isHome) {
                                IconButton(
                                    onClick = onReloadOrStopClick,
                                    modifier = Modifier.testTag("toolbar_reload_button"),
                                ) {
                                    Icon(
                                        imageVector = if (activeTab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                        contentDescription = stringResource(
                                            if (activeTab.isLoading) R.string.cd_stop else R.string.cd_reload,
                                        ),
                                        tint = iconColor.copy(alpha = 0.8f),
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Tab counter button (classic Via rounded square badge)
                    IconButton(
                        onClick = onTabsClick,
                        modifier = Modifier.testTag("toolbar_tabs_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(23.dp)
                                .border(
                                    width = 1.8.dp,
                                    color = iconColor,
                                    shape = RoundedCornerShape(7.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (tabCount > 99) "∞" else tabCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = VelaDisplayFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                color = iconColor,
                            )
                        }
                    }

                    // Menu button
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("toolbar_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = iconColor,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }

            if (isTopPosition) {
                if (activeTab.isLoading) {
                    ProgressLine(progress = progressFraction, color = accent)
                } else {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = if (isIncognito) 0.25f else 0.7f,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressLine(
    progress: Float,
    color: androidx.compose.ui.graphics.Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(color.copy(alpha = 0.14f)),
    ) {
        AnimatedVisibility(visible = progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .height(2.5.dp)
                    .background(color),
            )
        }
    }
}
