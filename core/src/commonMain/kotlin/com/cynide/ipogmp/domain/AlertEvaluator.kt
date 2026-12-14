package com.cynide.ipogmp.domain

import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoStatus
import com.cynide.ipogmp.model.TriggeredAlert

data class AlertEvaluationResult(
    val newlyTriggered: List<TriggeredAlert>,
    val allMatching: List<TriggeredAlert>,
    val unreadMatching: List<TriggeredAlert>,
    val updatedNotifiedThresholds: Map<Int, Double>,
    val prunedAcknowledgedIpoIds: Set<Int>,
    val prunedSeenAlertKeys: Set<String>,
)

object AlertEvaluator {
    fun evaluate(
        items: List<IpoItem>,
        config: AlertConfig,
        todayIso: String = IpoDateUtils.todayIstIsoDate(),
    ): AlertEvaluationResult {
        val allMatching = mutableListOf<TriggeredAlert>()
        val newlyTriggered = mutableListOf<TriggeredAlert>()
        // Reset per-IPO deduplication once per IST day unless notifyOnce is enabled.
        val priorNotified = if (config.notifyOnce || config.lastNotifiedDateIso == todayIso) {
            config.notifiedThresholds
        } else {
            emptyMap()
        }
        val updatedNotified = mutableMapOf<Int, Double>()
        val activeOpenMatchingIds = mutableSetOf<Int>()

        for (item in items) {
            if (!item.status.isActiveForAlerts) continue
            val gmpPercent = item.gmpPercent ?: continue
            val customThreshold = config.perIpoThresholds[item.id]
            val effectiveThreshold = when {
                customThreshold != null -> customThreshold
                config.globalEnabled -> config.globalThresholdPercent
                else -> null
            } ?: continue

            if (gmpPercent >= effectiveThreshold) {
                val alert = TriggeredAlert(
                    ipoId = item.id,
                    ipoName = item.name,
                    gmpPercent = gmpPercent,
                    gmpAmount = item.gmpAmount,
                    thresholdPercent = effectiveThreshold,
                    isCustomAlert = customThreshold != null,
                    status = item.status,
                    category = item.category,
                    price = item.price,
                    estListingPrice = item.estListingPrice,
                    closeDate = item.closeDate,
                    sortCloseDate = item.sortCloseDate,
                )
                allMatching.add(alert)
                if (item.status == IpoStatus.OPEN) {
                    activeOpenMatchingIds.add(item.id)
                    updatedNotified[item.id] = effectiveThreshold
                    if (item.id !in config.acknowledgedIpoIds) {
                        val previousNotifiedThreshold = priorNotified[item.id]
                        if (previousNotifiedThreshold == null || previousNotifiedThreshold != effectiveThreshold) {
                            newlyTriggered.add(alert)
                        }
                    }
                }
            }
        }

        // Rank by threshold priority: custom targets first (highest threshold -> highest GMP), then global (highest GMP)
        val comparator = compareByDescending<TriggeredAlert> { it.isCustomAlert }
            .thenByDescending { it.thresholdPercent }
            .thenByDescending { it.gmpPercent }

        val sortedAll = allMatching.sortedWith(comparator)
        val sortedNew = newlyTriggered.sortedWith(comparator)
        val activeKeys = sortedAll.mapTo(mutableSetOf()) { it.alertKey }
        val prunedSeen = config.seenAlertKeys.intersect(activeKeys)
        val prunedAcknowledged = config.acknowledgedIpoIds.intersect(activeOpenMatchingIds)
        val unread = sortedAll.filter { it.alertKey !in prunedSeen }

        return AlertEvaluationResult(
            newlyTriggered = sortedNew,
            allMatching = sortedAll,
            unreadMatching = unread,
            updatedNotifiedThresholds = updatedNotified,
            prunedAcknowledgedIpoIds = prunedAcknowledged,
            prunedSeenAlertKeys = prunedSeen,
        )
    }
}
