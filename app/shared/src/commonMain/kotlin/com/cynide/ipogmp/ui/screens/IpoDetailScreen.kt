package com.cynide.ipogmp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.cynide.ipogmp.domain.IpoDateUtils
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.ui.IpoUiState
import com.cynide.ipogmp.ui.components.IpoDetailPane
import com.cynide.ipogmp.ui.components.PerIpoAlertDialog

@Composable
fun IpoDetailScreen(
    item: IpoItem,
    uiState: IpoUiState,
    onBack: () -> Unit,
    onSetPerIpoAlert: (Int, Double?) -> Unit,
) {
    var showAlertDialog by rememberSaveable(item.id) { mutableStateOf(false) }

    IpoDetailPane(
        item = item,
        isClosingToday = IpoDateUtils.isClosingToday(item, uiState.todayIstIso),
        showBackButton = true,
        customAlertThreshold = uiState.alertConfig.perIpoThresholds[item.id],
        globalAlertThreshold = uiState.alertConfig.globalThresholdPercent,
        globalAlertEnabled = uiState.alertConfig.globalEnabled,
        gmpTrend = uiState.trendByIpoId[item.id] ?: uiState.selectedIpoTrend,
        isTrendLoading = uiState.isTrendLoading,
        logoBitmap = uiState.logoBitmapByIpoId[item.id] ?: uiState.selectedIpoLogoBitmap,
        onBack = onBack,
        onEditAlert = { showAlertDialog = true },
    )

    if (showAlertDialog) {
        PerIpoAlertDialog(
            item = item,
            currentThreshold = uiState.alertConfig.perIpoThresholds[item.id],
            defaultThreshold = uiState.alertConfig.globalThresholdPercent,
            onDismiss = { showAlertDialog = false },
            onSave = { threshold ->
                onSetPerIpoAlert(item.id, threshold)
                showAlertDialog = false
            },
        )
    }
}
