package com.dirzaaulia.loottrack.domain

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.InvalidPriceAlert
import com.dirzaaulia.loottrack.model.PriceAlertIssue
import com.dirzaaulia.loottrack.model.PriceAlertMode
import com.dirzaaulia.loottrack.model.PriceAlertRequest
import com.dirzaaulia.loottrack.model.SavedAlert
import kotlin.math.ceil
import kotlin.math.floor

private const val MAX_TARGET_USD = 1_000_000.0
private const val CENTS_PER_DOLLAR = 100
private const val CENT_EPSILON = 0.0000001

class CreatePriceAlertUseCase(private val convert: ConvertCurrencyUseCase) {
    operator fun invoke(request: PriceAlertRequest): Result<SavedAlert> = runCatching {
        val deal = request.deal ?: reject(PriceAlertIssue.GAME)
        val gameId = deal.gameId?.takeIf { it.isNotBlank() } ?: reject(PriceAlertIssue.GAME)
        val email = request.email.trim()
        val usd = targetUsd(request, deal)
        if (!usd.isFinite() || usd !in 0.0..MAX_TARGET_USD) reject(PriceAlertIssue.TARGET)
        SavedAlert(
            gameId = gameId,
            dealId = deal.dealId,
            gameTitle = deal.title,
            thumb = deal.thumb,
            targetPriceUsd = (floor(usd * CENTS_PER_DOLLAR + CENT_EPSILON) / CENTS_PER_DOLLAR).toString(),
            initialSalePriceUsd = deal.salePrice,
            userEmail = email,
        )
    }

    private fun targetUsd(request: PriceAlertRequest, deal: CheapSharkDeal): Double {
        if (request.mode == PriceAlertMode.ANY_DISCOUNT) {
            val regular = deal.normalPrice.toDoubleOrNull()
                ?.takeIf { it.isFinite() && it > 0 } ?: reject(PriceAlertIssue.REGULAR_PRICE)
            return (ceil(regular * CENTS_PER_DOLLAR - CENT_EPSILON) - 1).coerceAtLeast(0.0) / CENTS_PER_DOLLAR
        }
        val amount = request.target.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0 } ?: reject(PriceAlertIssue.TARGET)
        if (amount == 0.0) return 0.0
        return convert(amount, request.currency, request.rates, toUsd = true)
            ?: reject(PriceAlertIssue.EXCHANGE_RATE)
    }

    private fun reject(issue: PriceAlertIssue): Nothing = throw InvalidPriceAlert(issue)
}
