package com.cynide.ipogmp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.cynide.ipogmp.domain.IpoDateUtils
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.FontScaleOption
import com.cynide.ipogmp.model.ThemeMode
import com.cynide.ipogmp.model.ThemePalette
import com.cynide.ipogmp.model.TriggeredAlert
import com.cynide.ipogmp.platform.PlatformServices
import com.cynide.ipogmp.ui.IpoUiState
import com.cynide.ipogmp.ui.components.UpdateTopBarAction
import com.cynide.ipogmp.ui.components.ClosingTodayPill
import com.cynide.ipogmp.ui.components.MetaTag
import com.cynide.ipogmp.ui.components.StatusPill
import com.cynide.ipogmp.ui.components.formatDecimal
import com.cynide.ipogmp.ui.components.formatPercent
import com.cynide.ipogmp.ui.components.formatRupees
import com.cynide.ipogmp.ui.components.formatSignedRupees
import com.cynide.ipogmp.ui.theme.LocalIpoColors
import com.cynide.ipogmp.ui.theme.previewSwatchColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertsScreen(
    uiState: IpoUiState,
    onUpdateGlobalAlert: (Boolean, Double) -> Unit,
    onUpdateDailySync: (Boolean) -> Unit,
    onRemovePerIpoAlert: (Int) -> Unit,
    onOpenIpo: (Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onInstallUpdate: () -> Unit = {},
    onTapUpdateStatus: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scrollState = rememberScrollState()
    val config = uiState.alertConfig
    val semantic = LocalIpoColors.current

    val customMatches = uiState.matchingAlerts.filter { it.isCustomAlert }
    val globalMatches = uiState.matchingAlerts.filterNot { it.isCustomAlert }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("GMP Alerts", fontWeight = FontWeight.Bold) },
                actions = {
                    UpdateTopBarAction(
                        state = uiState.updateDownloadState,
                        onInstall = onInstallUpdate,
                        onTapStatus = onTapUpdateStatus,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!uiState.hasNotificationPermission) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Enable Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                "Allow notifications to get alerted when IPO GMP crosses your threshold.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(onClick = onRequestNotificationPermission) {
                            Text("Allow")
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Global GMP Threshold", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "List & notify when any Open or Upcoming IPO crosses ${config.globalThresholdPercent.roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = config.globalEnabled,
                            onCheckedChange = { onUpdateGlobalAlert(it, config.globalThresholdPercent) },
                        )
                    }

                    Slider(
                        value = config.globalThresholdPercent.toFloat().coerceIn(5f, 100f),
                        onValueChange = { onUpdateGlobalAlert(config.globalEnabled, it.roundToInt().toDouble()) },
                        valueRange = 5f..100f,
                        steps = 18,
                        enabled = config.globalEnabled,
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10.0, 20.0, 30.0, 50.0).forEach { preset ->
                            AssistChip(
                                onClick = { onUpdateGlobalAlert(true, preset) },
                                label = { Text("≥ ${preset.roundToInt()}%") },
                            )
                        }
                    }
                }
            }

            // Threshold-ranked IPO list
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "IPOs Above Threshold (${uiState.matchingAlerts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Sorted by target & GMP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (uiState.matchingAlerts.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Text(
                            text = "No active IPOs currently cross your threshold. Lower the slider above or add a custom IPO alert.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    if (customMatches.isNotEmpty()) {
                        Text(
                            text = "Custom IPO Targets (${customMatches.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        customMatches.forEach { alert ->
                            val ipo = uiState.allItems.firstOrNull { it.id == alert.ipoId }
                            ThresholdAlertCard(
                                alert = alert,
                                ipo = ipo,
                                todayIso = uiState.todayIstIso,
                                onClick = { onOpenIpo(alert.ipoId) },
                            )
                        }
                    }

                    if (globalMatches.isNotEmpty()) {
                        Text(
                            text = "Global Threshold ≥ ${config.globalThresholdPercent.roundToInt()}% (${globalMatches.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.onGainContainer,
                        )
                        globalMatches.forEach { alert ->
                            val ipo = uiState.allItems.firstOrNull { it.id == alert.ipoId }
                            ThresholdAlertCard(
                                alert = alert,
                                ipo = ipo,
                                todayIso = uiState.todayIstIso,
                                onClick = { onOpenIpo(alert.ipoId) },
                            )
                        }
                    }
                }
            }

            if (config.perIpoThresholds.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Managed Per-IPO Alerts", style = MaterialTheme.typography.titleMedium)
                    config.perIpoThresholds.forEach { (ipoId, threshold) ->
                        val ipo = uiState.allItems.firstOrNull { it.id == ipoId }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onOpenIpo(ipoId) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ipo?.name ?: "IPO #$ipoId",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "Target ≥ ${threshold.roundToInt()}% · Current: ${formatPercent(ipo?.gmpPercent)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onRemovePerIpoAlert(ipoId) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove alert")
                                }
                            }
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Daily Background Sync", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Syncs latest IPO GMP data every 24 hours and checks your alerts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = config.dailySyncEnabled,
                            onCheckedChange = onUpdateDailySync,
                        )
                    }

                    uiState.lastSyncLabel?.let { label ->
                        Text(
                            text = "Last synced: $label",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThresholdAlertCard(
    alert: TriggeredAlert,
    ipo: IpoItem?,
    todayIso: String,
    onClick: () -> Unit,
) {
    val semantic = LocalIpoColors.current
    val isClosingToday = ipo != null && IpoDateUtils.isClosingToday(ipo, todayIso)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = alert.ipoName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isClosingToday) {
                        ClosingTodayPill()
                    } else {
                        StatusPill(alert.status)
                    }
                    MetaTag(alert.category.label)
                }
            }

            Spacer(Modifier.width(10.dp))

            Surface(
                color = semantic.gainContainer,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = formatPercent(alert.gmpPercent),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = semantic.onGainContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: IpoUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onThemePaletteChange: (ThemePalette) -> Unit,
    onFontScaleChange: (FontScaleOption) -> Unit,
    onOpenDataSource: () -> Unit,
    onInstallUpdate: () -> Unit = {},
    onTapUpdateStatus: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scrollState = rememberScrollState()
    val dynamicSupported = PlatformServices.supportsDynamicColor()
    val isDarkPreview = when (uiState.themeConfig.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Appearance & Settings", fontWeight = FontWeight.Bold) },
                actions = {
                    UpdateTopBarAction(
                        state = uiState.updateDownloadState,
                        onInstall = onInstallUpdate,
                        onTapStatus = onTapUpdateStatus,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme Mode", style = MaterialTheme.typography.titleMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size,
                            ),
                            onClick = { onThemeModeChange(mode) },
                            selected = uiState.themeConfig.mode == mode,
                            label = { Text(mode.label) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Text Size", style = MaterialTheme.typography.titleMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    FontScaleOption.entries.forEachIndexed { index, option ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = FontScaleOption.entries.size,
                            ),
                            onClick = { onFontScaleChange(option) },
                            selected = uiState.themeConfig.fontScale == option,
                            label = { Text(option.label, maxLines = 1) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Color Theme", style = MaterialTheme.typography.titleMedium)
                ThemePalette.entries.forEach { palette ->
                    val selected = uiState.themeConfig.palette == palette
                    val subtitle = if (palette == ThemePalette.MATERIAL_YOU && !dynamicSupported) {
                        "Uses Indigo Ledger fallback on this device"
                    } else {
                        palette.subtitle
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = if (selected) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onThemePaletteChange(palette) },
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(previewSwatchColor(palette, isDarkPreview)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(palette.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
