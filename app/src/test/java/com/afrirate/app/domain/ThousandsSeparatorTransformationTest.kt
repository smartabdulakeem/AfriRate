package com.afrirate.app.domain

import androidx.compose.ui.text.AnnotatedString
import com.afrirate.app.ui.components.ThousandsSeparatorTransformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThousandsSeparatorTransformationTest {

    private val transformation = ThousandsSeparatorTransformation()

    @Test
    fun formatsIntegersAndDecimalsWithCommas() {
        assertEquals("", ThousandsSeparatorTransformation.formatWithCommas(""))
        assertEquals("5", ThousandsSeparatorTransformation.formatWithCommas("5"))
        assertEquals("999", ThousandsSeparatorTransformation.formatWithCommas("999"))
        assertEquals("1,000", ThousandsSeparatorTransformation.formatWithCommas("1000"))
        assertEquals("40,000", ThousandsSeparatorTransformation.formatWithCommas("40000"))
        assertEquals("1,250,000.75", ThousandsSeparatorTransformation.formatWithCommas("1250000.75"))
        assertEquals(".5", ThousandsSeparatorTransformation.formatWithCommas(".5"))
        assertEquals("10,000.", ThousandsSeparatorTransformation.formatWithCommas("10000."))
    }

    @Test
    fun offsetMapping_isValidAndMonotonicForAllPositions() {
        val samples = listOf("", "0", "999", "1000", "40000", "40000.50", "1234567890.12", ".5", "10000.")
        for (raw in samples) {
            val result = transformation.filter(AnnotatedString(raw))
            val formatted = result.text.text
            val map = result.offsetMapping

            var prevTrans = -1
            for (i in 0..raw.length) {
                val t = map.originalToTransformed(i)
                assertTrue("orig->trans out of bounds for '$raw' at $i: $t", t in 0..formatted.length)
                assertTrue("orig->trans not monotonic for '$raw' at $i", t >= prevTrans)
                prevTrans = t
                val back = map.transformedToOriginal(t)
                assertEquals("roundtrip mismatch for '$raw' at $i", i, back)
            }

            var prevOrig = -1
            for (j in 0..formatted.length) {
                val o = map.transformedToOriginal(j)
                assertTrue("trans->orig out of bounds for '$raw' at $j: $o", o in 0..raw.length)
                assertTrue("trans->orig not monotonic for '$raw' at $j", o >= prevOrig)
                prevOrig = o
            }
        }
    }
}
