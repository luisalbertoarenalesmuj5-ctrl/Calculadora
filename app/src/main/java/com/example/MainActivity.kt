package com.example

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val calcState by viewModel.calculatorState.collectAsStateWithLifecycle()
    val securityState by viewModel.securityState.collectAsStateWithLifecycle()
    val customizationState by viewModel.customizationState.collectAsStateWithLifecycle()
    val vaultUiState by viewModel.vaultUiState.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val view = LocalView.current
    val context = LocalContext.current
    var lastExcludeFromRecents by remember { mutableStateOf<Boolean?>(null) }

    // Block screenshots & task preview when inside Private Space without recreating surface mid-transition
    LaunchedEffect(isUnlocked, securityState.blockScreenshotsInVault) {
        val window = view.context.findActivity()?.window ?: return@LaunchedEffect
        val shouldBeSecure = isUnlocked && securityState.blockScreenshotsInVault
        val currentlySecure = (window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
        if (currentlySecure == shouldBeSecure) return@LaunchedEffect

        delay(220)
        if (shouldBeSecure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Apply or clear exclude-from-recents multitasking flag only when changed or enabled
    LaunchedEffect(securityState.hideFromRecents) {
        if (lastExcludeFromRecents == null && !securityState.hideFromRecents) {
            lastExcludeFromRecents = false
            return@LaunchedEffect
        }
        if (lastExcludeFromRecents == securityState.hideFromRecents) return@LaunchedEffect
        lastExcludeFromRecents = securityState.hideFromRecents

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        activityManager?.appTasks?.forEach { task ->
            try {
                task.setExcludeFromRecents(securityState.hideFromRecents)
            } catch (_: Exception) {
                // Ignore if task state cannot be updated
            }
        }
    }

    // Auto-lock back to normal calculator on background & refresh launcher visibility on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppWentToBackground()
                Lifecycle.Event.ON_RESUME -> {
                    if (viewModel.isVaultUnlocked.value) {
                        viewModel.refreshVaultAppsVisibility()
                    }
                }
                else -> Unit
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
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_CALCULATOR,
            enterTransition = { fadeIn(tween(180)) },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(150)) }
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
                    onRecoverPinWithPassword = viewModel::recoverPinWithBackupPassword,
                    onResetPinWithoutBackup = viewModel::resetPinByClearingVault
                )
            }

            composable(
                route = ROUTE_VAULT,
                enterTransition = { fadeIn(tween(180)) },
                exitTransition = { fadeOut(tween(150)) }
            ) {
                BackHandler {
                    viewModel.lockVault(emitNavigation = true)
                }

                VaultScreen(
                    uiState = vaultUiState,
                    securityState = securityState,
                    customizationState = customizationState,
                    snackbarHostState = snackbarHostState,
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
                    onSetAutoLockOnBackground = viewModel::setAutoLockOnBackground,
                    onSetHideFromRecents = viewModel::setHideFromRecents,
                    onSetBlockScreenshotsInVault = viewModel::setBlockScreenshotsInVault,
                    onSetPrivateLauncherEnabled = viewModel::setPrivateLauncherEnabled,
                    onOpenHomeLauncherSettings = viewModel::openHomeLauncherSettings,
                    onRefreshVisibility = viewModel::refreshVaultAppsVisibility,
                    onSelectFolder = viewModel::selectFolder,
                    onCreateFolder = viewModel::createFolder,
                    onRenameFolder = viewModel::renameFolder,
                    onDeleteFolder = viewModel::deleteFolder,
                    onAssignAppToFolder = viewModel::assignAppToFolder,
                    onToggleReorderMode = viewModel::toggleReorderMode,
                    onMoveApp = viewModel::moveVaultApp,
                    onPickGalleryWallpaper = viewModel::setGalleryWallpaper,
                    onClearGalleryWallpaper = viewModel::clearGalleryWallpaper,
                    onSelectPresetBackground = viewModel::selectPresetBackground,
                    onSelectAccentColor = viewModel::setDrawerAccentColor,
                    onSelectClockColor = viewModel::setDrawerClockColor,
                    onSelectSurfaceTint = viewModel::setDrawerSurfaceTint,
                    onSelectIconSize = viewModel::setIconSize,
                    onSelectIconShape = viewModel::setIconShape,
                    onSelectClockStyle = viewModel::setClockStyle,
                    onSaveCustomTheme = viewModel::saveCustomTheme,
                    onApplyCustomTheme = viewModel::applyCustomTheme,
                    onDeleteCustomTheme = viewModel::deleteCustomTheme,
                    isAppInstalled = viewModel::isAppInstalled,
                    onShowMessage = { msg ->
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = msg,
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                )
            }
        }

        if (!isUnlocked) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 48.dp)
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
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
