package com.cynide.ipogmp.data

import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoItem
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class InvestorGainApi(
    private val client: HttpClient = HttpClient(),
) {
    @OptIn(ExperimentalTime::class)
    suspend fun fetchAllIpos(): List<IpoItem> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val month = now.month.number
        val year = now.year
        val fy = indianFinancialYear(year, month)
        val cacheBuster = "${now.hour}-${now.minute}"

        val firstPage = fetchPage(page = 1, month = month, year = year, fy = fy, cacheBuster = cacheBuster)
        if (firstPage.totalPages <= 1) return firstPage.items

        val allItems = firstPage.items.toMutableList()
        val maxPages = firstPage.totalPages.coerceAtMost(5)
        for (page in 2..maxPages) {
            val nextPage = fetchPage(page = page, month = month, year = year, fy = fy, cacheBuster = cacheBuster)
            allItems.addAll(nextPage.items)
        }
        return allItems.distinctBy { it.id }
    }

    private suspend fun fetchPage(
        page: Int,
        month: Int,
        year: Int,
        fy: String,
        cacheBuster: String,
    ): InvestorGainPage {
        val url = "https://webnodejs.investorgain.com/cloud/v2/report/data-read/331/$page/$month/$year/$fy/0/all?search=&v=$cacheBuster"
        val body = client.get(url) {
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36")
            header(HttpHeaders.Origin, "https://www.investorgain.com")
            header(HttpHeaders.Referrer, "https://www.investorgain.com/")
            header(HttpHeaders.Accept, "application/json")
        }.bodyAsText()
        return InvestorGainParser.parsePage(body)
    }

    suspend fun fetchGmpTrend(ipoId: Int): List<GmpTrendPoint> {
        val url = "https://webnodejs.investorgain.com/cloud/v2/ipo/ipo-gmp-read/$ipoId/true"
        val body = client.get(url) {
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36")
            header(HttpHeaders.Origin, "https://www.investorgain.com")
            header(HttpHeaders.Referrer, "https://www.investorgain.com/")
            header(HttpHeaders.Accept, "application/json")
        }.bodyAsText()
        return InvestorGainParser.parseGmpTrend(body)
    }

    suspend fun fetchLogoBytes(ipoId: Int): ByteArray? {
        val detailUrl = "https://webnodejs.investorgain.com/cloud/v2/ipo/ipo-detail-read/$ipoId"
        val detailBody = client.get(detailUrl) {
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36")
            header(HttpHeaders.Origin, "https://www.investorgain.com")
            header(HttpHeaders.Referrer, "https://www.investorgain.com/")
            header(HttpHeaders.Accept, "application/json")
        }.bodyAsText()
        val logoUrl = InvestorGainParser.parseLogoUrl(detailBody) ?: return null
        val response = client.get(logoUrl) {
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36")
            header(HttpHeaders.Referrer, "https://www.investorgain.com/")
        }
        if (!response.status.isSuccess()) return null
        return response.readRawBytes().takeIf { it.isNotEmpty() }
    }

    companion object {
        fun indianFinancialYear(year: Int, month: Int): String {
            val startYear = if (month >= 4) year else year - 1
            val endShort = (startYear + 1) % 100
            val endPadded = endShort.toString().padStart(2, '0')
            return "$startYear-$endPadded"
        }
    }
}
