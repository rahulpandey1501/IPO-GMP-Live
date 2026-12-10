package com.cynide.ipogmp.domain

import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.ClosedStatusFilter
import com.cynide.ipogmp.model.IpoFilterState
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoSortOption
import com.cynide.ipogmp.model.IpoStatus
import com.cynide.ipogmp.model.IpoTab

object IpoQueryEngine {
    fun filterAndSort(
        items: List<IpoItem>,
        tab: IpoTab,
        filter: IpoFilterState,
        sortOption: IpoSortOption,
        ascending: Boolean,
        alertConfig: AlertConfig,
        todayIso: String = IpoDateUtils.todayIstIsoDate(),
    ): List<IpoItem> {
        val query = filter.searchQuery.trim()
        val filtered = items.filter { item ->
            matchesTab(item, tab) &&
                matchesCategories(item, filter) &&
                matchesClosedStatuses(item, tab, filter) &&
                matchesSearch(item, query) &&
                (!filter.onlyClosingToday || IpoDateUtils.isClosingToday(item, todayIso)) &&
                (!filter.onlyPositiveGmp || (item.gmpPercent ?: Double.NEGATIVE_INFINITY) > 0.0) &&
                (!filter.onlyAboveThreshold || matchesActiveThreshold(item, alertConfig)) &&
                (filter.minGmpPercent == null || (item.gmpPercent ?: Double.NEGATIVE_INFINITY) >= filter.minGmpPercent) &&
                (filter.minFireRating <= 0 || item.fireRating >= filter.minFireRating) &&
                (!filter.onlyWithAlert || alertConfig.perIpoThresholds.containsKey(item.id))
        }

        val comparator = when (sortOption) {
            IpoSortOption.GMP_PERCENT -> Comparator<IpoItem> { a, b ->
                val aVal = a.gmpPercent
                val bVal = b.gmpPercent
                when {
                    aVal == null && bVal == null -> a.name.compareTo(b.name, ignoreCase = true)
                    aVal == null -> 1
                    bVal == null -> -1
                    else -> if (ascending) aVal.compareTo(bVal) else bVal.compareTo(aVal)
                }
            }
            IpoSortOption.SUBSCRIPTION -> Comparator<IpoItem> { a, b ->
                val aVal = parseSubscriptionMultiplier(a.subscription)
                val bVal = parseSubscriptionMultiplier(b.subscription)
                when {
                    aVal == null && bVal == null -> a.name.compareTo(b.name, ignoreCase = true)
                    aVal == null -> 1
                    bVal == null -> -1
                    else -> if (ascending) aVal.compareTo(bVal) else bVal.compareTo(aVal)
                }
            }
            IpoSortOption.TRENDING -> Comparator<IpoItem> { a, b ->
                val aScore = trendingScore(a)
                val bScore = trendingScore(b)
                val primary = if (ascending) aScore.compareTo(bScore) else bScore.compareTo(aScore)
                if (primary != 0) primary else a.name.compareTo(b.name, ignoreCase = true)
            }
            IpoSortOption.DATE -> Comparator<IpoItem> { a, b ->
                val aDate = primaryDateKey(a, tab)
                val bDate = primaryDateKey(b, tab)
                when {
                    aDate.isBlank() && bDate.isBlank() -> a.name.compareTo(b.name, ignoreCase = true)
                    aDate.isBlank() -> 1
                    bDate.isBlank() -> -1
                    else -> if (ascending) aDate.compareTo(bDate) else bDate.compareTo(aDate)
                }
            }
            IpoSortOption.NAME -> Comparator<IpoItem> { a, b ->
                if (ascending) a.name.compareTo(b.name, ignoreCase = true)
                else b.name.compareTo(a.name, ignoreCase = true)
            }
        }
        return filtered.sortedWith(comparator)
    }

    fun parseSubscriptionMultiplier(raw: String): Double? {
        val cleaned = raw.trim().lowercase().removeSuffix("x").replace(",", "").trim()
        return cleaned.toDoubleOrNull()
    }

