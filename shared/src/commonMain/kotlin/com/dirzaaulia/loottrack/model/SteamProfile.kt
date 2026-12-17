package com.dirzaaulia.loottrack.model

data class SteamProfile(val steamId: String = "", val name: String = "", val avatarUrl: String = "")

data class SteamOwnedGame(val appId: Int, val name: String = "", val playtimeMinutes: Int = 0)
