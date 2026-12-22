package com.afrirate.app.data.catalog

import androidx.annotation.DrawableRes

enum class CurrencyRegion(val label: String) {
    PINNED("Pinned"),
    WEST_AFRICA("West Africa"),
    AFRICA("Rest of Africa"),
    GLOBAL("Global")
}

data class CountryCurrency(
    val id: String,               // Unique entry ID, e.g., "GH", "CI", "TG", "US"
    val countryName: String,      // Display country name, e.g., "Côte d'Ivoire"
    val flagCode: String,         // Two-letter lowercase flag code matching drawable flag_<code>.png
    val currencyCode: String,     // ISO 4217 code, e.g., "GHS", "XOF"
    val currencyName: String,     // Full currency name
    val symbol: String,           // Local symbol, e.g., "GH₵", "₦"
    val region: CurrencyRegion,
    val isPrimaryForCurrency: Boolean = true, // Avoid duplicates on the Rates board
    val searchAliases: List<String> = emptyList(),
    @DrawableRes val flagResId: Int
)
