package com.dirzaaulia.loottrack.domain

import com.dirzaaulia.loottrack.model.CheapSharkDeal

/** Product title filtering; this does not replace a content rating review. */
class FilterCompliantContentUseCase {
    private val blockedKeywords = setOf(
        "hentai", "porn", "xxx", "eroge", "nsfw", "lewd", "ecchi", "nudity",
        "18+", "adult only", "waifu", "oppai", "boobs", "uncensored", "dildo",
        "masturbat", "stripper", "blowjob", "milf", "bitch", "weed shop",
        "drug dealer", "cannabis", "cocaine", "meth simulator", "stoner",
        "narco", "marijuana", "heroin",
    )
    private val blockedWords = Regex("""(?i)\b(sex|nude|nudes|slut|whore|anal)\b""")

    fun isBlocked(title: String): Boolean = blockedKeywords.any { title.contains(it, ignoreCase = true) } ||
        blockedWords.containsMatchIn(title)

    operator fun invoke(deals: List<CheapSharkDeal>): List<CheapSharkDeal> = deals.filterNot { isBlocked(it.title) }
}
