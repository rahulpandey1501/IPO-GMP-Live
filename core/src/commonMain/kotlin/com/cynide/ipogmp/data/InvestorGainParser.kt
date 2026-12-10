package com.cynide.ipogmp.data

import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class InvestorGainPage(
    val items: List<IpoItem>,
    val totalPages: Int,
    val totalRecords: Int,
    val currentPage: Int,
)

object InvestorGainParser {
    private val json = Json { ignoreUnknownKeys = true }

    private val htmlTagRegex = Regex("<[^>]+>")
    private val gmpBoldRegex = Regex("<b>\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*</b>")
    private val gmpPercentRegex = Regex("\\(([+-]?\\d+(?:\\.\\d+)?)%\\)")
    private val gmpRangeRegex = Regex("([+-]?\\d+(?:\\.\\d+)?)\\s*↓\\s*/\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*↑")
    private val exchangeBadgeRegex = Regex("<span[^>]*bg-secondary[^>]*>([^<]+)</span>")
    private val listedSummaryRegex = Regex("(L@[0-9.,]+\\s*\\([+-]?[0-9.]+%\\))")
    private val fireEntityRegex = Regex("&#128293;|🔥")

    fun parsePage(rawJson: String): InvestorGainPage {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val totalPages = root["totalPages"]?.jsonPrimitive?.intOrNull ?: 1
        val totalRecords = root["totalRecords"]?.jsonPrimitive?.intOrNull ?: 0
        val currentPage = root["iPageNo"]?.jsonPrimitive?.intOrNull ?: 1
        val tableData = root["reportTableData"]?.jsonArray.orEmpty()

        val items = tableData.mapNotNull { element ->
            runCatching { parseRow(element.jsonObject) }.getOrNull()
        }
        return InvestorGainPage(
            items = items,
            totalPages = totalPages,
            totalRecords = totalRecords,
            currentPage = currentPage,
        )
    }

    private fun parseRow(row: JsonObject): IpoItem? {
        val id = row["~id"]?.jsonPrimitive?.intOrNull ?: return null
        val nameHtml = row.str("Name")
        val name = row.str("~ipo_name").ifBlank { stripHtml(nameHtml) }.trim()
        if (name.isBlank()) return null

        val status = when (row.str("~ipo_status1").uppercase()) {
            "O", "CT" -> IpoStatus.OPEN
            "U" -> IpoStatus.UPCOMING
            "C" -> IpoStatus.CLOSED
            "LP" -> IpoStatus.LISTED_GAIN
            "LN" -> IpoStatus.LISTED_LOSS
            else -> IpoStatus.CLOSED
        }

        val categoryStr = row.str("~ipo_category1").ifBlank { row.str("~IPO_Category") }
        val category = if (categoryStr.equals("SME", ignoreCase = true)) {
            IpoCategory.SME
        } else {
            IpoCategory.MAINBOARD
        }

        val exchangeBadge = exchangeBadgeRegex.find(nameHtml)?.groupValues?.getOrNull(1)?.trim()
            ?: if (category == IpoCategory.SME) "SME" else "IPO"

        val listingSummary = listedSummaryRegex.find(nameHtml)?.groupValues?.getOrNull(1)?.trim()

        val gmpHtml = row.str("GMP")
        val gmpAmount = gmpBoldRegex.find(gmpHtml)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val gmpPercent = row.str("~gmp_percent_calc").toDoubleOrNull()
            ?: gmpPercentRegex.find(gmpHtml)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val rangeMatch = gmpRangeRegex.find(gmpHtml)
        val gmpLow = rangeMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val gmpHigh = rangeMatch?.groupValues?.getOrNull(2)?.toDoubleOrNull()
            ?: row.str("~max_gmp1").toDoubleOrNull()

        val price = row.str("Price (₹)").replace(",", "").trim().toDoubleOrNull()
        val estListingPrice = if (price != null && gmpAmount != null) price + gmpAmount else null

        val ipoSize = decodeEntities(stripHtml(row.str("IPO Size"))).ifBlank { "--" }
        val lotSize = row.str("Lot").replace(",", "").trim().toIntOrNull()
        val subscription = stripHtml(row.str("Sub")).ifBlank { "-" }
        val peRatio = row.str("~P/E").ifBlank { "--" }

        val ratingHtml = row.str("&#128293;Rating").ifBlank { row.str("🔥Rating") }
        val fireRating = fireEntityRegex.findAll(ratingHtml).count().coerceIn(0, 5)

        val openDate = cleanDateCell(row.str("Open"))
        val closeDate = cleanDateCell(row.str("Close"))
        val boaDate = cleanDateCell(row.str("BoA Dt"))
        val listingDate = cleanDateCell(row.str("Listing"))
        val updatedOn = decodeEntities(stripHtml(row.str("Updated-On"))).trim()

        val anchorHtml = row.str("Anchor")
        val hasAnchor = anchorHtml.contains("✅") || anchorHtml.contains("green", ignoreCase = true)

        val urlSuffix = row.str("~urlrewrite_folder_name")
        val detailUrl = if (urlSuffix.startsWith("/")) {
            "https://www.investorgain.com$urlSuffix"
        } else {
            "https://www.investorgain.com/report/ipo-gmp-live/331/"
        }

        return IpoItem(
            id = id,
            name = name,
            status = status,
            category = category,
            exchangeBadge = exchangeBadge,
            gmpAmount = gmpAmount,
            gmpPercent = gmpPercent,
            gmpLow = gmpLow,
            gmpHigh = gmpHigh,
            price = price,
            estListingPrice = estListingPrice,
            ipoSize = ipoSize,
            lotSize = lotSize,
            subscription = subscription,
            peRatio = peRatio,
            fireRating = fireRating,
            openDate = openDate,
            closeDate = closeDate,
            boaDate = boaDate,
            listingDate = listingDate,
            sortOpenDate = row.str("~Srt_Open"),
            sortCloseDate = row.str("~Srt_Close"),
            sortListingDate = row.str("~Str_Listing"),
            updatedOn = updatedOn,
            listingSummary = listingSummary,
            hasAnchor = hasAnchor,
            detailUrl = detailUrl,
        )
    }

