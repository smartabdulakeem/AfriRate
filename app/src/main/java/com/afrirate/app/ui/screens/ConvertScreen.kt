package com.afrirate.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.afrirate.app.data.catalog.CountryCurrency
import com.afrirate.app.domain.ConversionEngine
import com.afrirate.app.domain.FeeType
import com.afrirate.app.ui.components.FlagBadge
import com.afrirate.app.ui.components.SpreadComparisonCard
import com.afrirate.app.ui.components.ThousandsSeparatorTransformation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.afrirate.app.ui.theme.LocalSemanticColors
import com.afrirate.app.ui.theme.ThemeMode
import com.afrirate.app.ui.viewmodel.AfriRateUiState
import com.afrirate.app.ui.viewmodel.AfriRateViewModel
import com.afrirate.app.ui.viewmodel.AgentInputMode
import com.afrirate.app.ui.viewmodel.CalculatorMode
import com.afrirate.app.ui.viewmodel.PickerTarget
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val QUICK_AMOUNTS = listOf(100, 500, 1000, 5000, 10000)
private val REFERENCE_AMOUNTS = listOf(1, 10, 50, 100, 500, 1000, 5000)

@Composable
fun ConvertScreen(
    state: AfriRateUiState,
    viewModel: AfriRateViewModel,
    modifier: Modifier = Modifier
) {
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var invertSummaryRate by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val semantic = LocalSemanticColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "AfriRate",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ghana · Africa · Global",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val refreshRotation = if (state.isRefreshing) {
                    val infinite = rememberInfiniteTransition(label = "refresh_spin")
                    infinite.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
                        label = "spin"
                    ).value
                } else 0f

                IconButton(onClick = { viewModel.refreshRates(silent = false) }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh bank rates",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.rotate(refreshRotation)
                    )
                }
                IconButton(onClick = { viewModel.cycleThemeMode() }) {
                    Icon(
                        imageVector = when (state.themeMode) {
                            ThemeMode.DARK -> Icons.Rounded.LightMode
                            else -> Icons.Rounded.DarkMode
                        },
                        contentDescription = "Toggle theme",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Segmented Calculator Mode Switcher
        CalculatorModeToggle(
            selected = state.calculatorMode,
            onSelect = viewModel::selectCalculatorMode
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Offline indicator pill (shown only when offline / fallback)
        AnimatedVisibility(visible = state.rateMessage != null || state.isUsingOfflineRates) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(semantic.spreadWarnBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = semantic.spreadWarn,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.rateMessage ?: "Using bundled offline rates — tap refresh when online",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.spreadWarn,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Stacked Currency Input Cards with Overlapping Swap Button
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CurrencyCard(
                    label = "You send / convert",
                    country = state.fromCountry,
                    amountText = state.fromAmountText,
                    readOnly = false,
                    accentBorder = state.calculatorMode == CalculatorMode.AGENT,
                    onPickCountry = { viewModel.openPicker(PickerTarget.FROM) },
                    onAmountChange = viewModel::onFromAmountChange,
                    formattedPreview = null
                )

                val isAgentMode = state.calculatorMode == CalculatorMode.AGENT
                val toLabel = if (isAgentMode) {
                    if (state.showFeeSection && state.feeType != FeeType.NONE && state.feeText.isNotBlank()) {
                        "Agent gives you (after fee)"
                    } else {
                        "Agent gives you"
                    }
                } else {
                    "Bank rate value"
                }

                val toFormattedPreview = when {
                    isAgentMode && state.agentNetOutput != null && state.lastEditedFrom ->
                        ConversionEngine.formatMoney(state.agentNetOutput, state.decimals)
                    !isAgentMode && state.bankOutputAmount != null && state.lastEditedFrom ->
                        ConversionEngine.formatMoney(state.bankOutputAmount, state.decimals)
                    else -> null
                }

                CurrencyCard(
                    label = toLabel,
                    country = state.toCountry,
                    amountText = state.toAmountText,
                    readOnly = isAgentMode && state.effectiveAgentForwardRate == null,
                    accentBorder = false,
                    highlightValue = true,
                    onPickCountry = { viewModel.openPicker(PickerTarget.TO) },
                    onAmountChange = viewModel::onToAmountChange,
                    formattedPreview = toFormattedPreview,
                    emptyHint = if (isAgentMode && state.effectiveAgentForwardRate == null) {
                        "Enter agent rate below"
                    } else null
                )
            }

            // Floating Swap Button
            Surface(
                onClick = viewModel::swapCurrencies,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                border = BorderStroke(3.dp, MaterialTheme.colorScheme.background),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(46.dp)
                    .zIndex(2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Swap currencies",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Amount Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(QUICK_AMOUNTS) { amount ->
                val isSelected = state.fromAmountText == amount.toString()
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setQuickAmount(amount) },
                    label = {
                        Text(
                            text = "${state.fromCountry.symbol}${ConversionEngine.formatMoney(BigDecimal(amount), 0)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // === Mode-specific Content ===
        if (state.calculatorMode == CalculatorMode.BANK) {
            BankModeDetails(
                state = state,
                invertSummaryRate = invertSummaryRate,
                onFlipRate = { invertSummaryRate = !invertSummaryRate },
                onSaveCalc = viewModel::saveCurrentCalculation,
                onCompareWithAgent = { viewModel.selectCalculatorMode(CalculatorMode.AGENT) }
            )
        } else {
            AgentModeDetails(
                state = state,
                viewModel = viewModel,
                onOpenSavePreset = { showSavePresetDialog = true }
            )
        }

        // Subtle Footer Attribution
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Bank rates by ${state.rateSnapshot?.sourceLabel ?: "ExchangeRate-API"} · ${formatTimestamp(state.rateSnapshot?.updatedAtEpochMillis)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )
    }

    if (showSavePresetDialog) {
        SavePresetDialog(
            fromCode = state.fromCountry.currencyCode,
            toCode = state.toCountry.currencyCode,
            rateText = state.effectiveAgentForwardRate?.let { ConversionEngine.formatRate(it) } ?: "",
            onDismiss = { showSavePresetDialog = false },
            onSave = { label ->
                viewModel.saveAgentPreset(label)
                showSavePresetDialog = false
            }
        )
    }
}

@Composable
private fun CalculatorModeToggle(
    selected: CalculatorMode,
    onSelect: (CalculatorMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ModeSegment(
            label = "Bank Rate",
            icon = Icons.Rounded.AccountBalance,
            selected = selected == CalculatorMode.BANK,
            onClick = { onSelect(CalculatorMode.BANK) },
            modifier = Modifier.weight(1f)
        )
        ModeSegment(
            label = "Agent Rate",
            icon = Icons.Rounded.Storefront,
            selected = selected == CalculatorMode.AGENT,
            onClick = { onSelect(CalculatorMode.AGENT) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModeSegment(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CurrencyCard(
    label: String,
    country: CountryCurrency,
    amountText: String,
    readOnly: Boolean,
    accentBorder: Boolean,
    highlightValue: Boolean = false,
    onPickCountry: () -> Unit,
    onAmountChange: (String) -> Unit,
    formattedPreview: String?,
    emptyHint: String? = null
) {
    val borderColor = if (accentBorder) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val thousandsTransform = remember { ThousandsSeparatorTransformation() }
    val focusManager = LocalFocusManager.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = country.currencyCode,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Country Flag & Picker Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .clickable(onClick = onPickCountry)
                        .padding(start = 8.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlagBadge(country = country, size = 24.dp, roundedRect = true)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = country.countryName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = country.currencyName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Choose country",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = country.symbol,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (highlightValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))

                if (readOnly || formattedPreview != null) {
                    if (readOnly) {
                        Text(
                            text = formattedPreview ?: emptyHint ?: "0.00",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 28.sp,
                                color = if (formattedPreview != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                }
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Show formatted value with live thousands commas while typing
                        BasicTextField(
                            value = amountText,
                            onValueChange = onAmountChange,
                            singleLine = true,
                            visualTransformation = thousandsTransform,
                            textStyle = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 28.sp,
                                color = if (highlightValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            decorationBox = { inner ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (amountText.isEmpty()) {
                                        Text(
                                            text = "0.00",
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontSize = 28.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                            )
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    BasicTextField(
                        value = amountText,
                        onValueChange = onAmountChange,
                        singleLine = true,
                        visualTransformation = thousandsTransform,
                        textStyle = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        decorationBox = { inner ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0.00",
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontSize = 28.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (formattedPreview != null && !readOnly) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "≈ ${country.symbol}$formattedPreview",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BankModeDetails(
    state: AfriRateUiState,
    invertSummaryRate: Boolean,
    onFlipRate: () -> Unit,
    onSaveCalc: () -> Unit,
    onCompareWithAgent: () -> Unit
) {
    val bankRate = state.bankRate

    // Unit Rate Summary Pill
    if (bankRate != null) {
        val displayLine = if (!invertSummaryRate) {
            "1 ${state.fromCountry.currencyCode} = ${ConversionEngine.formatRate(bankRate)} ${state.toCountry.currencyCode}"
        } else {
            val inv = ConversionEngine.invertRate(bankRate) ?: BigDecimal.ZERO
            "1 ${state.toCountry.currencyCode} = ${ConversionEngine.formatRate(inv)} ${state.fromCountry.currencyCode}"
        }
        Surface(
            onClick = onFlipRate,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Official Mid-Market Bank Rate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = displayLine,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Flip rate display",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Action Buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onSaveCalc,
            enabled = state.bankOutputAmount != null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save", maxLines = 1)
        }
        Button(
            onClick = onCompareWithAgent,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1.4f)
        ) {
            Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Compare Agent Rate", maxLines = 1)
        }
    }

    // Mini Quick Conversion Reference Table
    if (bankRate != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FlagBadge(country = state.fromCountry, size = 18.dp, roundedRect = true)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.fromCountry.currencyCode,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Quick Reference",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = state.toCountry.currencyCode,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FlagBadge(country = state.toCountry, size = 18.dp, roundedRect = true)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                REFERENCE_AMOUNTS.forEachIndexed { idx, qty ->
                    val converted = ConversionEngine.convert(BigDecimal(qty), bankRate)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.fromCountry.symbol}${ConversionEngine.formatMoney(BigDecimal(qty), 0)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.toCountry.symbol}${ConversionEngine.formatMoney(converted, state.decimals)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (idx < REFERENCE_AMOUNTS.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AgentModeDetails(
    state: AfriRateUiState,
    viewModel: AfriRateViewModel,
    onOpenSavePreset: () -> Unit
) {
    val thousandsTransform = remember { ThousandsSeparatorTransformation() }
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val cardBringIntoView = remember { BringIntoViewRequester() }
    val feeBringIntoView = remember { BringIntoViewRequester() }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(cardBringIntoView)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Agent Exchange Rate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (state.bankRate != null) {
                    TextButton(
                        onClick = viewModel::useBankRateAsAgentRate,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Use bank rate", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Input mode chips: Unit Rate vs Quote Check
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.agentInputMode == AgentInputMode.UNIT_RATE,
                    onClick = { viewModel.setAgentInputMode(AgentInputMode.UNIT_RATE) },
                    label = { Text("Unit Rate") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = state.agentInputMode == AgentInputMode.QUOTE_CHECK,
                    onClick = { viewModel.setAgentInputMode(AgentInputMode.QUOTE_CHECK) },
                    label = { Text("Quote Check") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.agentInputMode == AgentInputMode.UNIT_RATE) {
                val baseCode = if (state.isAgentRateForward) state.fromCountry.currencyCode else state.toCountry.currencyCode
                val quoteCode = if (state.isAgentRateForward) state.toCountry.currencyCode else state.fromCountry.currencyCode

                Text(
                    text = "Type the rate the agent quoted you:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1 $baseCode =",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = state.agentRateText,
                        onValueChange = viewModel::onAgentRateChange,
                        placeholder = {
                            val hint = if (state.isAgentRateForward) {
                                state.bankRate?.let { ConversionEngine.formatRate(it) } ?: "e.g. 110"
                            } else {
                                state.bankRate?.let {
                                    ConversionEngine.invertRate(it)?.let { inv -> ConversionEngine.formatRate(inv) }
                                } ?: "e.g. 0.009"
                            }
                            Text(hint)
                        },
                        singleLine = true,
                        visualTransformation = thousandsTransform,
                        suffix = { Text(quoteCode, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusEvent { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(220)
                                        cardBringIntoView.bringIntoView()
                                    }
                                }
                            }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = viewModel::flipAgentRateDirection,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Flip rate direction",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                // Quote Check mode: "I pay X, agent gives Y"
                Text(
                    text = "Enter what the agent offered so you see their real unit rate:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.quotePayText,
                        onValueChange = viewModel::onQuotePayChange,
                        label = { Text("I pay (${state.fromCountry.currencyCode})") },
                        singleLine = true,
                        visualTransformation = thousandsTransform,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusEvent { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(220)
                                        cardBringIntoView.bringIntoView()
                                    }
                                }
                            }
                    )
                    OutlinedTextField(
                        value = state.quoteReceiveText,
                        onValueChange = viewModel::onQuoteReceiveChange,
                        label = { Text("They give (${state.toCountry.currencyCode})") },
                        singleLine = true,
                        visualTransformation = thousandsTransform,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusEvent { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(220)
                                        cardBringIntoView.bringIntoView()
                                    }
                                }
                            }
                    )
                }
                if (state.effectiveAgentForwardRate != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Agent's effective rate: 1 ${state.fromCountry.currencyCode} = ${ConversionEngine.formatRate(state.effectiveAgentForwardRate)} ${state.toCountry.currencyCode}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Optional collapsible Fee / Charge section
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = viewModel::toggleFeeSection)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.showFeeSection && state.feeText.isNotBlank()) {
                        "Fee / MoMo Charge (${if (state.feeType == FeeType.PERCENT) "${state.feeText}%" else "${state.toCountry.symbol}${state.feeText}"})"
                    } else {
                        "Add optional fee / cash-out charge"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (state.showFeeSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Toggle fee",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = state.showFeeSection) {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.feeType == FeeType.FLAT,
                            onClick = { viewModel.setFeeType(FeeType.FLAT) },
                            label = { Text("Flat (${state.toCountry.symbol})") }
                        )
                        FilterChip(
                            selected = state.feeType == FeeType.PERCENT,
                            onClick = { viewModel.setFeeType(FeeType.PERCENT) },
                            label = { Text("Percent (%)") }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = state.feeText,
                        onValueChange = viewModel::onFeeChange,
                        placeholder = { Text(if (state.feeType == FeeType.PERCENT) "e.g. 1.5" else "e.g. 500") },
                        singleLine = true,
                        visualTransformation = thousandsTransform,
                        suffix = {
                            Text(if (state.feeType == FeeType.PERCENT) "%" else state.toCountry.currencyCode)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(feeBringIntoView)
                            .onFocusEvent { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        delay(220)
                                        feeBringIntoView.bringIntoView()
                                    }
                                }
                            }
                    )
                }
            }
        }
    }

    // Spread vs. Bank Comparison Card
    if (state.spreadAnalysis != null) {
        Spacer(modifier = Modifier.height(12.dp))
        SpreadComparisonCard(
            analysis = state.spreadAnalysis,
            fromCountry = state.fromCountry,
            toCountry = state.toCountry,
            decimals = state.decimals
        )
    }

    // Action Buttons
    Spacer(modifier = Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onOpenSavePreset,
            enabled = state.effectiveAgentForwardRate != null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Rate", maxLines = 1)
        }
        Button(
            onClick = viewModel::saveCurrentCalculation,
            enabled = state.agentNetOutput != null,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f)
        ) {
            Text("Save Calculation", maxLines = 1)
        }
    }
}

@Composable
private fun SavePresetDialog(
    fromCode: String,
    toCode: String,
    rateText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var label by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Agent Rate") },
        text = {
            Column {
                Text(
                    text = "1 $fromCode = $rateText $toCode",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Agent or bureau name") },
                    placeholder = { Text("e.g. Osu Forex, MoMo Agent") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(label) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun formatTimestamp(epochMillis: Long?): String {
    if (epochMillis == null || epochMillis <= 0L) return "Not synced yet"
    val diffMs = System.currentTimeMillis() - epochMillis
    val mins = diffMs / 60_000L
    return when {
        mins < 1 -> "Updated just now"
        mins < 60 -> "Updated ${mins}m ago"
        mins < 24 * 60 -> "Updated ${mins / 60}h ago"
        else -> {
            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
            "Updated ${fmt.format(Date(epochMillis))}"
        }
    }
}
