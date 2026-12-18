package com.dirzaaulia.loottrack.network

import io.ktor.http.encodeURLParameter

private const val IMAGE_PROXY_ORIGIN = "https://lt.dirzaaulia.com"
private const val IMAGE_PROXY_PREFIX = "$IMAGE_PROXY_ORIGIN/api/v1/image?url="

actual fun resolvePlatformImageUrl(url: String): String {
    val trimmed = url.trim()
    if (!trimmed.startsWith("https://")) return url
    if (trimmed.startsWith("$IMAGE_PROXY_ORIGIN/")) return url
    return "$IMAGE_PROXY_PREFIX${trimmed.encodeURLParameter()}"
}
