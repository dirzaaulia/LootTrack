package com.dirzaaulia.loottrack.ui.alerts

import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.PriceAlertIssue
import com.dirzaaulia.loottrack.model.PriceAlertMode
import com.dirzaaulia.loottrack.model.PriceAlertRequest
import com.dirzaaulia.loottrack.model.SavedAlert

data class PriceAlertUiState(
    val request: PriceAlertRequest = PriceAlertRequest(),
    val isEditing: Boolean = false,
    val isSubmitting: Boolean = false,
    val canSubmit: Boolean = false,
    val issue: PriceAlertIssue? = null,
    val registrationFailed: Boolean = false,
)

sealed interface PriceAlertAction {
    data class Initialize(
        val deal: CheapSharkDeal,
        val email: String,
        val currency: AppCurrency,
        val rates: Map<String, Double>,
        val existing: SavedAlert?,
    ) : PriceAlertAction
    data class Email(val value: String) : PriceAlertAction
    data class Target(val value: String) : PriceAlertAction
    data class Mode(val value: PriceAlertMode) : PriceAlertAction
    data object Submit : PriceAlertAction
    data object Dismiss : PriceAlertAction
    data object Clear : PriceAlertAction
}

sealed interface PriceAlertEffect {
    data object Saved : PriceAlertEffect
    data object Dismiss : PriceAlertEffect
}
