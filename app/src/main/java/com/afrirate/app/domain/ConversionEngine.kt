package com.afrirate.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class SpreadVerdict {
    BETTER_OR_EQUAL,
    FAIR,         // Up to 1.5% below bank
    SLIGHT_MARKUP,// 1.5% to 4% below bank
    HIGH_MARKUP   // More than 4% below bank
}

enum class FeeType { NONE, FLAT, PERCENT }

data class SpreadAnalysis(
    val bankOutput: BigDecimal,
    val agentNetOutput: BigDecimal,
    val diffInToCurrency: BigDecimal,     // positive = better than bank, negative = less than bank
    val diffInFromCurrency: BigDecimal,   // approximate equivalent in source currency
    val percentDiff: BigDecimal,          // e.g. -3.10 means 3.10% less than bank
    val verdict: SpreadVerdict
)

object ConversionEngine {

    private val MC = MathContext(16, RoundingMode.HALF_UP)

    /**
     * Parses user-typed numeric text safely (handles commas, spaces, leading decimal dot).
     * Returns null when empty or invalid.
     */
    fun parseAmount(raw: String): BigDecimal? {
        val cleaned = raw.trim().replace(",", "").replace(" ", "")
        if (cleaned.isEmpty() || cleaned == ".") return null
        val normalized = if (cleaned.startsWith(".")) "0$cleaned" else cleaned
        return try {
            val value = BigDecimal(normalized)
            if (value < BigDecimal.ZERO) null else value
        } catch (_: NumberFormatException) {
            null
        }
    }

    /**
     * Calculates cross rate `1 fromCode = X toCode` from a map of USD-based rates.
     */
    fun crossRate(
        fromCode: String,
        toCode: String,
        usdRates: Map<String, Double>
    ): BigDecimal? {
        if (fromCode == toCode) return BigDecimal.ONE
        val fromUsd = usdRates[fromCode]?.takeIf { it > 0.0 && it.isFinite() } ?: return null
        val toUsd = usdRates[toCode]?.takeIf { it > 0.0 && it.isFinite() } ?: return null
        return BigDecimal.valueOf(toUsd).divide(BigDecimal.valueOf(fromUsd), MC)
    }

    fun convert(amount: BigDecimal, rate: BigDecimal): BigDecimal {
        if (rate <= BigDecimal.ZERO) return BigDecimal.ZERO
        return amount.multiply(rate, MC)
    }

    fun inverseConvert(targetAmount: BigDecimal, rate: BigDecimal): BigDecimal {
        if (rate <= BigDecimal.ZERO) return BigDecimal.ZERO
        return targetAmount.divide(rate, MC)
    }

    fun invertRate(rate: BigDecimal): BigDecimal? {
        if (rate <= BigDecimal.ZERO) return null
        return BigDecimal.ONE.divide(rate, MC)
    }

    /**
     * Given a unit rate entered by user in either direction:
     * - If `isRateForward == true`: user typed `1 FROM = input TO`
     * - If `isRateForward == false`: user typed `1 TO = input FROM`
     * Returns the normalized forward rate `1 FROM = X TO`.
     */
    fun normalizeAgentRate(inputRate: BigDecimal, isRateForward: Boolean): BigDecimal? {
        if (inputRate <= BigDecimal.ZERO) return null
        return if (isRateForward) inputRate else invertRate(inputRate)
    }

    /**
     * Quote Check mode: "I pay `offeredFrom`, agent gives me `receivedTo`".
     * Returns the effective forward rate `1 FROM = X TO`.
     */
    fun rateFromQuote(offeredFrom: BigDecimal, receivedTo: BigDecimal): BigDecimal? {
        if (offeredFrom <= BigDecimal.ZERO || receivedTo <= BigDecimal.ZERO) return null
        return receivedTo.divide(offeredFrom, MC)
    }

    /**
     * Reverse conversion on the Agent tab: given the net payout the user wants in `TO` currency,
     * calculates the exact `FROM` amount required before optional fees.
     */
    fun inverseAgentConvert(
        netTargetTo: BigDecimal,
        forwardRate: BigDecimal,
        feeType: FeeType = FeeType.NONE,
        feeValue: BigDecimal? = null
    ): BigDecimal? {
        if (netTargetTo <= BigDecimal.ZERO || forwardRate <= BigDecimal.ZERO) return null
        val grossTo = when (feeType) {
            FeeType.NONE -> netTargetTo
            FeeType.FLAT -> {
                val fee = feeValue?.takeIf { it > BigDecimal.ZERO } ?: BigDecimal.ZERO
                netTargetTo.add(fee, MC)
            }
            FeeType.PERCENT -> {
                val pct = feeValue?.takeIf { it > BigDecimal.ZERO } ?: BigDecimal.ZERO
                val keepFactor = BigDecimal.ONE.subtract(pct.divide(BigDecimal(100), MC), MC)
                if (keepFactor <= BigDecimal.ZERO) return null
                netTargetTo.divide(keepFactor, MC)
            }
        }
        return grossTo.divide(forwardRate, MC)
    }

    /**
     * Canonical pair key independent of direction, e.g. ("NGN","GHS") -> "GHS_NGN".
     */
    fun canonicalPairKey(codeA: String, codeB: String): String {
        return if (codeA <= codeB) "${codeA}_$codeB" else "${codeB}_$codeA"
    }

