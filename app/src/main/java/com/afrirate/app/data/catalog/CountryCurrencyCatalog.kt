package com.afrirate.app.data.catalog

import com.afrirate.app.R

object CountryCurrencyCatalog {

    val all: List<CountryCurrency> = listOf(
        // === PINNED ===
        CountryCurrency(
            id = "GH",
            countryName = "Ghana",
            flagCode = "gh",
            currencyCode = "GHS",
            currencyName = "Ghanaian Cedi",
            symbol = "GH₵",
            region = CurrencyRegion.PINNED,
            searchAliases = listOf("cedi", "cedis", "ghc", "accra", "kumasi", "momo"),
            flagResId = R.drawable.flag_gh
        ),
        CountryCurrency(
            id = "NG",
            countryName = "Nigeria",
            flagCode = "ng",
            currencyCode = "NGN",
            currencyName = "Nigerian Naira",
            symbol = "₦",
            region = CurrencyRegion.PINNED,
            searchAliases = listOf("naira", "lagos", "abuja", "kobo"),
            flagResId = R.drawable.flag_ng
        ),

        // === GHANA'S DIRECT NEIGHBORS & WEST AFRICA ===
        CountryCurrency(
            id = "CI",
            countryName = "Côte d'Ivoire",
            flagCode = "ci",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = true,
            searchAliases = listOf("ivory coast", "cote divoire", "abidjan", "cfa", "bceao"),
            flagResId = R.drawable.flag_ci
        ),
        CountryCurrency(
            id = "TG",
            countryName = "Togo",
            flagCode = "tg",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("lome", "cfa"),
            flagResId = R.drawable.flag_tg
        ),
        CountryCurrency(
            id = "BF",
            countryName = "Burkina Faso",
            flagCode = "bf",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("ouagadougou", "cfa"),
            flagResId = R.drawable.flag_bf
        ),
        CountryCurrency(
            id = "BJ",
            countryName = "Benin",
            flagCode = "bj",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("cotonou", "porto novo", "cfa"),
            flagResId = R.drawable.flag_bj
        ),
        CountryCurrency(
            id = "NE",
            countryName = "Niger",
            flagCode = "ne",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("niamey", "cfa"),
            flagResId = R.drawable.flag_ne
        ),
        CountryCurrency(
            id = "SN",
            countryName = "Senegal",
            flagCode = "sn",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("dakar", "cfa"),
            flagResId = R.drawable.flag_sn
        ),
        CountryCurrency(
            id = "ML",
            countryName = "Mali",
            flagCode = "ml",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("bamako", "cfa"),
            flagResId = R.drawable.flag_ml
        ),
        CountryCurrency(
            id = "GW",
            countryName = "Guinea-Bissau",
            flagCode = "gw",
            currencyCode = "XOF",
            currencyName = "West African CFA Franc",
            symbol = "CFA",
            region = CurrencyRegion.WEST_AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("bissau", "cfa"),
            flagResId = R.drawable.flag_gw
        ),
        CountryCurrency(
            id = "LR",
            countryName = "Liberia",
            flagCode = "lr",
            currencyCode = "LRD",
            currencyName = "Liberian Dollar",
            symbol = "L$",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("monrovia", "liberian"),
            flagResId = R.drawable.flag_lr
        ),
        CountryCurrency(
            id = "SL",
            countryName = "Sierra Leone",
            flagCode = "sl",
            currencyCode = "SLE",
            currencyName = "Sierra Leonean Leone",
            symbol = "Le",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("freetown", "leone"),
            flagResId = R.drawable.flag_sl
        ),
        CountryCurrency(
            id = "GN",
            countryName = "Guinea",
            flagCode = "gn",
            currencyCode = "GNF",
            currencyName = "Guinean Franc",
            symbol = "FG",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("conakry", "guinean"),
            flagResId = R.drawable.flag_gn
        ),
        CountryCurrency(
            id = "GM",
            countryName = "The Gambia",
            flagCode = "gm",
            currencyCode = "GMD",
            currencyName = "Gambian Dalasi",
            symbol = "D",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("gambia", "banjul", "dalasi"),
            flagResId = R.drawable.flag_gm
        ),
        CountryCurrency(
            id = "CV",
            countryName = "Cabo Verde",
            flagCode = "cv",
            currencyCode = "CVE",
            currencyName = "Cape Verdean Escudo",
            symbol = "Esc",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("cape verde", "praia", "escudo"),
            flagResId = R.drawable.flag_cv
        ),
        CountryCurrency(
            id = "MR",
            countryName = "Mauritania",
            flagCode = "mr",
            currencyCode = "MRU",
            currencyName = "Mauritanian Ouguiya",
            symbol = "UM",
            region = CurrencyRegion.WEST_AFRICA,
            searchAliases = listOf("nouakchott", "ouguiya"),
            flagResId = R.drawable.flag_mr
        ),

        // === NIGERIA'S OTHER NEIGHBORS & REST OF AFRICA ===
        CountryCurrency(
            id = "CM",
            countryName = "Cameroon",
            flagCode = "cm",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = true,
            searchAliases = listOf("yaounde", "douala", "fcfa", "beac", "cfa"),
            flagResId = R.drawable.flag_cm
        ),
        CountryCurrency(
            id = "TD",
            countryName = "Chad",
            flagCode = "td",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("ndjamena", "fcfa", "cfa"),
            flagResId = R.drawable.flag_td
        ),
        CountryCurrency(
            id = "GA",
            countryName = "Gabon",
            flagCode = "ga",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("libreville", "fcfa", "cfa"),
            flagResId = R.drawable.flag_ga
        ),
        CountryCurrency(
            id = "CG",
            countryName = "Republic of the Congo",
            flagCode = "cg",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("brazzaville", "congo", "fcfa", "cfa"),
            flagResId = R.drawable.flag_cg
        ),
        CountryCurrency(
            id = "GQ",
            countryName = "Equatorial Guinea",
            flagCode = "gq",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("malabo", "fcfa", "cfa"),
            flagResId = R.drawable.flag_gq
        ),
        CountryCurrency(
            id = "CF",
            countryName = "Central African Republic",
            flagCode = "cf",
            currencyCode = "XAF",
            currencyName = "Central African CFA Franc",
            symbol = "FCFA",
            region = CurrencyRegion.AFRICA,
            isPrimaryForCurrency = false,
            searchAliases = listOf("car", "bangui", "fcfa", "cfa"),
            flagResId = R.drawable.flag_cf
        ),
        CountryCurrency(
            id = "ZA",
            countryName = "South Africa",
            flagCode = "za",
            currencyCode = "ZAR",
            currencyName = "South African Rand",
            symbol = "R",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("rand", "johannesburg", "cape town", "pretoria"),
            flagResId = R.drawable.flag_za
        ),
        CountryCurrency(
            id = "KE",
            countryName = "Kenya",
            flagCode = "ke",
            currencyCode = "KES",
            currencyName = "Kenyan Shilling",
            symbol = "KSh",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("nairobi", "shilling", "mpesa"),
            flagResId = R.drawable.flag_ke
        ),
        CountryCurrency(
            id = "EG",
            countryName = "Egypt",
            flagCode = "eg",
            currencyCode = "EGP",
            currencyName = "Egyptian Pound",
            symbol = "E£",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("cairo", "pound"),
            flagResId = R.drawable.flag_eg
        ),
        CountryCurrency(
            id = "MA",
            countryName = "Morocco",
            flagCode = "ma",
            currencyCode = "MAD",
            currencyName = "Moroccan Dirham",
            symbol = "DH",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("rabat", "casablanca", "dirham"),
            flagResId = R.drawable.flag_ma
        ),
        CountryCurrency(
            id = "ET",
            countryName = "Ethiopia",
            flagCode = "et",
            currencyCode = "ETB",
            currencyName = "Ethiopian Birr",
            symbol = "Br",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("addis ababa", "birr"),
            flagResId = R.drawable.flag_et
        ),
        CountryCurrency(
            id = "TZ",
            countryName = "Tanzania",
            flagCode = "tz",
            currencyCode = "TZS",
            currencyName = "Tanzanian Shilling",
            symbol = "TSh",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("dar es salaam", "dodoma", "shilling"),
            flagResId = R.drawable.flag_tz
        ),
        CountryCurrency(
            id = "UG",
            countryName = "Uganda",
            flagCode = "ug",
            currencyCode = "UGX",
            currencyName = "Ugandan Shilling",
            symbol = "USh",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("kampala", "shilling"),
            flagResId = R.drawable.flag_ug
        ),
        CountryCurrency(
            id = "RW",
            countryName = "Rwanda",
            flagCode = "rw",
            currencyCode = "RWF",
            currencyName = "Rwandan Franc",
            symbol = "RF",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("kigali", "franc"),
            flagResId = R.drawable.flag_rw
        ),
        CountryCurrency(
            id = "DZ",
            countryName = "Algeria",
            flagCode = "dz",
            currencyCode = "DZD",
            currencyName = "Algerian Dinar",
            symbol = "DA",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("algiers", "dinar"),
            flagResId = R.drawable.flag_dz
        ),
        CountryCurrency(
            id = "TN",
            countryName = "Tunisia",
            flagCode = "tn",
            currencyCode = "TND",
            currencyName = "Tunisian Dinar",
            symbol = "DT",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("tunis", "dinar"),
            flagResId = R.drawable.flag_tn
        ),
        CountryCurrency(
            id = "AO",
            countryName = "Angola",
            flagCode = "ao",
            currencyCode = "AOA",
            currencyName = "Angolan Kwanza",
            symbol = "Kz",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("luanda", "kwanza"),
            flagResId = R.drawable.flag_ao
        ),
        CountryCurrency(
            id = "CD",
            countryName = "DR Congo",
            flagCode = "cd",
            currencyCode = "CDF",
            currencyName = "Congolese Franc",
            symbol = "FC",
            region = CurrencyRegion.AFRICA,
            searchAliases = listOf("kinshasa", "democratic republic congo", "drc"),
            flagResId = R.drawable.flag_cd
        ),

        // === MAJOR GLOBAL CURRENCIES ===
        CountryCurrency(
            id = "US",
            countryName = "United States",
            flagCode = "us",
            currencyCode = "USD",
            currencyName = "US Dollar",
            symbol = "$",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("america", "usa", "dollar", "dollars", "greenback"),
            flagResId = R.drawable.flag_us
        ),
        CountryCurrency(
            id = "EU",
            countryName = "Eurozone (Europe)",
            flagCode = "eu",
            currencyCode = "EUR",
            currencyName = "Euro",
            symbol = "€",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("europe", "euro", "euros", "france", "germany", "spain", "italy", "netherlands"),
            flagResId = R.drawable.flag_eu
        ),
        CountryCurrency(
            id = "CN",
            countryName = "China",
            flagCode = "cn",
            currencyCode = "CNY",
            currencyName = "Chinese Yuan (RMB)",
            symbol = "¥",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("yuan", "renminbi", "rmb", "beijing", "guangzhou"),
            flagResId = R.drawable.flag_cn
        ),
        CountryCurrency(
            id = "GB",
            countryName = "United Kingdom",
            flagCode = "gb",
            currencyCode = "GBP",
            currencyName = "British Pound Sterling",
            symbol = "£",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("uk", "britain", "england", "london", "pound", "pounds", "sterling"),
            flagResId = R.drawable.flag_gb
        ),
        CountryCurrency(
            id = "CA",
            countryName = "Canada",
            flagCode = "ca",
            currencyCode = "CAD",
            currencyName = "Canadian Dollar",
            symbol = "C$",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("loonie", "toronto", "dollar"),
            flagResId = R.drawable.flag_ca
        ),
        CountryCurrency(
            id = "JP",
            countryName = "Japan",
            flagCode = "jp",
            currencyCode = "JPY",
            currencyName = "Japanese Yen",
            symbol = "¥",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("yen", "tokyo"),
            flagResId = R.drawable.flag_jp
        ),
        CountryCurrency(
            id = "CH",
            countryName = "Switzerland",
            flagCode = "ch",
            currencyCode = "CHF",
            currencyName = "Swiss Franc",
            symbol = "CHF",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("swiss", "zurich", "franc"),
            flagResId = R.drawable.flag_ch
        ),
        CountryCurrency(
            id = "AE",
            countryName = "UAE",
            flagCode = "ae",
            currencyCode = "AED",
            currencyName = "UAE Dirham",
            symbol = "AED",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("dubai", "emirates", "abu dhabi", "dirham"),
            flagResId = R.drawable.flag_ae
        ),
        CountryCurrency(
            id = "SA",
            countryName = "Saudi Arabia",
            flagCode = "sa",
            currencyCode = "SAR",
            currencyName = "Saudi Riyal",
            symbol = "SAR",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("riyadh", "jeddah", "riyal"),
            flagResId = R.drawable.flag_sa
        ),
        CountryCurrency(
            id = "IN",
            countryName = "India",
            flagCode = "in",
            currencyCode = "INR",
            currencyName = "Indian Rupee",
            symbol = "₹",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("rupee", "mumbai", "delhi"),
            flagResId = R.drawable.flag_in
        ),
        CountryCurrency(
            id = "AU",
            countryName = "Australia",
            flagCode = "au",
            currencyCode = "AUD",
            currencyName = "Australian Dollar",
            symbol = "A$",
            region = CurrencyRegion.GLOBAL,
            searchAliases = listOf("aussie", "sydney", "dollar"),
            flagResId = R.drawable.flag_au
        )
    )

    private val byId = all.associateBy { it.id }

    fun findById(id: String): CountryCurrency? = byId[id]

    fun defaultFrom(): CountryCurrency = byId.getValue("GH")
    fun defaultTo(): CountryCurrency = byId.getValue("NG")

    fun primaryEntries(): List<CountryCurrency> = all.filter { it.isPrimaryForCurrency }

    fun search(query: String, region: CurrencyRegion? = null): List<CountryCurrency> {
        val scoped = if (region == null) all else all.filter { it.region == region }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return scoped
        return scoped.filter { item ->
            item.countryName.lowercase().contains(q) ||
                item.currencyCode.lowercase().contains(q) ||
                item.currencyName.lowercase().contains(q) ||
                item.symbol.lowercase().contains(q) ||
                item.searchAliases.any { it.contains(q) }
        }
    }
}
