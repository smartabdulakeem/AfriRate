package com.afrirate.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ConversionEngineTest {

    private val sampleUsdRates = mapOf(
        "USD" to 1.0,
        "GHS" to 12.0,
        "NGN" to 1380.0,
        "XOF" to 600.0,
        "EUR" to 0.90,
        "CNY" to 6.72
    )

    @Test
    fun crossRate_ghsToNgn_isExact() {
        val rate = ConversionEngine.crossRate("GHS", "NGN", sampleUsdRates)
        assertNotNull(rate)
        assertEquals(0, rate!!.compareTo(BigDecimal("115")))
    }

    @Test
    fun crossRate_sameCurrency_isOne() {
        val rate = ConversionEngine.crossRate("GHS", "GHS", sampleUsdRates)
        assertEquals(BigDecimal.ONE, rate)
    }

    @Test
    fun crossRate_missingOrZeroCurrency_returnsNull() {
        assertNull(ConversionEngine.crossRate("GHS", "XYZ", sampleUsdRates))
        assertNull(ConversionEngine.crossRate("GHS", "NGN", mapOf("GHS" to 0.0, "NGN" to 1380.0)))
    }

    @Test
    fun parseAmount_handlesCommasSpacesAndLeadingDot() {
        assertEquals(BigDecimal("1500.50"), ConversionEngine.parseAmount("1,500.50"))
        assertEquals(BigDecimal("0.5"), ConversionEngine.parseAmount(".5"))
        assertEquals(BigDecimal("2000"), ConversionEngine.parseAmount(" 2 000 "))
        assertNull(ConversionEngine.parseAmount(""))
        assertNull(ConversionEngine.parseAmount("."))
        assertNull(ConversionEngine.parseAmount("-50"))
        assertNull(ConversionEngine.parseAmount("abc"))
    }

    @Test
    fun agentRate_normalizeAndQuoteCheck() {
        val forward = ConversionEngine.normalizeAgentRate(BigDecimal("110"), isRateForward = true)
        assertEquals(BigDecimal("110"), forward)

        val inverse = ConversionEngine.normalizeAgentRate(BigDecimal("0.01"), isRateForward = false)
        assertEquals(0, inverse!!.compareTo(BigDecimal("100")))

        val quoteRate = ConversionEngine.rateFromQuote(
            offeredFrom = BigDecimal("500"),
            receivedTo = BigDecimal("54000")
        )
        assertEquals(0, quoteRate!!.compareTo(BigDecimal("108")))
        assertNull(ConversionEngine.rateFromQuote(BigDecimal.ZERO, BigDecimal("100")))
    }

    @Test
    fun applyFee_flatAndPercent() {
        val gross = BigDecimal("100000")
        assertEquals(BigDecimal("98500"), ConversionEngine.applyFee(gross, FeeType.FLAT, BigDecimal("1500")))
        assertEquals(0, BigDecimal("98000").compareTo(ConversionEngine.applyFee(gross, FeeType.PERCENT, BigDecimal("2"))))
        assertEquals(BigDecimal.ZERO, ConversionEngine.applyFee(BigDecimal("100"), FeeType.FLAT, BigDecimal("500")))
    }

    @Test
    fun analyzeSpread_detectsMarkupAndBetterRate() {
        val high = ConversionEngine.analyzeSpread(
            amountFrom = BigDecimal("1000"),
            bankRate = BigDecimal("115"),
            agentNetOutput = BigDecimal("108000")
        )!!
        assertEquals(SpreadVerdict.HIGH_MARKUP, high.verdict)
        assertTrue(high.diffInToCurrency < BigDecimal.ZERO)
        assertTrue(high.percentDiff < BigDecimal("-4"))

        val fair = ConversionEngine.analyzeSpread(
            amountFrom = BigDecimal("1000"),
            bankRate = BigDecimal("115"),
            agentNetOutput = BigDecimal("114000")
        )!!
        assertEquals(SpreadVerdict.FAIR, fair.verdict)

        val better = ConversionEngine.analyzeSpread(
            amountFrom = BigDecimal("1000"),
            bankRate = BigDecimal("115"),
            agentNetOutput = BigDecimal("116000")
        )!!
        assertEquals(SpreadVerdict.BETTER_OR_EQUAL, better.verdict)
        assertTrue(better.diffInToCurrency > BigDecimal.ZERO)
    }

    @Test
    fun formatting_smartRateAndMoney() {
        assertEquals("1,250.50", ConversionEngine.formatMoney(BigDecimal("1250.5"), 2))
        assertEquals("1,251", ConversionEngine.formatMoney(BigDecimal("1250.5"), 0))
        assertEquals("0.008696", ConversionEngine.formatRate(BigDecimal("0.00869565")))
        assertEquals("-3.48%", ConversionEngine.formatPercent(BigDecimal("-3.478")))
        assertEquals("+1.20%", ConversionEngine.formatPercent(BigDecimal("1.2")))
    }
}
