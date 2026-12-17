package com.dirzaaulia.loottrack.model

data class FilterOptions(
    val sortBy: String = "Deal Rating",
    val lowerPriceStr: String = "",
    val upperPriceStr: String = "",
    val minSteamRating: Int? = null,
    val minMetacritic: Int? = null,
    val selectedStoreId: String? = null,
    val onSaleOnly: Boolean = false,
    val deckCompatibleOnly: Boolean = false,
    val queryTitle: String = "",
) {
    fun isFiltered(): Boolean = sortBy != "Deal Rating" ||
        lowerPriceStr.isNotBlank() ||
        upperPriceStr.isNotBlank() ||
        minSteamRating != null ||
        minMetacritic != null ||
        selectedStoreId != null ||
        onSaleOnly ||
        deckCompatibleOnly ||
        queryTitle.isNotBlank()
}
