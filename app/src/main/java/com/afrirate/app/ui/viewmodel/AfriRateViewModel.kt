package com.afrirate.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.afrirate.app.data.catalog.CountryCurrency
import com.afrirate.app.data.catalog.CountryCurrencyCatalog
import com.afrirate.app.data.local.AgentPreset
import com.afrirate.app.data.local.ConversionRecord
import com.afrirate.app.data.local.PreferencesStore
import com.afrirate.app.data.network.ExchangeRateApi
import com.afrirate.app.data.network.RateSnapshot
import com.afrirate.app.domain.ConversionEngine
import com.afrirate.app.domain.FeeType
import com.afrirate.app.domain.SpreadAnalysis
import com.afrirate.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

enum class CalculatorMode { BANK, AGENT }
enum class AgentInputMode { UNIT_RATE, QUOTE_CHECK }
enum class ActiveTab { CONVERT, RATES, SAVED }
enum class PickerTarget { FROM, TO, RATES_BASE }

data class AfriRateUiState(
    val activeTab: ActiveTab = ActiveTab.CONVERT,
    val calculatorMode: CalculatorMode = CalculatorMode.BANK,
    val fromCountry: CountryCurrency = CountryCurrencyCatalog.defaultFrom(),
    val toCountry: CountryCurrency = CountryCurrencyCatalog.defaultTo(),
    val ratesBaseCountry: CountryCurrency = CountryCurrencyCatalog.defaultFrom(),

    // Editable inputs
    val fromAmountText: String = "1000",
    val toAmountText: String = "",
    val lastEditedFrom: Boolean = true,

    // Agent mode state
    val agentInputMode: AgentInputMode = AgentInputMode.UNIT_RATE,
    val agentRateText: String = "",
    val isAgentRateForward: Boolean = true, // true: 1 FROM = X TO, false: 1 TO = X FROM
    val quotePayText: String = "100",
    val quoteReceiveText: String = "",
    val showFeeSection: Boolean = false,
    val feeType: FeeType = FeeType.NONE,
    val feeText: String = "",

    // Live rate feed state
    val rateSnapshot: RateSnapshot? = null,
    val isRefreshing: Boolean = false,
    val rateMessage: String? = null, // Transient error / offline notice
    val isUsingOfflineRates: Boolean = true,

    // Computed outputs
    val bankRate: BigDecimal? = null,
    val bankOutputAmount: BigDecimal? = null,
    val effectiveAgentForwardRate: BigDecimal? = null,
    val agentGrossOutput: BigDecimal? = null,
    val agentNetOutput: BigDecimal? = null,
    val spreadAnalysis: SpreadAnalysis? = null,

    // Persisted collections & settings
    val savedAgentRates: Map<String, String> = emptyMap(),
    val presets: List<AgentPreset> = emptyList(),
    val history: List<ConversionRecord> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val decimals: Int = 2,

    // UI transient state
    val pickerTarget: PickerTarget? = null,
    val toastMessage: String? = null
)

class AfriRateViewModel(application: Application) : AndroidViewModel(application) {

    private val store = PreferencesStore(application.applicationContext)
    private val api = ExchangeRateApi()

    private val _uiState = MutableStateFlow(AfriRateUiState())
    val uiState: StateFlow<AfriRateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // 1. Load saved settings & last agent rates first
            val settings = store.settingsFlow.first()
            val lastAgentMap = store.lastAgentRatesFlow.first()
            val from = CountryCurrencyCatalog.findById(settings.fromId) ?: CountryCurrencyCatalog.defaultFrom()
            val to = CountryCurrencyCatalog.findById(settings.toId) ?: CountryCurrencyCatalog.defaultTo()
            val ratesBase = CountryCurrencyCatalog.findById(settings.ratesBaseId) ?: CountryCurrencyCatalog.defaultFrom()

            // 2. Load cached rates or bundled baseline immediately so app works offline at launch
            val cached = store.loadCachedRates()
            val baseline = store.loadBundledBaselineRates()
            val initialSnapshot = cached ?: baseline

            val resolved = ConversionEngine.resolveStoredAgentRate(
                from.currencyCode,
                to.currencyCode,
                lastAgentMap
            )

