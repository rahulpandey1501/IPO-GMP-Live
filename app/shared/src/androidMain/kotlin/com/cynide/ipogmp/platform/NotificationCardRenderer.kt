package com.cynide.ipogmp.platform

import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.cynide.ipogmp.app.shared.R
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.model.TriggeredAlert
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

internal enum class AlertUrgency {
    CLOSING_TODAY,
    CLOSING_TOMORROW,
    NORMAL,
}

internal object NotificationCardRenderer {

    fun urgencyFor(alert: TriggeredAlert): AlertUrgency {
        val closeIso = alert.sortCloseDate.trim()
        if (closeIso.isBlank()) return AlertUrgency.NORMAL
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        if (closeIso == fmt.format(cal.time)) return AlertUrgency.CLOSING_TODAY
        cal.add(Calendar.DAY_OF_YEAR, 1)
        if (closeIso == fmt.format(cal.time)) return AlertUrgency.CLOSING_TOMORROW
        return AlertUrgency.NORMAL
    }

    fun buildCollapsedView(context: Context, alerts: List<TriggeredAlert>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.notif_gmp_collapsed)
        val top = alerts.first()
        if (alerts.size == 1) {
            val endLabel = when (urgencyFor(top)) {
                AlertUrgency.CLOSING_TODAY -> "Closes today"
                AlertUrgency.CLOSING_TOMORROW -> "Closes tomorrow"
                AlertUrgency.NORMAL -> top.closeDate.takeIf { it.isNotBlank() }?.let { "Ends $it" }.orEmpty()
            }
            val sub = buildString {
                append(shortCat(top.category))
                if (endLabel.isNotEmpty()) append(" · ").append(endLabel)
            }
            views.setTextViewText(R.id.notif_title, top.ipoName)
            views.setTextViewText(R.id.notif_subtitle, sub)
            views.setTextViewText(R.id.notif_gmp_pct, "+${formatPct(top.gmpPercent)}%")
        } else {
            val closingToday = alerts.count { urgencyFor(it) == AlertUrgency.CLOSING_TODAY }
            val sub = if (closingToday > 0) {
                "${top.ipoName} & ${alerts.size - 1} more · $closingToday closing today"
            } else {
                "${top.ipoName} & ${alerts.size - 1} more"
            }
            views.setTextViewText(R.id.notif_title, "${alerts.size} IPOs above GMP target")
            views.setTextViewText(R.id.notif_subtitle, sub)
            views.setTextViewText(R.id.notif_gmp_pct, "+${formatPct(top.gmpPercent)}%")
        }
        return views
    }

    fun buildExpandedView(context: Context, alerts: List<TriggeredAlert>): RemoteViews {
        return if (alerts.size == 1) {
            buildSingleExpanded(context, alerts.first())
        } else {
            buildMultiExpanded(context, alerts)
        }
    }

    private fun buildSingleExpanded(context: Context, alert: TriggeredAlert): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.notif_gmp_single_expanded)
        val urgency = urgencyFor(alert)
        val catLabel = if (alert.category == IpoCategory.MAINBOARD) "Mainboard" else "SME"
        val targetLabel = if (alert.isCustomAlert) {
            "Custom ≥${formatPct(alert.thresholdPercent)}%"
        } else {
            "Target ≥${formatPct(alert.thresholdPercent)}%"
        }
        val meta = buildString {
            append(catLabel).append(" · ").append(targetLabel)
            if (urgency == AlertUrgency.NORMAL && alert.closeDate.isNotBlank()) {
                append(" · Ends ").append(alert.closeDate)
            }
        }

        views.setTextViewText(R.id.notif_name, alert.ipoName)
        views.setTextViewText(R.id.notif_gmp_pct, "+${formatPct(alert.gmpPercent)}%")
        views.setTextViewText(R.id.notif_meta, meta)

        when (urgency) {
            AlertUrgency.CLOSING_TODAY -> {
                views.setTextViewText(R.id.notif_urgency_today, "Closes today · Last day to apply")
                views.setViewVisibility(R.id.notif_urgency_today, View.VISIBLE)
                views.setViewVisibility(R.id.notif_urgency_tomorrow, View.GONE)
            }
            AlertUrgency.CLOSING_TOMORROW -> {
                val suffix = alert.closeDate.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                views.setTextViewText(R.id.notif_urgency_tomorrow, "Closes tomorrow$suffix")
                views.setViewVisibility(R.id.notif_urgency_tomorrow, View.VISIBLE)
                views.setViewVisibility(R.id.notif_urgency_today, View.GONE)
            }
            AlertUrgency.NORMAL -> {
                views.setViewVisibility(R.id.notif_urgency_today, View.GONE)
                views.setViewVisibility(R.id.notif_urgency_tomorrow, View.GONE)
            }
        }
        return views
    }

    private fun buildMultiExpanded(context: Context, alerts: List<TriggeredAlert>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.notif_gmp_multi_expanded)
        val rows = listOf(
            RowIds(R.id.notif_row_1, R.id.notif_row_1_name, R.id.notif_row_1_meta, R.id.notif_row_1_pct),
            RowIds(R.id.notif_row_2, R.id.notif_row_2_name, R.id.notif_row_2_meta, R.id.notif_row_2_pct),
            RowIds(R.id.notif_row_3, R.id.notif_row_3_name, R.id.notif_row_3_meta, R.id.notif_row_3_pct),
        )
        alerts.take(rows.size).forEachIndexed { index, alert ->
            val ids = rows[index]
            val endLabel = when (urgencyFor(alert)) {
                AlertUrgency.CLOSING_TODAY -> "Closes today"
                AlertUrgency.CLOSING_TOMORROW -> "Closes tomorrow"
                AlertUrgency.NORMAL -> alert.closeDate.takeIf { it.isNotBlank() }?.let { "Ends $it" }.orEmpty()
            }
            val meta = buildString {
                append(shortCat(alert.category))
                if (endLabel.isNotEmpty()) append(" · ").append(endLabel)
            }
            views.setViewVisibility(ids.container, View.VISIBLE)
            views.setTextViewText(ids.name, alert.ipoName)
            views.setTextViewText(ids.meta, meta)
            views.setTextViewText(ids.pct, "+${formatPct(alert.gmpPercent)}%")
        }

        if (alerts.size > rows.size) {
            views.setTextViewText(R.id.notif_more, "+${alerts.size - rows.size} more IPOs")
            views.setViewVisibility(R.id.notif_more, View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.notif_more, View.GONE)
        }
        return views
    }

    private fun shortCat(category: IpoCategory): String =
        if (category == IpoCategory.MAINBOARD) "Main" else "SME"

    private fun formatPct(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    private data class RowIds(val container: Int, val name: Int, val meta: Int, val pct: Int)
}
