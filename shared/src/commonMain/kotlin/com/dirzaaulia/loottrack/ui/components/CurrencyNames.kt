package com.dirzaaulia.loottrack.ui.components

import com.dirzaaulia.loottrack.model.AppCurrency
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.currency_aud
import loottrack.shared.generated.resources.currency_cad
import loottrack.shared.generated.resources.currency_eur
import loottrack.shared.generated.resources.currency_gbp
import loottrack.shared.generated.resources.currency_idr
import loottrack.shared.generated.resources.currency_jpy
import loottrack.shared.generated.resources.currency_myr
import loottrack.shared.generated.resources.currency_sgd
import loottrack.shared.generated.resources.currency_usd
import org.jetbrains.compose.resources.StringResource

internal val AppCurrency.nameResource: StringResource
    get() = when (this) {
        AppCurrency.USD -> Res.string.currency_usd
        AppCurrency.IDR -> Res.string.currency_idr
        AppCurrency.EUR -> Res.string.currency_eur
        AppCurrency.GBP -> Res.string.currency_gbp
        AppCurrency.JPY -> Res.string.currency_jpy
        AppCurrency.SGD -> Res.string.currency_sgd
        AppCurrency.MYR -> Res.string.currency_myr
        AppCurrency.AUD -> Res.string.currency_aud
        AppCurrency.CAD -> Res.string.currency_cad
    }
