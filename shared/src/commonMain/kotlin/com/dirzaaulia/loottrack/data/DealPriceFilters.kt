package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.FilterOptions

internal fun List<CheapSharkDeal>.withinPriceRange(bounds: FilterOptions): List<CheapSharkDeal> {
    val minimum = bounds.lowerPriceStr.toDoubleOrNull()
    val maximum = bounds.upperPriceStr.toDoubleOrNull()
    return filter { deal ->
        val price = deal.salePrice.toDoubleOrNull()
        price != null && price.isFinite() && price >= 0 &&
            (minimum == null || price >= minimum) && (maximum == null || price <= maximum)
    }
}
