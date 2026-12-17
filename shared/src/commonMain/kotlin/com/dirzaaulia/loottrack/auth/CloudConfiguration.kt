package com.dirzaaulia.loottrack.auth

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import loottrack.shared.generated.resources.Res

data class CloudConfiguration(val apiKey: String = "", val backendUrl: String = "") {
    val available: Boolean get() = backendUrl.startsWith("https://")
}

@Serializable
private data class CloudConfigurationDto(val apiKey: String = "", val backendUrl: String = "")

suspend fun loadCloudConfiguration(): CloudConfiguration {
    val value = Json.decodeFromString<CloudConfigurationDto>(
        Res.readBytes("files/cloud-config.json").decodeToString(),
    )
    return CloudConfiguration(value.apiKey, value.backendUrl.trimEnd('/'))
}