    private fun trendingScore(item: IpoItem): Double {
        val fireComponent = item.fireRating * 100.0
        val gmpComponent = (item.gmpPercent ?: 0.0).coerceIn(-50.0, 200.0)
        val subComponent = (parseSubscriptionMultiplier(item.subscription) ?: 0.0).coerceAtMost(200.0) * 0.5
        return fireComponent + gmpComponent + subComponent
    }

    fun countByTab(items: List<IpoItem>): Map<IpoTab, Int> = mapOf(
        IpoTab.CURRENT to items.count { matchesTab(it, IpoTab.CURRENT) },
        IpoTab.UPCOMING to items.count { matchesTab(it, IpoTab.UPCOMING) },
        IpoTab.CLOSED to items.count { matchesTab(it, IpoTab.CLOSED) },
    )

    fun countClosingToday(
        items: List<IpoItem>,
        todayIso: String = IpoDateUtils.todayIstIsoDate(),
    ): Int = items.count { IpoDateUtils.isClosingToday(it, todayIso) }

    fun countByCategoryForTab(items: List<IpoItem>, tab: IpoTab): Map<com.cynide.ipogmp.model.IpoCategory, Int> {
        val tabItems = items.filter { matchesTab(it, tab) }
        return mapOf(
            com.cynide.ipogmp.model.IpoCategory.MAINBOARD to tabItems.count { it.category == com.cynide.ipogmp.model.IpoCategory.MAINBOARD },
            com.cynide.ipogmp.model.IpoCategory.SME to tabItems.count { it.category == com.cynide.ipogmp.model.IpoCategory.SME },
        )
    }

    private fun matchesTab(item: IpoItem, tab: IpoTab): Boolean = when (tab) {
        IpoTab.CURRENT -> item.status == IpoStatus.OPEN
        IpoTab.UPCOMING -> item.status == IpoStatus.UPCOMING
        IpoTab.CLOSED -> item.status == IpoStatus.CLOSED || item.status.isListed
    }

    private fun matchesCategories(item: IpoItem, filter: IpoFilterState): Boolean =
        filter.selectedCategories.isEmpty() || item.category in filter.selectedCategories

    private fun matchesClosedStatuses(
        item: IpoItem,
        tab: IpoTab,
        filter: IpoFilterState,
    ): Boolean {
        if (tab != IpoTab.CLOSED || filter.selectedClosedStatuses.isEmpty()) return true
        val itemClosedStatus = when (item.status) {
            IpoStatus.CLOSED -> ClosedStatusFilter.AWAITING_LISTING
            IpoStatus.LISTED_GAIN -> ClosedStatusFilter.LISTED_GAIN
            IpoStatus.LISTED_LOSS -> ClosedStatusFilter.LISTED_LOSS
            else -> return false
        }
        return itemClosedStatus in filter.selectedClosedStatuses
    }

    private fun matchesActiveThreshold(item: IpoItem, config: AlertConfig): Boolean {
        val gmp = item.gmpPercent ?: return false
        val threshold = config.perIpoThresholds[item.id]
            ?: if (config.globalEnabled) config.globalThresholdPercent else return false
        return gmp >= threshold
    }

    private fun matchesSearch(item: IpoItem, query: String): Boolean {
        if (query.isEmpty()) return true
        return item.name.contains(query, ignoreCase = true) ||
            item.exchangeBadge.contains(query, ignoreCase = true)
    }

    private fun primaryDateKey(item: IpoItem, tab: IpoTab): String = when (tab) {
        IpoTab.CURRENT -> item.sortCloseDate.ifBlank { item.sortOpenDate }
        IpoTab.UPCOMING -> item.sortOpenDate.ifBlank { item.sortListingDate }
        IpoTab.CLOSED -> item.sortListingDate.ifBlank { item.sortCloseDate }
    }
}
