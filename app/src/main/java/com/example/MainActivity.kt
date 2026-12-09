package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.CalculatorVaultTheme
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextPrimary

const val ROUTE_CALCULATOR = "calculator"
const val ROUTE_VAULT = "vault"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorVaultTheme {
                CalculatorVaultApp()
            }
        }
    }
}

@Composable
fun CalculatorVaultApp(
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val calcState by viewModel.calculatorState.collectAsStateWithLifecycle()
    val securityState by viewModel.securityState.collectAsStateWithLifecycle()
    val vaultUiState by viewModel.vaultUiState.collectAsStateWithLifecycle()

    // Auto-lock back to normal calculator when app moves to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppWentToBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.UnlockVault -> {
                    navController.navigate(ROUTE_VAULT) {
                        launchSingleTop = true
                    }
                }
                is UiEvent.LockToCalculator -> {
                    navController.popBackStack(ROUTE_CALCULATOR, inclusive = false)
                }
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_CALCULATOR,
            enterTransition = { fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)) },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(200)) }
        ) {
            composable(ROUTE_CALCULATOR) {
                CalculatorScreen(
                    uiState = calcState,
                    securityState = securityState,
                    onDigitClick = viewModel::onCalculatorDigit,
                    onOperatorClick = viewModel::onCalculatorOperator,
                    onDecimalClick = viewModel::onCalculatorDecimal,
                    onPercentClick = viewModel::onCalculatorPercent,
                    onParenthesisClick = viewModel::onCalculatorParenthesis,
                    onToggleSignClick = viewModel::onCalculatorToggleSign,
                    onBackspaceClick = viewModel::onCalculatorBackspace,
                    onClearClick = viewModel::onCalculatorClear,
                    onEqualsClick = viewModel::onCalculatorEquals,
                    onEqualsLongClick = viewModel::onEqualsLongClick,
                    onHistoryItemSelected = viewModel::onHistoryItemSelected,
                    onClearHistory = viewModel::clearHistory,
                    onRecoverPinWithPassword = viewModel::recoverPinWithBackupPassword
                )
            }

            composable(
                route = ROUTE_VAULT,
                enterTransition = {
                    fadeIn(tween(260)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(280))
                },
                exitTransition = {
                    fadeOut(tween(200)) + slideOutVertically(targetOffsetY = { it / 12 }, animationSpec = tween(220))
                }
            ) {
                BackHandler {
                    viewModel.lockVault(emitNavigation = true)
                }

                VaultScreen(
                    uiState = vaultUiState,
                    securityState = securityState,
                    onLockClick = { viewModel.lockVault(emitNavigation = true) },
                    onVaultSearchChange = viewModel::updateVaultSearchQuery,
                    onPickerSearchChange = viewModel::updatePickerSearchQuery,
                    onToggleShowSystemApps = viewModel::setShowSystemAppsInPicker,
                    onRefreshInstalledApps = viewModel::refreshInstalledApps,
                    onImportApp = viewModel::importAppToVault,
                    onRemoveApp = viewModel::removeAppFromVault,
                    onTogglePinApp = viewModel::togglePinVaultApp,
                    onLaunchApp = viewModel::launchVaultApp,
                    onOpenAppSystemDetails = viewModel::openAppSystemDetails,
                    onEnsureIconLoaded = viewModel::ensureAppIconLoaded,
                    onChangePin = viewModel::changePin,
                    onUpdateBackupPassword = viewModel::updateBackupPassword,
                    onSetAutoLockOnBackground = viewModel::setAutoLockOnBackground
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ObsidianElevated,
                contentColor = TextPrimary,
                actionColor = CyberCyan
            )
        }
    }
}
