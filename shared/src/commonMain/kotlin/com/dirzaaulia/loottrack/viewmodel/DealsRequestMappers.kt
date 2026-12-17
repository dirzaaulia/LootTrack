package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import com.dirzaaulia.loottrack.model.FilterOptions
import kotlinx.coroutines.withTimeout

internal fun DealsUiState.usdFilters(convert: ConvertCurrencyUseCase): FilterOptions {
    fun usd(input: String): Double? {
        if (input.isBlank()) return null
        return requireNotNull(input.toDoubleOrNull()?.let { convert(it, currency, rates, toUsd = true) })
    }
    val upper = usd(filters.upperPriceStr) ?: category.maxPriceUsd?.toDouble()
    return filters.copy(
        lowerPriceStr = usd(filters.lowerPriceStr)?.toString().orEmpty(),
        upperPriceStr = upper?.toString().orEmpty(),
    )
}

internal suspend fun DealsUiState.fetchPage(
    repository: DealsRepository,
    compliant: FilterCompliantContentUseCase,
    filters: FilterOptions,
    page: Int,
) = withTimeout(INITIAL_LOAD_TIMEOUT_MILLIS) {
    if (compliant.isBlocked(query.ifBlank { filters.queryTitle })) {
        emptyList()
    } else {
        repository.getDeals(query, filters, page)
    }
}
