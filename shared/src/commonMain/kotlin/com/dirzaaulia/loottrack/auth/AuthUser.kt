package com.dirzaaulia.loottrack.auth

data class AuthUser(val uid: String = "", val steamId: String? = null, val anonymous: Boolean = false)
