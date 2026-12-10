package com.cynide.ipogmp.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class AppUpdateInfo(
    val latestVersion: String,
    val currentVersion: String,
    val releaseNotes: String?,
    val downloadUrl: String,
)

@Serializable
private data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("body") val body: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("draft") val draft: Boolean = false,
    @SerialName("prerelease") val prerelease: Boolean = false,
    @SerialName("assets") val assets: List<GitHubAssetDto> = emptyList(),
)

@Serializable
private data class GitHubAssetDto(
    @SerialName("name") val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
)

class AppUpdateChecker(
    private val client: HttpClient = HttpClient(),
    private val repoOwner: String = "rahulpandey1501",
    private val repoName: String = "IPO-GMP-Live",
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdate(currentVersion: String): AppUpdateInfo? {
        val url = "https://api.github.com/repos/$repoOwner/$repoName/releases/latest"
        val response = client.get(url) {
            header(HttpHeaders.Accept, "application/vnd.github+json")
            header(HttpHeaders.UserAgent, "IPO-GMP-Live/$currentVersion")
        }
        if (!response.status.isSuccess()) return null

        val release = json.decodeFromString<GitHubReleaseDto>(response.bodyAsText())
        if (release.draft || release.prerelease) return null

        val latestVersion = normalizeVersion(release.tagName)
        val normalizedCurrent = normalizeVersion(currentVersion)
        if (latestVersion.isEmpty() || !isNewerVersion(latestVersion, normalizedCurrent)) return null

        val apkUrl = release.assets
            .firstOrNull { it.name.endsWith(".apk", ignoreCase = true) && it.browserDownloadUrl.isNotBlank() }
            ?.browserDownloadUrl
        val downloadUrl = apkUrl ?: release.htmlUrl.takeIf { it.isNotBlank() } ?: return null

        return AppUpdateInfo(
            latestVersion = latestVersion,
            currentVersion = normalizedCurrent,
            releaseNotes = release.body?.trim()?.takeIf { it.isNotEmpty() },
            downloadUrl = downloadUrl,
        )
    }

    companion object {
        fun normalizeVersion(raw: String): String =
            raw.trim().removePrefix("v").removePrefix("V")

        fun isNewerVersion(remote: String, current: String): Boolean {
            val remoteParts = parseNumericParts(remote)
            val currentParts = parseNumericParts(current)
            if (remoteParts.isEmpty() || currentParts.isEmpty()) return false
            val maxLen = maxOf(remoteParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (r != c) return r > c
            }
            return false
        }

        private fun parseNumericParts(version: String): List<Int> =
            normalizeVersion(version)
                .substringBefore('-')
                .substringBefore('+')
                .split('.')
                .mapNotNull { it.toIntOrNull() }
    }
}