    private fun JsonObject.str(key: String): String =
        this[key]?.jsonPrimitive?.content.orEmpty()

    private fun cleanDateCell(raw: String): String {
        val beforeBreak = raw.substringBefore("<br>", missingDelimiterValue = raw)
        return decodeEntities(stripHtml(beforeBreak)).trim()
    }

    private fun stripHtml(raw: String): String =
        raw.replace(htmlTagRegex, " ").replace(Regex("\\s+"), " ").trim()

    private fun decodeEntities(raw: String): String =
        raw.replace("&#8377;", "₹")
            .replace("&amp;", "&")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")

    fun parseGmpTrend(rawJson: String): List<GmpTrendPoint> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val rows = root["ipoGmpData"]?.jsonArray.orEmpty()
        return rows.mapNotNull { element ->
            runCatching {
                val obj = element.jsonObject
                val seq = obj["Seq"]?.jsonPrimitive?.intOrNull ?: 0
                val gmp = obj.str("gmp").replace(",", "").trim().toDoubleOrNull() ?: return@runCatching null
                val pct = obj.str("gmp_percent_calc").replace(",", "").trim().toDoubleOrNull()
                val rawDate = obj.str("gmp_date").trim()
                GmpTrendPoint(
                    seq = seq,
                    dateLabel = formatShortTrendDate(rawDate),
                    gmpAmount = gmp,
                    gmpPercent = pct,
                )
            }.getOrNull()
        }.sortedBy { it.seq }
    }

    fun parseLogoUrl(rawJson: String): String? {
        val root = runCatching { json.parseToJsonElement(rawJson).jsonObject }.getOrNull() ?: return null
        val first = root["ipoData"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        val raw = first.str("logo_url").ifBlank { first.str("logo_mobile_url") }.trim()
        if (raw.isBlank()) return null
        return if (raw.startsWith("http://") || raw.startsWith("https://")) {
            raw
        } else {
            "https://www.chittorgarh.net/images/ipo/$raw"
        }
    }

    private fun formatShortTrendDate(raw: String): String {
        val parts = raw.split("-")
        if (parts.size != 3) return raw
        val day = parts[0].toIntOrNull() ?: return raw
        val monthIdx = (parts[1].toIntOrNull() ?: return raw) - 1
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val month = months.getOrNull(monthIdx) ?: return raw
        return "$day $month"
    }
}
