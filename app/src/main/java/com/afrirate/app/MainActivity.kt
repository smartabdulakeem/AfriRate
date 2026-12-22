package com.afrirate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.afrirate.app.ui.components.CurrencyPickerSheet
import com.afrirate.app.ui.screens.ConvertScreen
import com.afrirate.app.ui.screens.RatesScreen
import com.afrirate.app.ui.screens.SavedScreen
import com.afrirate.app.ui.theme.AfriRateTheme
import com.afrirate.app.ui.viewmodel.ActiveTab
import com.afrirate.app.ui.viewmodel.AfriRateViewModel
import com.afrirate.app.ui.viewmodel.PickerTarget

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AfriRateApp()
        }
    }
}

@Composable
private fun AfriRateApp(viewModel: AfriRateViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    AfriRateTheme(themeMode = state.themeMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NavigationBarItem(
                        selected = state.activeTab == ActiveTab.CONVERT,
                        onClick = { viewModel.selectTab(ActiveTab.CONVERT) },
                        icon = { Icon(Icons.Rounded.CurrencyExchange, contentDescription = "Convert") },
                        label = { Text("Convert") },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == ActiveTab.RATES,
                        onClick = { viewModel.selectTab(ActiveTab.RATES) },
                        icon = { Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = "Rates") },
                        label = { Text("Rates") },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == ActiveTab.SAVED,
                        onClick = { viewModel.selectTab(ActiveTab.SAVED) },
                        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = "Saved") },
                        label = { Text("Saved") },
                        colors = itemColors
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {
                when (state.activeTab) {
                    ActiveTab.CONVERT -> ConvertScreen(state = state, viewModel = viewModel)
                    ActiveTab.RATES -> RatesScreen(state = state, viewModel = viewModel)
                    ActiveTab.SAVED -> SavedScreen(state = state, viewModel = viewModel)
                }
            }
        }

        // Modal Country / Currency Picker Sheet
        val target = state.pickerTarget
        if (target != null) {
            val (title, selectedId) = when (target) {
                PickerTarget.FROM -> "Select Source Country" to state.fromCountry.id
                PickerTarget.TO -> "Select Target Country" to state.toCountry.id
                PickerTarget.RATES_BASE -> "Select Base Currency" to state.ratesBaseCountry.id
            }
            CurrencyPickerSheet(
                title = title,
                selectedCountryId = selectedId,
                onSelect = viewModel::onCountrySelected,
                onDismiss = viewModel::closePicker
            )
        }
    }
}
