package com.example.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestTag: String,
    val releaseName: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val isUpdateAvailable: Boolean
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(val currentVersion: String, val checkedTag: String) : AppUpdateUiState
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateUiState
    data class Error(val message: String) : AppUpdateUiState
}

object GitHubUpdateChecker {

    fun normalizeRepoSlug(rawInput: String): String? {
        val trimmed = rawInput.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')

        val parts = trimmed.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val owner = parts[0]
        val repo = parts[1]
        val validSegment = Regex("^[A-Za-z0-9._-]+$")
        if (!validSegment.matches(owner) || !validSegment.matches(repo)) return null
        return "$owner/$repo"
    }

    fun isRemoteVersionNewer(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val localParts = parseVersionParts(currentVersion)
        if (remoteParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val core = cleaned.substringBefore('-').substringBefore('+')
        return core.split('.').mapNotNull { it.toIntOrNull() }
    }

    fun parseReleaseJson(jsonText: String, currentVersion: String): AppUpdateInfo {
        val root = JSONObject(jsonText)
        val tag = root.optString("tag_name", "").ifBlank { "v$currentVersion" }
        val name = root.optString("name", tag).ifBlank { tag }
        val body = root.optString("body", "").trim()
        val htmlUrl = root.optString("html_url", "")

        var apkUrl: String? = null
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "")
                val downloadUrl = asset.optString("browser_download_url", "")
                if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    apkUrl = downloadUrl
                    break
                }
            }
        }

        return AppUpdateInfo(
            latestTag = tag,
            releaseName = name,
            releaseNotes = body,
            releasePageUrl = htmlUrl,
            apkDownloadUrl = apkUrl,
            isUpdateAvailable = isRemoteVersionNewer(tag, currentVersion)
        )
    }

    suspend fun checkLatestRelease(
        rawRepoInput: String,
        currentVersion: String
    ): AppUpdateUiState = withContext(Dispatchers.IO) {
        val slug = normalizeRepoSlug(rawRepoInput)
            ?: return@withContext AppUpdateUiState.Error(
                "Ingresa un repositorio válido con formato usuario/repositorio."
            )

        val endpoint = "https://api.github.com/repos/$slug/releases/latest"
        var connection: HttpURLConnection? = null
        try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "HiperGym-Android")
            }

            val code = connection.responseCode
            when {
                code == 200 -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val info = parseReleaseJson(body, currentVersion)
                    if (info.isUpdateAvailable) {
                        AppUpdateUiState.UpdateAvailable(info)
                    } else {
                        AppUpdateUiState.UpToDate(
                            currentVersion = currentVersion,
                            checkedTag = info.latestTag
                        )
                    }
                }
                code == 404 -> AppUpdateUiState.Error(
                    "No se encontró ninguna release publicada en $slug. Sube código o crea un tag v1.0.1 en GitHub."
                )
                code == 403 -> AppUpdateUiState.Error(
                    "Límite temporal de GitHub API alcanzado. Inténtalo en unos minutos."
                )
                else -> AppUpdateUiState.Error(
                    "No se pudo consultar GitHub (código HTTP $code)."
                )
            }
        } catch (_: Exception) {
            AppUpdateUiState.Error(
                "Sin conexión o error al contactar con GitHub Releases."
            )
        } finally {
            connection?.disconnect()
        }
    }
}
