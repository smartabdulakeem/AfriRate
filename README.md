# AfriRate — Dual-Rate Android Currency Converter

**AfriRate** is a fast, offline-first Android currency converter built for everyday money exchange in Ghana, Nigeria, across Africa, and globally — comparing **official live bank rates** side-by-side with **manual agent / bureau / street rates**.

## Key Features

- **Dual Calculators (One Tap, Amount Preserved)**
  - **Bank Rate:** Live daily mid-market exchange rates via `open.er-api.com` (with jsDelivr CDN backup, offline caching, and a bundled baseline snapshot). Bi-directional editing, quick amount chips, and a quick reference table.
  - **Agent / Street Rate:** Enter the exact quote an agent gives you (either **Unit Rate** `1 GHS = X NGN` / flipped, or **Quote Check** *"I pay X, they give Y"*), plus an optional collapsible **Fee / MoMo Charge** deduction (`Flat` or `%`).
- **Bank vs. Agent Spread Checker:** Immediately shows the exact money difference and percentage markup compared to the official bank rate, color-coded for quick clarity.
- **45 Country Entries / 33 Unique Currencies with Bundled Official Flags**
  - Pinned: Ghana (`GHS`), Nigeria (`NGN`)
  - West Africa & Neighbors: Côte d'Ivoire, Togo, Burkina Faso, Benin, Niger, Senegal, Mali, Guinea-Bissau (`XOF`), Liberia (`LRD`), Sierra Leone (`SLE`), Guinea (`GNF`), The Gambia (`GMD`), Cabo Verde (`CVE`), Mauritania (`MRU`)
  - Central & Rest of Africa: Cameroon, Chad, Gabon, Congo, Equatorial Guinea, CAR (`XAF`), South Africa (`ZAR`), Kenya (`KES`), Egypt (`EGP`), Morocco (`MAD`), Ethiopia (`ETB`), Tanzania (`TZS`), Uganda (`UGX`), Rwanda (`RWF`), Algeria (`DZD`), Tunisia (`TND`), Angola (`AOA`), DR Congo (`CDF`)
  - Global Majors: United States (`USD`), Eurozone (`EUR`), China (`CNY`), United Kingdom (`GBP`), Canada (`CAD`), Japan (`JPY`), Switzerland (`CHF`), UAE (`AED`), Saudi Arabia (`SAR`), India (`INR`), Australia (`AUD`)
- **Live Rates Board:** Filter by region or search by country/currency name, pick any base currency, and tap any row to convert instantly.
- **Saved Agent Presets & History:** Save named rates (e.g., *Osu Forex*, *MoMo Agent*) and reload recent conversions offline.
- **Light & Dark Material 3 Theme:** Deep Emerald & Ghana Gold palette with `tabular-nums` alignment for effortless readability.

## Security & Privacy

- **HTTPS-only** (`usesCleartextTraffic="false"` + strict `network_security_config.xml` trusting system CAs only)
- **Zero cloud backups** (`allowBackup="false"` + `data_extraction_rules.xml`)
- **Zero tracking, ads, analytics, or user accounts**
- **R8 / ProGuard minification & resource shrinking** enabled on release builds
- **Strict input validation & 512 KB HTTP response cap** in `ExchangeRateApi`
- **APK Signature Schemes v2 & v3** signed with a dedicated production RSA-2048 keystore

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- `minSdk 26` (Android 8.0+) / `targetSdk 35` / `compileSdk 36`
- `BigDecimal` high-precision math engine
- `DataStore Preferences` + `kotlinx.serialization`
- JUnit 4 unit test suite (`ConversionEngineTest`, `ExchangeRateParserTest`)

## Build & Test

```bash
./gradlew testDebugUnitTest lintDebug assembleRelease
```

*(Release signing requires an untracked `keystore.properties` file pointing to your private `.jks` keystore.)*

## Attribution

- Exchange rates powered by [ExchangeRate-API](https://www.exchangerate-api.com) (`open.er-api.com`) with backup CDN mirror (`@fawazahmed0/currency-api`).
- Bundled public-domain country flags via [Flagcdn](https://flagcdn.com).

## Legal

- [Privacy Policy](PRIVACY_POLICY.md)
- [EULA & Terms of Service](EULA_TERMS.md)
- [Open Source Licenses](OPEN_SOURCE_LICENSES.md)
