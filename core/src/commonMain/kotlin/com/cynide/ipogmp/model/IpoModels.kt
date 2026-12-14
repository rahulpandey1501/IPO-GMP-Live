package com.cynide.ipogmp.model

import kotlinx.serialization.Serializable

@Serializable
enum class IpoStatus(val label: String) {
    OPEN("Open"),
    UPCOMING("Upcoming"),
    CLOSED("Closed"),
    LISTED_GAIN("Listed +"),
    LISTED_LOSS("Listed -"),
    ;

    val isListed: Boolean
        get() = this == LISTED_GAIN || this == LISTED_LOSS

    val isActiveForAlerts: Boolean
        get() = this == OPEN || this == UPCOMING
}

@Serializable
enum class IpoCategory(val label: String) {
    MAINBOARD("Mainboard"),
    SME("SME"),
}

@Serializable
enum class IpoTab(val title: String) {
    CURRENT("Current"),
    UPCOMING("Upcoming"),
    CLOSED("Closed"),
}

@Serializable
enum class IpoSortOption(val label: String) {
    GMP_PERCENT("% Change"),
    SUBSCRIPTION("Subscription"),
    TRENDING("Trending"),
    DATE("Date"),
    NAME("Name"),
}

@Serializable
data class GmpTrendPoint(
    val seq: Int,
    val dateLabel: String,
    val gmpAmount: Double,
    val gmpPercent: Double?,
)

@Serializable
enum class ClosedStatusFilter(val label: String) {
    AWAITING_LISTING("Awaiting Listing"),
    LISTED_GAIN("Listed Gain"),
    LISTED_LOSS("Listed Loss"),
}

@Serializable
data class IpoItem(
    val id: Int,
    val name: String,
    val status: IpoStatus,
    val category: IpoCategory,
    val exchangeBadge: String,
    val gmpAmount: Double?,
    val gmpPercent: Double?,
    val gmpLow: Double?,
    val gmpHigh: Double?,
    val price: Double?,
    val estListingPrice: Double?,
    val ipoSize: String,
    val lotSize: Int?,
    val subscription: String,
    val peRatio: String,
    val fireRating: Int,
    val openDate: String,
    val closeDate: String,
    val boaDate: String,
    val listingDate: String,
    val sortOpenDate: String,
    val sortCloseDate: String,
    val sortListingDate: String,
    val updatedOn: String,
    val listingSummary: String?,
    val hasAnchor: Boolean,
    val detailUrl: String,
) {
    val estimatedLotProfit: Double?
        get() = if (gmpAmount != null && lotSize != null) gmpAmount * lotSize else null

    val minInvestment: Double?
        get() = if (price != null && lotSize != null) price * lotSize else null
}

@Serializable
data class IpoFilterState(
    val searchQuery: String = "",
    val selectedCategories: Set<IpoCategory> = emptySet(),
    val selectedClosedStatuses: Set<ClosedStatusFilter> = emptySet(),
    val onlyClosingToday: Boolean = false,
    val onlyPositiveGmp: Boolean = false,
    val onlyAboveThreshold: Boolean = false,
    val minGmpPercent: Double? = null,
    val minFireRating: Int = 0,
    val onlyWithAlert: Boolean = false,
) {
    val activeFilterCount: Int
        get() = selectedCategories.size +
            selectedClosedStatuses.size +
            listOf(
                onlyClosingToday,
                onlyPositiveGmp,
                onlyAboveThreshold,
                minGmpPercent != null,
                minFireRating > 0,
                onlyWithAlert,
            ).count { it }
}

@Serializable
data class AlertConfig(
    val globalEnabled: Boolean = true,
    val globalThresholdPercent: Double = 20.0,
    val dailySyncEnabled: Boolean = true,
    val notifyOnce: Boolean = false,
    val perIpoThresholds: Map<Int, Double> = emptyMap(),
    val notifiedThresholds: Map<Int, Double> = emptyMap(),
    val acknowledgedIpoIds: Set<Int> = emptySet(),
    val lastNotifiedDateIso: String? = null,
    val seenAlertKeys: Set<String> = emptySet(),
)

@Serializable
data class TriggeredAlert(
    val ipoId: Int,
    val ipoName: String,
    val gmpPercent: Double,
    val gmpAmount: Double?,
    val thresholdPercent: Double,
    val isCustomAlert: Boolean,
    val status: IpoStatus = IpoStatus.OPEN,
    val category: IpoCategory = IpoCategory.MAINBOARD,
    val price: Double? = null,
    val estListingPrice: Double? = null,
    val closeDate: String = "",
    val sortCloseDate: String = "",
) {
    val alertKey: String
        get() = "$ipoId:${thresholdPercent.toInt()}:${if (isCustomAlert) "C" else "G"}"

    val excessPercent: Double
        get() = gmpPercent - thresholdPercent
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

@Serializable
enum class ThemePalette(val label: String, val subtitle: String) {
    MATERIAL_YOU("Material You", "Dynamic wallpaper"),
    AMOLED("AMOLED", "Pure black OLED"),
    FINANCE_INDIGO("Indigo", "Crisp blue"),
    EMERALD("Emerald", "Market green"),
    OCEAN("Ocean", "Slate & teal"),
    AMBER_GOLD("Amber", "Warm gold"),
    ROSE_QUARTZ("Rose", "Soft crimson"),
    NORD_SLATE("Nord", "Frosted slate"),
}

@Serializable
enum class FontScaleOption(val label: String, val factor: Float) {
    COMPACT("Compact", 0.86f),
    SMALL("Small", 0.92f),
    NORMAL("Normal", 1.00f),
    LARGE("Large", 1.10f),
}

@Serializable
data class ThemeConfig(
    val mode: ThemeMode = ThemeMode.DARK,
    val palette: ThemePalette = ThemePalette.MATERIAL_YOU,
    val fontScale: FontScaleOption = FontScaleOption.SMALL,
)
