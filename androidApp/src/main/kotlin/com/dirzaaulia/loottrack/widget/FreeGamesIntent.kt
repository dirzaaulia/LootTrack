package com.dirzaaulia.loottrack.widget

import android.content.Context
import android.content.Intent
import com.dirzaaulia.loottrack.MainActivity

internal const val OPEN_GIVEAWAYS = "com.dirzaaulia.loottrack.OPEN_GIVEAWAYS"

internal fun Context.freeGamesIntent(): Intent = Intent(this, MainActivity::class.java).apply {
    putExtra(OPEN_GIVEAWAYS, true)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
}