    /**
     * Encodes an agent rate with its human-entered anchor direction: "GHS|NGN|112"
     * meaning `1 GHS = 112 NGN`.
     */
    fun encodeDirectedRate(baseCode: String, quoteCode: String, rateText: String): String {
        return "$baseCode|$quoteCode|$rateText"
    }

    /**
     * Decodes a stored directed rate ("BASE|QUOTE|RATE") or legacy plain numeric string
     * for the currently selected `(fromCode, toCode)` pair.
     * Returns Pair(rateText, isRateForward) so the exact clean human rate is preserved
     * whether converting forward or on the opposite side.
     */
    fun resolveStoredAgentRate(
        fromCode: String,
        toCode: String,
        savedMap: Map<String, String>
    ): Pair<String, Boolean>? {
        val canonical = canonicalPairKey(fromCode, toCode)
        val raw = savedMap[canonical]
            ?: savedMap["${fromCode}_$toCode"]
            ?: savedMap["${toCode}_$fromCode"]
            ?: return null

        val parts = raw.split("|")
        if (parts.size == 3) {
            val base = parts[0]
            val quote = parts[1]
            val rate = parts[2]
            if (parseAmount(rate) == null) return null
            return when {
                base == fromCode && quote == toCode -> rate to true
                base == toCode && quote == fromCode -> rate to false
                else -> null
            }
        }

        // Backward compatibility with v1.0.0–1.0.2 plain numeric entries
        if (parseAmount(raw) == null) return null
        return when {
            savedMap.containsKey("${fromCode}_$toCode") -> raw to true
            savedMap.containsKey("${toCode}_$fromCode") -> raw to false
            else -> null
        }
    }

    /**
     * Applies an optional fee/charge deducted from the output amount (in TO currency)
     * or percentage fee before returning the net amount received.
     */
    fun applyFee(
        grossOutput: BigDecimal,
        feeType: FeeType,
        feeValue: BigDecimal?
    ): BigDecimal {
        if (feeType == FeeType.NONE || feeValue == null || feeValue <= BigDecimal.ZERO) {
            return grossOutput
        }
        val net = when (feeType) {
            FeeType.FLAT -> grossOutput.subtract(feeValue, MC)
            FeeType.PERCENT -> {
                val multiplier = BigDecimal.ONE.subtract(feeValue.divide(BigDecimal(100), MC), MC)
                grossOutput.multiply(multiplier, MC)
            }
            FeeType.NONE -> grossOutput
        }
        return if (net < BigDecimal.ZERO) BigDecimal.ZERO else net
    }

    /**
     * Compares an agent's net output against the official bank rate output.
     */
    fun analyzeSpread(
        amountFrom: BigDecimal,
        bankRate: BigDecimal,
        agentNetOutput: BigDecimal
    ): SpreadAnalysis? {
        if (amountFrom <= BigDecimal.ZERO || bankRate <= BigDecimal.ZERO) return null
        val bankOutput = convert(amountFrom, bankRate)
        if (bankOutput <= BigDecimal.ZERO) return null

        val diffTo = agentNetOutput.subtract(bankOutput, MC)
        val diffFrom = diffTo.divide(bankRate, MC)
        val pctDiff = diffTo
            .divide(bankOutput, MC)
            .multiply(BigDecimal(100), MC)

        val verdict = when {
            pctDiff >= BigDecimal.ZERO -> SpreadVerdict.BETTER_OR_EQUAL
            pctDiff >= BigDecimal("-1.5") -> SpreadVerdict.FAIR
            pctDiff >= BigDecimal("-4.0") -> SpreadVerdict.SLIGHT_MARKUP
            else -> SpreadVerdict.HIGH_MARKUP
        }

        return SpreadAnalysis(
            bankOutput = bankOutput,
            agentNetOutput = agentNetOutput,
            diffInToCurrency = diffTo,
            diffInFromCurrency = diffFrom,
            percentDiff = pctDiff,
            verdict = verdict
        )
    }

    fun formatMoney(amount: BigDecimal, decimals: Int = 2): String {
        val safeDecimals = decimals.coerceIn(0, 6)
        val rounded = amount.setScale(safeDecimals, RoundingMode.HALF_UP)
        val pattern = if (safeDecimals == 0) {
            "#,##0"
        } else {
            "#,##0." + "0".repeat(safeDecimals)
        }
        val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        return df.format(rounded)
    }

    /**
     * Formats an exchange rate smartly so small rates (like 1 NGN = 0.008695 GHS)
     * keep enough significant digits to remain accurate and readable.
     */
    fun formatRate(rate: BigDecimal): String {
        if (rate == BigDecimal.ZERO) return "0"
        val absRate = rate.abs()
        val pattern = when {
            absRate >= BigDecimal("100") -> "#,##0.00"
            absRate >= BigDecimal("1") -> "#,##0.####"
            absRate >= BigDecimal("0.01") -> "0.0000"
            else -> "0.000000"
        }
        val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        return df.format(rate)
    }

    fun formatPercent(pct: BigDecimal): String {
        val rounded = pct.setScale(2, RoundingMode.HALF_UP)
        val sign = if (rounded > BigDecimal.ZERO) "+" else ""
        return "$sign${DecimalFormat("0.00", DecimalFormatSymbols(Locale.US)).format(rounded)}%"
    }

    /**
     * Produces a plain decimal string suitable for pre-filling an editable input field
     * (no grouping commas).
     */
    fun toEditableString(value: BigDecimal, maxDecimals: Int = 6): String {
        if (value == BigDecimal.ZERO) return "0"
        return value
            .setScale(maxDecimals, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
