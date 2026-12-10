package com.cynide.ipogmp.domain

import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoStatus
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

object IpoDateUtils {
    private val istZone: TimeZone = runCatching { TimeZone.of("Asia/Kolkata") }
        .getOrElse { TimeZone.currentSystemDefault() }

    private val shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    @OptIn(ExperimentalTime::class)
    fun todayIstIsoDate(): String {
        val dt = Clock.System.now().toLocalDateTime(istZone)
        val month = dt.month.number.toString().padStart(2, '0')
        val day = dt.day.toString().padStart(2, '0')
        return "${dt.year}-$month-$day"
    }

    fun isClosingToday(item: IpoItem, todayIso: String = todayIstIsoDate()): Boolean {
        if (item.status != IpoStatus.OPEN) return false
        val normalizedSortDate = item.sortCloseDate.trim().take(10)
        if (normalizedSortDate.length == 10 && normalizedSortDate == todayIso) {
            return true
        }
        // Fallback if InvestorGain omits ~Srt_Close and only provides "9-Apr" / "09 Apr"
        val parts = todayIso.split("-")
        if (parts.size == 3) {
            val monthIndex = parts[1].toIntOrNull()?.minus(1) ?: return false
            val dayInt = parts[2].toIntOrNull() ?: return false
            val monthAbbr = shortMonths.getOrNull(monthIndex) ?: return false
            val closeText = item.closeDate.trim()
            val candidate1 = "$dayInt-$monthAbbr"
            val candidate2 = "${dayInt.toString().padStart(2, '0')}-$monthAbbr"
            val candidate3 = "$dayInt $monthAbbr"
            val candidate4 = "${dayInt.toString().padStart(2, '0')} $monthAbbr"
            return closeText.equals(candidate1, ignoreCase = true) ||
                closeText.equals(candidate2, ignoreCase = true) ||
                closeText.equals(candidate3, ignoreCase = true) ||
                closeText.equals(candidate4, ignoreCase = true)
        }
        return false
    }
}
