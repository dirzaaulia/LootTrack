package com.dirzaaulia.loottrack.model

import io.ktor.http.Url

data class SteamProfileReference(val steamId: String = "", val vanity: String = "") {
    companion object {
        fun parse(input: String): SteamProfileReference? {
            val value = input.trim()
            if (idPattern.matches(value)) return SteamProfileReference(steamId = value)
            if (vanityPattern.matches(value)) return SteamProfileReference(vanity = value)
            val url = runCatching { Url(value) }.getOrNull() ?: return null
            if (!url.isSteamProfileHost()) return null
            val segments = url.encodedPath.trim('/').split('/').let { parts ->
                if (url.host.equals("store.steampowered.com", ignoreCase = true)) {
                    if (parts.firstOrNull() != "wishlist") return null
                    parts.drop(1)
                } else {
                    parts
                }
            }
            if (segments.size !in MIN_PATH_SEGMENTS..MAX_PATH_SEGMENTS) return null
            if (segments.size == MAX_PATH_SEGMENTS && segments.last() != "wishlist") return null
            return fromPath(segments.first(), segments[1])
        }

        private fun fromPath(kind: String, profile: String): SteamProfileReference? = when (kind) {
            "profiles" -> profile.takeIf(idPattern::matches)?.let { SteamProfileReference(steamId = it) }
            "id" -> profile.takeIf(vanityPattern::matches)?.let { SteamProfileReference(vanity = it) }
            else -> null
        }
    }
}

private fun Url.isSteamProfileHost(): Boolean = protocol.name in listOf("https", "http") &&
    user == null &&
    password == null &&
    host.lowercase() in listOf("steamcommunity.com", "www.steamcommunity.com", "store.steampowered.com")

private const val MIN_PATH_SEGMENTS = 2
private const val MAX_PATH_SEGMENTS = 3
private val idPattern = Regex("[0-9]{17}")
private val vanityPattern = Regex("[A-Za-z0-9_-]{1,64}")
