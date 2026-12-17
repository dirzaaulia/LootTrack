package com.dirzaaulia.loottrack.model

data class Giveaway(
    val id: Int,
    val title: String,
    val imageUrl: String,
    val description: String,
    val platforms: String,
    val endsAt: String?,
    val worthUsd: Double?,
    val claimUrl: String,
)
