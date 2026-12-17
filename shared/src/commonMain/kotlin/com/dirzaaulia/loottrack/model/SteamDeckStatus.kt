package com.dirzaaulia.loottrack.model

enum class SteamDeckStatus(val category: Int) {
    Unknown(0),
    Unsupported(1),
    Playable(2),
    Verified(3),
}
