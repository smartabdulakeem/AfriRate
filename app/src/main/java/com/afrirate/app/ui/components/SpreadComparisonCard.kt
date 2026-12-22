package com.afrirate.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.afrirate.app.data.catalog.CountryCurrency
import com.afrirate.app.domain.ConversionEngine
import com.afrirate.app.domain.SpreadAnalysis
import com.afrirate.app.domain.SpreadVerdict
import com.afrirate.app.ui.theme.LocalSemanticColors

@Composable
fun SpreadComparisonCard(
    analysis: SpreadAnalysis,
    fromCountry: CountryCurrency,
    toCountry: CountryCurrency,
    decimals: Int,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current

    val (accent, bg, icon, headline) = when (analysis.verdict) {
        SpreadVerdict.BETTER_OR_EQUAL -> Quad(
            semantic.spreadGood,
            semantic.spreadGoodBg,
            Icons.Rounded.CheckCircle,
            "Better than or equal to bank rate"
        )
        SpreadVerdict.FAIR -> Quad(
            semantic.spreadGood,
            semantic.spreadGoodBg,
            Icons.Rounded.CheckCircle,
            "Fair agent rate (small spread)"
        )
        SpreadVerdict.SLIGHT_MARKUP -> Quad(
            semantic.spreadWarn,
            semantic.spreadWarnBg,
            Icons.Rounded.Info,
            "Moderate agent markup"
        )
        SpreadVerdict.HIGH_MARKUP -> Quad(
            semantic.spreadHigh,
            semantic.spreadHighBg,
            Icons.Rounded.Warning,
            "High agent markup — negotiate if possible"
        )
    }

    val isPositiveOrZero = analysis.diffInToCurrency >= java.math.BigDecimal.ZERO
    val absDiffTo = analysis.diffInToCurrency.abs()
    val absDiffFrom = analysis.diffInFromCurrency.abs()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = ConversionEngine.formatPercent(analysis.percentDiff),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val diffLabel = if (isPositiveOrZero) {
            "You gain ${toCountry.symbol}${ConversionEngine.formatMoney(absDiffTo, decimals)} vs. bank rate"
        } else {
            "Difference: -${toCountry.symbol}${ConversionEngine.formatMoney(absDiffTo, decimals)} (~${fromCountry.symbol}${ConversionEngine.formatMoney(absDiffFrom, decimals)}) vs. bank"
        }

        Text(
            text = diffLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bank gives ${toCountry.symbol}${ConversionEngine.formatMoney(analysis.bankOutput, decimals)}  ·  Agent gives ${toCountry.symbol}${ConversionEngine.formatMoney(analysis.agentNetOutput, decimals)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
