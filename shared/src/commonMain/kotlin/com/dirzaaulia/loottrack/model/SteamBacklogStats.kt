package com.dirzaaulia.loottrack.model

data class SteamBacklogStats(
    val totalOwned: Int = 0,
    val unplayedCount: Int = 0,
    val playedCount: Int = 0,
    val totalHoursPlayed: Int = 0,
    val backlogPercentage: Int = 0,
    val randomUnplayedTitle: String? = null,
)
