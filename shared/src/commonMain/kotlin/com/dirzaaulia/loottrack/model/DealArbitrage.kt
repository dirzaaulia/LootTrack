package com.dirzaaulia.loottrack.model

data class DealArbitrage(
    val isAllTimeLow: Boolean = false,
    val bestStoreId: String? = null,
    val bestStoreName: String? = null,
    val bestPrice: String? = null,
    val isCheaperThanSteam: Boolean = false,
    val savingsVsSteam: String? = null,
    val totalOffersCount: Int = 0,
)
