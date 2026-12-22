package com.afrirate.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Formats raw numeric text (e.g. "40000.50") with standard thousands commas ("40,000.50")
 * while keeping exact cursor offset mapping in both directions so typing, deleting,
 * and moving the cursor feel completely natural.
 */
class ThousandsSeparatorTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = formatWithCommas(raw)

        // Precompute exact bidirectional offset tables for every index 0..length
        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = IntArray(formatted.length + 1)

        var rIdx = 0
        var fIdx = 0
        while (fIdx < formatted.length) {
            if (formatted[fIdx] == ',') {
                transToOrig[fIdx] = rIdx
                fIdx++
            } else {
                origToTrans[rIdx] = fIdx
                transToOrig[fIdx] = rIdx
                rIdx++
                fIdx++
            }
        }
        origToTrans[raw.length] = formatted.length
        transToOrig[formatted.length] = raw.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, raw.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, formatted.length)]
            }
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }

    companion object {
        fun formatWithCommas(raw: String): String {
            if (raw.isEmpty()) return ""
            val dotIndex = raw.indexOf('.')
            val intPart = if (dotIndex >= 0) raw.substring(0, dotIndex) else raw
            val fracPart = if (dotIndex >= 0) raw.substring(dotIndex) else ""

            if (intPart.length <= 3) return raw

            val sb = StringBuilder(raw.length + intPart.length / 3)
            val firstGroupLen = intPart.length % 3
            var i = 0
            if (firstGroupLen > 0) {
                sb.append(intPart, 0, firstGroupLen)
                i = firstGroupLen
            }
            while (i < intPart.length) {
                if (sb.isNotEmpty()) sb.append(',')
                sb.append(intPart, i, i + 3)
                i += 3
            }
            sb.append(fracPart)
            return sb.toString()
        }
    }
}
