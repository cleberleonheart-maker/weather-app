package com.cleberleonheart.weatherapp.update

import com.cleberleonheart.weatherapp.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latestVersion: String,
    val releaseUrl: String,
    val downloadUrl: String,
    val releaseNotes: String
)

object UpdateChecker {

    const val GITHUB_REPO = "cleberleonheart-maker/weather-app"

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/$GITHUB_REPO/releases/latest"

    suspend fun check(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(request(LATEST_RELEASE_URL))
            if (root.optBoolean("prerelease", false)) return@runCatching null
            val tag = root.optString("tag_name").trim()
            val latest = parseVersion(tag)
            val installed = parseVersion(BuildConfig.VERSION_NAME)
            if (latest.isEmpty() || compareVersions(latest, installed) <= 0) {
                return@runCatching null
            }
            val apkUrl = root.optJSONArray("assets")?.let { assets ->
                buildList {
                    for (index in 0 until assets.length()) {
                        assets.optJSONObject(index)
                            ?.optString("browser_download_url")
                            ?.takeIf { it.endsWith(".apk", ignoreCase = true) }
                            ?.let { add(it) }
                    }
                }.firstOrNull()
            }
            val releaseUrl = root.optString("html_url")
            UpdateInfo(
                latestVersion = tag.removePrefix("v").ifBlank { tag },
                releaseUrl = releaseUrl,
                downloadUrl = apkUrl ?: releaseUrl,
                releaseNotes = root.optString("body").trim()
            )
        }.getOrNull()
    }

    private fun request(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 18_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ClimaApp-UpdateChecker")
        }
        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                throw IOException("Update service responded with status $status")
            }
            body
        } catch (error: IOException) {
            throw error
        } catch (error: Exception) {
            throw IOException("Could not check for updates", error)
        } finally {
            connection.disconnect()
        }
    }
}

internal fun parseVersion(version: String): List<Int> =
    version.trim().removePrefix("v").split(".").mapNotNull { part ->
        part.trim().takeWhile { it.isDigit() }.toIntOrNull()
    }

internal fun compareVersions(a: List<Int>, b: List<Int>): Int {
    val size = maxOf(a.size, b.size)
    for (index in 0 until size) {
        val difference = (a.getOrNull(index) ?: 0).compareTo(b.getOrNull(index) ?: 0)
        if (difference != 0) return difference
    }
    return 0
}