            _uiState.update { state ->
                recompute(
                    state.copy(
                        fromCountry = from,
                        toCountry = to,
                        ratesBaseCountry = ratesBase,
                        themeMode = settings.themeMode,
                        decimals = settings.decimals,
                        savedAgentRates = lastAgentMap,
                        agentRateText = resolved?.first ?: "",
                        isAgentRateForward = resolved?.second ?: true,
                        rateSnapshot = initialSnapshot,
                        isUsingOfflineRates = initialSnapshot?.isOfflineBaseline ?: true
                    )
                )
            }

            // 3. Observe presets & history reactively
            launch {
                store.presetsFlow.collect { list ->
                    _uiState.update { it.copy(presets = list) }
                }
            }
            launch {
                store.historyFlow.collect { list ->
                    _uiState.update { it.copy(history = list) }
                }
            }

            // 4. Refresh live rates silently in background
            refreshRates(silent = true)
        }
    }

    fun selectTab(tab: ActiveTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectCalculatorMode(mode: CalculatorMode) {
        _uiState.update { state ->
            recompute(state.copy(calculatorMode = mode, lastEditedFrom = true))
        }
    }

    fun refreshRates(silent: Boolean = false) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, rateMessage = if (silent) it.rateMessage else null) }
            val result = api.fetchLatestUsdRates()
            result.onSuccess { snapshot ->
                store.saveCachedRates(snapshot)
                _uiState.update { state ->
                    recompute(
                        state.copy(
                            rateSnapshot = snapshot,
                            isRefreshing = false,
                            isUsingOfflineRates = false,
                            rateMessage = null,
                            toastMessage = if (silent) state.toastMessage else "Bank rates updated"
                        )
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        isRefreshing = false,
                        isUsingOfflineRates = true,
                        rateMessage = if (state.rateSnapshot != null) {
                            "Offline — showing saved rates"
                        } else {
                            "Could not reach rate server"
                        },
                        toastMessage = if (silent) state.toastMessage else "No internet — using saved rates"
                    )
                }
            }
        }
    }

    fun onFromAmountChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state ->
            recompute(
                state.copy(
                    fromAmountText = sanitized,
                    lastEditedFrom = true
                )
            )
        }
    }

    fun onToAmountChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state ->
            recompute(
                state.copy(
                    toAmountText = sanitized,
                    lastEditedFrom = false
                )
            )
        }
    }

    fun setQuickAmount(amount: Int) {
        onFromAmountChange(amount.toString())
    }

    fun swapCurrencies() {
        _uiState.update { state ->
            val newFrom = state.toCountry
            val newTo = state.fromCountry

            // Preserve the exact active agent rate across the swap so setting GHS->NGN
            // works seamlessly on the opposite side (NGN->GHS) without zeroing out or
            // turning a clean rate like "112" into "0.008929".
            val (nextMode, nextRateText, nextForward) = when {
                state.agentInputMode == AgentInputMode.UNIT_RATE &&
                    ConversionEngine.parseAmount(state.agentRateText)?.let { it > BigDecimal.ZERO } == true -> {
                    Triple(AgentInputMode.UNIT_RATE, state.agentRateText, !state.isAgentRateForward)
                }
                state.agentInputMode == AgentInputMode.QUOTE_CHECK &&
                    state.effectiveAgentForwardRate != null &&
                    state.effectiveAgentForwardRate > BigDecimal.ZERO -> {
                    Triple(
                        AgentInputMode.UNIT_RATE,
                        ConversionEngine.toEditableString(state.effectiveAgentForwardRate, 4),
                        false
                    )
                }
                else -> {
                    val resolved = ConversionEngine.resolveStoredAgentRate(
                        newFrom.currencyCode,
                        newTo.currencyCode,
                        state.savedAgentRates
                    )
                    Triple(
                        AgentInputMode.UNIT_RATE,
                        resolved?.first ?: "",
                        resolved?.second ?: true
                    )
                }
            }

            viewModelScope.launch {
                store.saveSelectedPair(newFrom.id, newTo.id)
            }

            val updatedSaved = persistDirectedRateIfValid(
                savedMap = state.savedAgentRates,
                fromCode = newFrom.currencyCode,
                toCode = newTo.currencyCode,
                rateText = nextRateText,
                isRateForward = nextForward
            )

            recompute(
                state.copy(
                    fromCountry = newFrom,
                    toCountry = newTo,
                    agentInputMode = nextMode,
                    agentRateText = nextRateText,
                    isAgentRateForward = nextForward,
                    savedAgentRates = updatedSaved,
                    quoteReceiveText = "",
                    lastEditedFrom = true
                )
            )
        }
    }

    fun openPicker(target: PickerTarget) {
        _uiState.update { it.copy(pickerTarget = target) }
    }

    fun closePicker() {
        _uiState.update { it.copy(pickerTarget = null) }
    }

    fun onCountrySelected(country: CountryCurrency) {
        val current = _uiState.value
        val target = current.pickerTarget ?: return
        if ((target == PickerTarget.FROM && country.id == current.toCountry.id) ||
            (target == PickerTarget.TO && country.id == current.fromCountry.id)
        ) {
            _uiState.update { it.copy(pickerTarget = null) }
            swapCurrencies()
            return
        }
        _uiState.update { state ->
            when (target) {
                PickerTarget.FROM -> {
                    val newTo = state.toCountry
                    val resolved = ConversionEngine.resolveStoredAgentRate(
                        country.currencyCode,
                        newTo.currencyCode,
                        state.savedAgentRates
                    )
                    viewModelScope.launch { store.saveSelectedPair(country.id, newTo.id) }
                    recompute(
                        state.copy(
                            fromCountry = country,
                            toCountry = newTo,
                            agentInputMode = AgentInputMode.UNIT_RATE,
                            agentRateText = resolved?.first ?: "",
                            isAgentRateForward = resolved?.second ?: true,
                            pickerTarget = null,
                            lastEditedFrom = true
                        )
                    )
                }
                PickerTarget.TO -> {
                    val newFrom = state.fromCountry
                    val resolved = ConversionEngine.resolveStoredAgentRate(
                        newFrom.currencyCode,
                        country.currencyCode,
                        state.savedAgentRates
                    )
                    viewModelScope.launch { store.saveSelectedPair(newFrom.id, country.id) }
                    recompute(
                        state.copy(
                            fromCountry = newFrom,
                            toCountry = country,
                            agentInputMode = AgentInputMode.UNIT_RATE,
                            agentRateText = resolved?.first ?: "",
                            isAgentRateForward = resolved?.second ?: true,
                            pickerTarget = null,
                            lastEditedFrom = true
                        )
                    )
                }
                PickerTarget.RATES_BASE -> {
                    viewModelScope.launch { store.saveRatesBaseId(country.id) }
                    state.copy(ratesBaseCountry = country, pickerTarget = null)
                }
            }
        }
    }

    fun convertFromRatesBoard(target: CountryCurrency) {
        _uiState.update { state ->
            val from = state.ratesBaseCountry
            val newTo = if (target.id == from.id) {
                if (from.id == "GH") CountryCurrencyCatalog.defaultTo() else CountryCurrencyCatalog.defaultFrom()
            } else target
            val resolved = ConversionEngine.resolveStoredAgentRate(
                from.currencyCode,
                newTo.currencyCode,
                state.savedAgentRates
            )
            viewModelScope.launch { store.saveSelectedPair(from.id, newTo.id) }
            recompute(
                state.copy(
                    fromCountry = from,
                    toCountry = newTo,
                    agentInputMode = AgentInputMode.UNIT_RATE,
                    agentRateText = resolved?.first ?: "",
                    isAgentRateForward = resolved?.second ?: true,
                    activeTab = ActiveTab.CONVERT,
                    calculatorMode = CalculatorMode.BANK,
                    lastEditedFrom = true
                )
            )
        }
    }

    // === Agent Calculator Actions ===

    fun setAgentInputMode(mode: AgentInputMode) {
        _uiState.update { state ->
            recompute(state.copy(agentInputMode = mode))
        }
    }

    fun onAgentRateChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state ->
            val next = recompute(state.copy(agentRateText = sanitized))
            val updatedMap = persistDirectedRateIfValid(
                savedMap = next.savedAgentRates,
                fromCode = next.fromCountry.currencyCode,
                toCode = next.toCountry.currencyCode,
                rateText = sanitized,
                isRateForward = next.isAgentRateForward
            )
            next.copy(savedAgentRates = updatedMap)
        }
    }

    fun flipAgentRateDirection() {
        _uiState.update { state ->
            val currentParsed = ConversionEngine.parseAmount(state.agentRateText)
            val flippedText = if (currentParsed != null && currentParsed > BigDecimal.ZERO) {
                ConversionEngine.invertRate(currentParsed)?.let {
                    ConversionEngine.toEditableString(it, 6)
                } ?: ""
            } else ""
            val nextForward = !state.isAgentRateForward
            val updatedMap = persistDirectedRateIfValid(
                savedMap = state.savedAgentRates,
                fromCode = state.fromCountry.currencyCode,
                toCode = state.toCountry.currencyCode,
                rateText = flippedText,
                isRateForward = nextForward
            )
            recompute(
                state.copy(
                    isAgentRateForward = nextForward,
                    agentRateText = flippedText,
                    savedAgentRates = updatedMap
                )
            )
        }
    }

    fun onQuotePayChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state ->
            val next = recompute(state.copy(quotePayText = sanitized))
            val forward = next.effectiveAgentForwardRate
            val updatedMap = if (forward != null && forward > BigDecimal.ZERO) {
                persistDirectedRateIfValid(
                    savedMap = next.savedAgentRates,
                    fromCode = next.fromCountry.currencyCode,
                    toCode = next.toCountry.currencyCode,
                    rateText = ConversionEngine.toEditableString(forward, 6),
                    isRateForward = true
                )
            } else next.savedAgentRates
            next.copy(savedAgentRates = updatedMap)
        }
    }

    fun onQuoteReceiveChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state ->
            val next = recompute(state.copy(quoteReceiveText = sanitized))
            val forward = next.effectiveAgentForwardRate
            val updatedMap = if (forward != null && forward > BigDecimal.ZERO) {
                persistDirectedRateIfValid(
                    savedMap = next.savedAgentRates,
                    fromCode = next.fromCountry.currencyCode,
                    toCode = next.toCountry.currencyCode,
                    rateText = ConversionEngine.toEditableString(forward, 6),
                    isRateForward = true
                )
            } else next.savedAgentRates
            next.copy(savedAgentRates = updatedMap)
        }
    }

    fun useBankRateAsAgentRate() {
        _uiState.update { state ->
            val bank = state.bankRate ?: return@update state
            val rateToShow = if (state.isAgentRateForward) {
                bank
            } else {
                ConversionEngine.invertRate(bank) ?: bank
            }
            val text = ConversionEngine.toEditableString(rateToShow, 4)
            val updatedMap = persistDirectedRateIfValid(
                savedMap = state.savedAgentRates,
                fromCode = state.fromCountry.currencyCode,
                toCode = state.toCountry.currencyCode,
                rateText = text,
                isRateForward = state.isAgentRateForward
            )
            recompute(
                state.copy(
                    agentInputMode = AgentInputMode.UNIT_RATE,
                    agentRateText = text,
                    savedAgentRates = updatedMap,
                    toastMessage = "Copied live bank rate — adjust as needed"
                )
            )
        }
    }

    fun toggleFeeSection() {
        _uiState.update { state ->
            val nextOpen = !state.showFeeSection
            val nextType = if (nextOpen && state.feeType == FeeType.NONE) FeeType.FLAT else state.feeType
            recompute(state.copy(showFeeSection = nextOpen, feeType = nextType))
        }
    }

    fun setFeeType(type: FeeType) {
        _uiState.update { state -> recompute(state.copy(feeType = type)) }
    }

    fun onFeeChange(input: String) {
        val sanitized = sanitizeNumericInput(input)
        _uiState.update { state -> recompute(state.copy(feeText = sanitized)) }
    }

    fun saveAgentPreset(label: String) {
        val state = _uiState.value
        val forward = state.effectiveAgentForwardRate ?: return
        if (forward <= BigDecimal.ZERO) return
        val cleanLabel = label.trim().ifEmpty { "${state.fromCountry.currencyCode}/${state.toCountry.currencyCode} Agent" }
        val preset = AgentPreset(
            id = UUID.randomUUID().toString(),
            label = cleanLabel,
            fromId = state.fromCountry.id,
            toId = state.toCountry.id,
            fromCode = state.fromCountry.currencyCode,
            toCode = state.toCountry.currencyCode,
            forwardRate = ConversionEngine.toEditableString(forward, 6),
            savedAtEpochMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            store.addOrUpdatePreset(preset)
            _uiState.update { it.copy(toastMessage = "Saved \"$cleanLabel\"") }
        }
    }

    fun loadPreset(preset: AgentPreset) {
        val from = CountryCurrencyCatalog.findById(preset.fromId) ?: CountryCurrencyCatalog.defaultFrom()
        val to = CountryCurrencyCatalog.findById(preset.toId) ?: CountryCurrencyCatalog.defaultTo()
        viewModelScope.launch { store.saveSelectedPair(from.id, to.id) }
        _uiState.update { state ->
            recompute(
                state.copy(
                    fromCountry = from,
                    toCountry = to,
                    calculatorMode = CalculatorMode.AGENT,
                    agentInputMode = AgentInputMode.UNIT_RATE,
                    isAgentRateForward = true,
                    agentRateText = preset.forwardRate,
                    activeTab = ActiveTab.CONVERT,
                    toastMessage = "Loaded \"${preset.label}\""
                )
            )
        }
    }

    fun deletePreset(id: String) {
        viewModelScope.launch { store.deletePreset(id) }
    }

    fun saveCurrentCalculation() {
        val state = _uiState.value
        val amount = ConversionEngine.parseAmount(state.fromAmountText) ?: return
        if (amount <= BigDecimal.ZERO) return

        val isAgent = state.calculatorMode == CalculatorMode.AGENT
        val rate = (if (isAgent) state.effectiveAgentForwardRate else state.bankRate) ?: return
        val output = (if (isAgent) state.agentNetOutput else state.bankOutputAmount) ?: return

        val record = ConversionRecord(
            id = UUID.randomUUID().toString(),
            mode = if (isAgent) "AGENT" else "BANK",
            fromId = state.fromCountry.id,
            toId = state.toCountry.id,
            fromCode = state.fromCountry.currencyCode,
            toCode = state.toCountry.currencyCode,
            inputAmount = ConversionEngine.toEditableString(amount, state.decimals),
            outputAmount = ConversionEngine.formatMoney(output, state.decimals),
            rateUsed = ConversionEngine.formatRate(rate),
            timestampMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            store.addHistoryRecord(record)
            _uiState.update { it.copy(toastMessage = "Saved to history") }
        }
    }

    fun loadHistoryRecord(record: ConversionRecord) {
        val from = CountryCurrencyCatalog.findById(record.fromId) ?: CountryCurrencyCatalog.defaultFrom()
        val to = CountryCurrencyCatalog.findById(record.toId) ?: CountryCurrencyCatalog.defaultTo()
        val mode = if (record.mode == "AGENT") CalculatorMode.AGENT else CalculatorMode.BANK
        viewModelScope.launch { store.saveSelectedPair(from.id, to.id) }
        _uiState.update { state ->
            recompute(
                state.copy(
                    fromCountry = from,
                    toCountry = to,
                    fromAmountText = record.inputAmount,
                    calculatorMode = mode,
                    agentRateText = if (mode == CalculatorMode.AGENT) {
                        record.rateUsed.replace(",", "")
                    } else state.agentRateText,
                    agentInputMode = AgentInputMode.UNIT_RATE,
                    isAgentRateForward = true,
                    activeTab = ActiveTab.CONVERT,
                    lastEditedFrom = true
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            store.clearHistory()
            _uiState.update { it.copy(toastMessage = "History cleared") }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { store.saveThemeMode(mode) }
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun cycleThemeMode() {
        val next = when (_uiState.value.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun setDecimals(decimals: Int) {
        val clamped = decimals.coerceIn(0, 4)
        viewModelScope.launch { store.saveDecimals(clamped) }
        _uiState.update { state -> recompute(state.copy(decimals = clamped)) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun recompute(state: AfriRateUiState): AfriRateUiState {
        val usdRates = state.rateSnapshot?.usdRates ?: emptyMap()
        val bankRate = ConversionEngine.crossRate(
            fromCode = state.fromCountry.currencyCode,
            toCode = state.toCountry.currencyCode,
            usdRates = usdRates
        )

        val effectiveAgentForward = when (state.agentInputMode) {
            AgentInputMode.UNIT_RATE -> {
                val typed = ConversionEngine.parseAmount(state.agentRateText)
                if (typed != null) ConversionEngine.normalizeAgentRate(typed, state.isAgentRateForward) else null
            }
            AgentInputMode.QUOTE_CHECK -> {
                val pay = ConversionEngine.parseAmount(state.quotePayText)
                val receive = ConversionEngine.parseAmount(state.quoteReceiveText)
                if (pay != null && receive != null) ConversionEngine.rateFromQuote(pay, receive) else null
            }
        }

        val feeValue = ConversionEngine.parseAmount(state.feeText)
        val activeFeeType = if (state.showFeeSection) state.feeType else FeeType.NONE

        // Support bi-directional editing in BOTH Bank and Agent modes
        val computedFromText = if (state.lastEditedFrom) {
            state.fromAmountText
        } else {
            val parsedTo = ConversionEngine.parseAmount(state.toAmountText)
            if (parsedTo == null || parsedTo <= BigDecimal.ZERO) {
                ""
            } else {
                when (state.calculatorMode) {
                    CalculatorMode.BANK -> {
                        if (bankRate != null && bankRate > BigDecimal.ZERO) {
                            ConversionEngine.toEditableString(
                                ConversionEngine.inverseConvert(parsedTo, bankRate),
                                state.decimals
                            )
                        } else ""
                    }
                    CalculatorMode.AGENT -> {
                        if (effectiveAgentForward != null && effectiveAgentForward > BigDecimal.ZERO) {
                            ConversionEngine.inverseAgentConvert(
                                netTargetTo = parsedTo,
                                forwardRate = effectiveAgentForward,
                                feeType = activeFeeType,
                                feeValue = feeValue
                            )?.let { ConversionEngine.toEditableString(it, state.decimals) } ?: ""
                        } else ""
                    }
                }
            }
        }

        val parsedFrom = ConversionEngine.parseAmount(computedFromText)
        val hasValidAmount = parsedFrom != null && parsedFrom > BigDecimal.ZERO
        val amountFrom = parsedFrom ?: BigDecimal.ZERO
        val bankOutput = if (bankRate != null && hasValidAmount) ConversionEngine.convert(amountFrom, bankRate) else null

        val agentGross = if (effectiveAgentForward != null && hasValidAmount) {
            ConversionEngine.convert(amountFrom, effectiveAgentForward)
        } else null

        val agentNet = if (agentGross != null) {
            ConversionEngine.applyFee(agentGross, activeFeeType, feeValue)
        } else null

        val spread = if (bankRate != null && agentNet != null && amountFrom > BigDecimal.ZERO) {
            ConversionEngine.analyzeSpread(
                amountFrom = amountFrom,
                bankRate = bankRate,
                agentNetOutput = agentNet
            )
        } else null

        val displayToText = if (state.lastEditedFrom) {
            if (!hasValidAmount) {
                ""
            } else {
                when (state.calculatorMode) {
                    CalculatorMode.BANK -> bankOutput?.let { ConversionEngine.toEditableString(it, state.decimals) } ?: ""
                    CalculatorMode.AGENT -> agentNet?.let { ConversionEngine.toEditableString(it, state.decimals) } ?: ""
                }
            }
        } else {
            state.toAmountText
        }

        return state.copy(
            fromAmountText = computedFromText,
            bankRate = bankRate,
            bankOutputAmount = bankOutput,
            effectiveAgentForwardRate = effectiveAgentForward,
            agentGrossOutput = agentGross,
            agentNetOutput = agentNet,
            spreadAnalysis = spread,
            toAmountText = displayToText
        )
    }

    private fun persistDirectedRateIfValid(
        savedMap: Map<String, String>,
        fromCode: String,
        toCode: String,
        rateText: String,
        isRateForward: Boolean
    ): Map<String, String> {
        val parsed = ConversionEngine.parseAmount(rateText)
        if (parsed == null || parsed <= BigDecimal.ZERO) return savedMap
        val canonicalKey = ConversionEngine.canonicalPairKey(fromCode, toCode)
        val base = if (isRateForward) fromCode else toCode
        val quote = if (isRateForward) toCode else fromCode
        val encoded = ConversionEngine.encodeDirectedRate(base, quote, rateText)
        viewModelScope.launch { store.saveLastAgentRate(canonicalKey, encoded) }
        return savedMap + (canonicalKey to encoded)
    }

    private fun sanitizeNumericInput(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        val singleDot = if (firstDot >= 0) {
            filtered.substring(0, firstDot + 1) + filtered.substring(firstDot + 1).replace(".", "")
        } else filtered
        return singleDot.take(15)
    }
}
