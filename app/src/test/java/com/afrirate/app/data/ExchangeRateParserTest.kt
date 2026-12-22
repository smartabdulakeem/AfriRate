package com.afrirate.app.data

import com.afrirate.app.data.network.ExchangeRateParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExchangeRateParserTest {

    @Test
    fun parseOpenErApi_validPayload_returnsSnapshot() {
        val raw = """
            {
              "result": "success",
              "time_last_update_unix": 1797897751,
              "rates": {
                "USD": 1,
                "GHS": 12.06,
                "NGN": 1387.06,
                "XOF": 613.07,
                "EUR": 0.93,
                "CNY": 6.71
              }
            }
        """.trimIndent()

        val snapshot = ExchangeRateParser.parseOpenErApi(raw)
        assertNotNull(snapshot)
        assertEquals(12.06, snapshot!!.usdRates["GHS"]!!, 0.001)
        assertEquals(1387.06, snapshot.usdRates["NGN"]!!, 0.001)
        assertEquals(1797897751000L, snapshot.updatedAtEpochMillis)
        assertEquals("ExchangeRate-API", snapshot.sourceLabel)
    }

    @Test
    fun parseOpenErApi_errorOrHtmlPayload_returnsNull() {
        val err = """{"result":"error","error-type":"invalid-key"}"""
        assertNull(ExchangeRateParser.parseOpenErApi(err))
        assertNull(ExchangeRateParser.parseOpenErApi("<html>502 Bad Gateway</html>"))
    }

    @Test
    fun parseOpenErApi_missingRequiredCurrenciesOrBadRate_returnsNull() {
        val missing = """{"result":"success","rates":{"USD":1,"GHS":12.06}}"""
        assertNull(ExchangeRateParser.parseOpenErApi(missing))

        val negativeGhs = """{"result":"success","rates":{"USD":1,"GHS":-12,"NGN":1387,"EUR":0.93,"CNY":6.71}}"""
        assertNull(ExchangeRateParser.parseOpenErApi(negativeGhs))
    }

    @Test
    fun parseCurrencyApiBackup_validPayload_uppercasesCodes() {
        val raw = """
            {
              "date": "2026-12-22",
              "usd": {
                "ghs": 12.05,
                "ngn": 1385.5,
                "eur": 0.93,
                "cny": 6.71
              }
            }
        """.trimIndent()

        val snapshot = ExchangeRateParser.parseCurrencyApiBackup(raw, nowEpochMillis = 999L)
        assertNotNull(snapshot)
        assertEquals(1.0, snapshot!!.usdRates["USD"]!!, 0.0001)
        assertEquals(12.05, snapshot.usdRates["GHS"]!!, 0.001)
        assertEquals(1385.5, snapshot.usdRates["NGN"]!!, 0.001)
        assertEquals(999L, snapshot.updatedAtEpochMillis)
    }
}
