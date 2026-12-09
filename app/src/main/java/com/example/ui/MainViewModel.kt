package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.device.DeviceRuntimeProfile
import com.example.data.device.InstalledAppInfo
import com.example.data.device.InstalledAppsRepository
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.device.OemCompatibilityEntry
import com.example.data.device.PrivateLauncherStatus
import com.example.data.local.CustomThemePreset
import com.example.data.local.DrawerClockStyle
import com.example.data.local.DrawerIconShape
import com.example.data.local.DrawerIconSize
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultCustomizationState
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultFolderEntity
import com.example.data.local.VaultPreferencesRepository
import com.example.data.local.VaultRepository
import com.example.data.local.VaultSecurityState
import com.example.domain.CalculationHistoryItem
import com.example.domain.CalculatorEngine
import com.example.domain.PinSecurityHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class PinSetupStage {
    NONE,
    ENTER_NEW_PIN,
    CONFIRM_PIN
}

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val lastEvaluatedExpression: String = "",
    val justEvaluated: Boolean = false,
    val errorMessage: String? = null,
    val history: List<CalculationHistoryItem> = emptyList(),
    val pinSetupStage: PinSetupStage = PinSetupStage.NONE,
    val pendingPinCandidate: String? = null,
    val inlineNotice: String? = null
)

data class VaultUiState(
    val vaultedApps: List<VaultAppEntity> = emptyList(),
    val folders: List<VaultFolderEntity> = emptyList(),
    val selectedFolderId: String? = null,
    val isReorderMode: Boolean = false,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingInstalledApps: Boolean = false,
    val showSystemAppsInPicker: Boolean = false,
    val vaultSearchQuery: String = "",
    val pickerSearchQuery: String = "",
    val appIcons: Map<String, ImageBitmap> = emptyMap(),
    val appVisibilityMap: Map<String, InstalledAppsRepository.AppVisibilityStatus> = emptyMap(),
    val privateLauncherStatus: PrivateLauncherStatus = PrivateLauncherStatus(),
    val deviceProfile: DeviceRuntimeProfile = OemCompatibilityAnalyzer.analyzeCurrentDevice(),
    val oemCatalog: List<OemCompatibilityEntry> = OemCompatibilityAnalyzer.supportedOemCatalog
)

sealed interface UiEvent {
    data object UnlockVault : UiEvent
    data object LockToCalculator : UiEvent
    data class ShowMessage(val message: String) : UiEvent
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = VaultDatabase.getInstance(application)
    private val vaultRepository = VaultRepository(database.vaultAppDao(), database.vaultFolderDao())
    private val preferencesRepository = VaultPreferencesRepository(application)
    private val installedAppsRepository = InstalledAppsRepository(application)

    private val _calculatorState = MutableStateFlow(CalculatorUiState())
    val calculatorState: StateFlow<CalculatorUiState> = _calculatorState.asStateFlow()

    val securityState: StateFlow<VaultSecurityState> = preferencesRepository.securityState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VaultSecurityState()
        )

    val customizationState: StateFlow<VaultCustomizationState> = preferencesRepository.customizationState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VaultCustomizationState()
        )

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val cachedDeviceProfile: DeviceRuntimeProfile = OemCompatibilityAnalyzer.analyzeCurrentDevice()
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isLoadingInstalled = MutableStateFlow(false)
    private val _showSystemApps = MutableStateFlow(false)
    private val _vaultSearchQuery = MutableStateFlow("")
    private val _pickerSearchQuery = MutableStateFlow("")
    private val _selectedFolderId = MutableStateFlow<String?>(null)
    private val _isReorderMode = MutableStateFlow(false)
    private val _appIcons = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())
    private val _appVisibilityMap = MutableStateFlow<Map<String, InstalledAppsRepository.AppVisibilityStatus>>(emptyMap())
    private val _privateLauncherStatus = MutableStateFlow(installedAppsRepository.getPrivateLauncherStatus())

    private val folderAndModeFlow = combine(
        vaultRepository.vaultFolders,
        _selectedFolderId,
        _isReorderMode
    ) { folders, selectedFolder, reorder ->
        Triple(folders, selectedFolder, reorder)
    }

    val vaultUiState: StateFlow<VaultUiState> = combine(
        vaultRepository.vaultApps,
        folderAndModeFlow,
        _installedApps,
        _isLoadingInstalled,
        _showSystemApps,
        _vaultSearchQuery,
        _pickerSearchQuery,
        _appIcons,
        _appVisibilityMap,
        _privateLauncherStatus
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val vaulted = values[0] as List<VaultAppEntity>
        @Suppress("UNCHECKED_CAST")
        val folderTuple = values[1] as Triple<List<VaultFolderEntity>, String?, Boolean>
        @Suppress("UNCHECKED_CAST")
        val installed = values[2] as List<InstalledAppInfo>
        val loading = values[3] as Boolean
        val showSystem = values[4] as Boolean
        val vaultQuery = values[5] as String
        val pickerQuery = values[6] as String
        @Suppress("UNCHECKED_CAST")
        val icons = values[7] as Map<String, ImageBitmap>
        @Suppress("UNCHECKED_CAST")
        val visibilityMap = values[8] as Map<String, InstalledAppsRepository.AppVisibilityStatus>
        val launcherStatus = values[9] as PrivateLauncherStatus

        VaultUiState(
            vaultedApps = vaulted,
            folders = folderTuple.first,
            selectedFolderId = folderTuple.second,
            isReorderMode = folderTuple.third,
            installedApps = installed,
            isLoadingInstalledApps = loading,
            showSystemAppsInPicker = showSystem,
            vaultSearchQuery = vaultQuery,
            pickerSearchQuery = pickerQuery,
            appIcons = icons,
            appVisibilityMap = visibilityMap,
            privateLauncherStatus = launcherStatus,
            deviceProfile = cachedDeviceProfile,
            oemCatalog = OemCompatibilityAnalyzer.supportedOemCatalog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VaultUiState()
    )

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        refreshInstalledApps()
    }

    // region Calculator Actions

    fun onCalculatorDigit(digit: String) {
        _calculatorState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit != ".") digit else base + digit
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorOperator(op: String) {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                if (op == "-") {
                    return@update updatePreview(state.copy(expression = "-", justEvaluated = false, errorMessage = null))
                }
                return@update state
            }
            val operators = setOf('+', '-', '×', '÷')
            val lastChar = current.last()
            val next = if (lastChar in operators) {
                current.dropLast(1) + op
            } else {
                current + op
            }
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorDecimal() {
        _calculatorState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            val lastNumberSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastNumberSegment.contains('.')) {
                return@update state
            }
            val prefix = if (base.isEmpty() || base.last() in setOf('+', '-', '×', '÷', '(')) "0." else "."
            updatePreview(state.copy(expression = base + prefix, justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorPercent() {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty() || current.last() in setOf('+', '-', '×', '÷', '(')) {
                return@update state
            }
            updatePreview(state.copy(expression = "$current%", justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorParenthesis() {
        _calculatorState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val lastChar = base.lastOrNull()
            val nextChar = if (
                openCount > closeCount &&
                lastChar != null &&
                (lastChar.isDigit() || lastChar == ')' || lastChar == '%')
            ) {
                ")"
            } else if (lastChar != null && (lastChar.isDigit() || lastChar == ')' || lastChar == '%')) {
                "×("
            } else {
                "("
            }
            updatePreview(state.copy(expression = base + nextChar, justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorToggleSign() {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update state.copy(expression = "-")
            }
            val next = if (current.startsWith("-(") && current.endsWith(")")) {
                current.drop(2).dropLast(1)
            } else if (current.all { it.isDigit() || it == '.' }) {
                "-$current"
            } else if (current.startsWith("-") && current.drop(1).all { it.isDigit() || it == '.' }) {
                current.drop(1)
            } else {
                "-($current)"
            }
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onCalculatorBackspace() {
        _calculatorState.update { state ->
            if (state.justEvaluated) {
                return@update state.copy(expression = "", previewResult = "", justEvaluated = false, errorMessage = null)
            }
            val next = if (state.expression.isNotEmpty()) state.expression.dropLast(1) else ""
            updatePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun onCalculatorClear() {
        _calculatorState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                lastEvaluatedExpression = "",
                justEvaluated = false,
                errorMessage = null,
                pinSetupStage = PinSetupStage.NONE,
                pendingPinCandidate = null,
                inlineNotice = null
            )
        }
    }

    fun onEqualsLongClick() {
        viewModelScope.launch {
            val sec = preferencesRepository.securityState.first()
            if (!sec.isPinConfigured) {
                _calculatorState.update { state ->
                    state.copy(
                        expression = "",
                        previewResult = "",
                        justEvaluated = false,
                        errorMessage = null,
                        pinSetupStage = PinSetupStage.ENTER_NEW_PIN,
                        pendingPinCandidate = null,
                        inlineNotice = "Nuevo PIN (4–8 dígitos) y pulsa ="
                    )
                }
            }
        }
    }

    fun onHistoryItemSelected(item: CalculationHistoryItem) {
        _calculatorState.update { state ->
            updatePreview(
                state.copy(
                    expression = item.result,
                    lastEvaluatedExpression = item.expression,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun clearHistory() {
        _calculatorState.update { it.copy(history = emptyList()) }
    }

    fun onCalculatorEquals() {
        val currentState = _calculatorState.value
        val currentExpr = currentState.expression.trim()
        if (currentExpr.isEmpty()) return

        viewModelScope.launch {
            val sec = preferencesRepository.securityState.first()

            // Inline first-time PIN setup directly inside the calculator keypad
            if (!sec.isPinConfigured) {
                if (currentState.pinSetupStage == PinSetupStage.CONFIRM_PIN) {
                    if (currentExpr == currentState.pendingPinCandidate) {
                        preferencesRepository.saveNewPin(currentExpr)
                        _calculatorState.update {
                            it.copy(
                                expression = "",
                                previewResult = "",
                                lastEvaluatedExpression = "",
                                justEvaluated = false,
                                errorMessage = null,
                                pinSetupStage = PinSetupStage.NONE,
                                pendingPinCandidate = null,
                                inlineNotice = null
                            )
                        }
                        _isVaultUnlocked.value = true
                        refreshInstalledApps()
                        _events.emit(UiEvent.UnlockVault)
                    } else {
                        _calculatorState.update {
                            it.copy(
                                expression = "",
                                previewResult = "",
                                justEvaluated = false,
                                errorMessage = null,
                                pinSetupStage = PinSetupStage.NONE,
                                pendingPinCandidate = null,
                                inlineNotice = "PIN distinto · Escríbelo de nuevo y pulsa ="
                            )
                        }
                    }
                    return@launch
                }

                if (currentState.pinSetupStage == PinSetupStage.ENTER_NEW_PIN || PinSecurityHelper.isValidPinFormat(currentExpr)) {
                    if (!PinSecurityHelper.isValidPinFormat(currentExpr)) {
                        _calculatorState.update {
                            it.copy(inlineNotice = "El PIN debe tener entre 4 y 8 dígitos")
                        }
                        return@launch
                    }
                    _calculatorState.update {
                        it.copy(
                            expression = "",
                            previewResult = "",
                            lastEvaluatedExpression = "",
                            justEvaluated = false,
                            errorMessage = null,
                            pinSetupStage = PinSetupStage.CONFIRM_PIN,
                            pendingPinCandidate = currentExpr,
                            inlineNotice = "Repite tu PIN y pulsa = para confirmar"
                        )
                    }
                    return@launch
                }
            }

            // Check PIN unlock when PIN is already configured
            if (sec.isPinConfigured && PinSecurityHelper.isValidPinFormat(currentExpr)) {
                val unlocked = preferencesRepository.verifyPin(currentExpr)
                if (unlocked) {
                    _calculatorState.update {
                        it.copy(
                            expression = "",
                            previewResult = "",
                            lastEvaluatedExpression = "",
                            justEvaluated = false,
                            errorMessage = null,
                            inlineNotice = null
                        )
                    }
                    _isVaultUnlocked.value = true
                    refreshInstalledApps()
                    _events.emit(UiEvent.UnlockVault)
                    return@launch
                }
            }

            // Standard calculation evaluation
            val evalResult = CalculatorEngine.evaluate(currentExpr)
            evalResult.fold(
                onSuccess = { formatted ->
                    _calculatorState.update { state ->
                        val newHistory = if (currentExpr != formatted) {
                            (listOf(CalculationHistoryItem(currentExpr, formatted)) + state.history).take(25)
                        } else {
                            state.history
                        }
                        state.copy(
                            expression = formatted,
                            previewResult = "",
                            lastEvaluatedExpression = currentExpr,
                            justEvaluated = true,
                            errorMessage = null,
                            history = newHistory
                        )
                    }
                },
                onFailure = { error ->
                    _calculatorState.update { state ->
                        state.copy(
                            errorMessage = error.message ?: "Error de cálculo",
                            previewResult = ""
                        )
                    }
                }
            )
        }
    }

    private fun updatePreview(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isBlank() || expr.all { it.isDigit() || it == '.' }) {
            return state.copy(previewResult = "")
        }
        val eval = CalculatorEngine.evaluate(expr)
        val preview = eval.getOrNull()?.takeIf { it != expr } ?: ""
        return state.copy(previewResult = preview)
    }

    // endregion

    // region PIN & Security Management

    fun setupInitialPin(pin: String, backupPassword: String?, onResult: (Boolean, String?) -> Unit) {
        if (!PinSecurityHelper.isValidPinFormat(pin)) {
            onResult(false, "El PIN debe tener entre 4 y 8 dígitos numéricos.")
            return
        }
        if (!backupPassword.isNullOrBlank() && !PinSecurityHelper.isValidBackupPassword(backupPassword)) {
            onResult(false, "La contraseña de respaldo debe tener al menos 4 caracteres.")
            return
        }

        viewModelScope.launch {
            preferencesRepository.saveNewPin(pin)
            if (!backupPassword.isNullOrBlank()) {
                preferencesRepository.saveBackupPassword(backupPassword)
            }
            onResult(true, null)
            _events.emit(UiEvent.ShowMessage("PIN privado guardado localmente. Escribe tu PIN y pulsa = para abrir el Espacio Privado."))
        }
    }

    fun dismissIntroWithoutPin() {
        viewModelScope.launch {
            preferencesRepository.markIntroSeen()
        }
    }

    fun changePin(currentPin: String, newPin: String, confirmPin: String, onResult: (Boolean, String) -> Unit) {
        if (newPin != confirmPin) {
            onResult(false, "Los nuevos PIN no coinciden.")
            return
        }
        if (!PinSecurityHelper.isValidPinFormat(newPin)) {
            onResult(false, "El nuevo PIN debe tener entre 4 y 8 dígitos.")
            return
        }

        viewModelScope.launch {
            val valid = preferencesRepository.verifyPin(currentPin)
            if (!valid) {
                onResult(false, "El PIN actual es incorrecto.")
                return@launch
            }
            preferencesRepository.saveNewPin(newPin)
            onResult(true, "PIN actualizado correctamente.")
        }
    }

    fun updateBackupPassword(newPassword: String, confirmPassword: String, onResult: (Boolean, String) -> Unit) {
        if (newPassword != confirmPassword) {
            onResult(false, "Las contraseñas no coinciden.")
            return
        }
        if (!PinSecurityHelper.isValidBackupPassword(newPassword)) {
            onResult(false, "La contraseña debe tener al menos 4 caracteres.")
            return
        }

        viewModelScope.launch {
            preferencesRepository.saveBackupPassword(newPassword)
            onResult(true, "Contraseña de protección guardada localmente.")
        }
    }

    fun recoverPinWithBackupPassword(backupPassword: String, newPin: String, onResult: (Boolean, String) -> Unit) {
        if (!PinSecurityHelper.isValidPinFormat(newPin)) {
            onResult(false, "El nuevo PIN debe tener entre 4 y 8 dígitos.")
            return
        }
        viewModelScope.launch {
            val valid = preferencesRepository.verifyBackupPassword(backupPassword)
            if (!valid) {
                onResult(false, "Contraseña de respaldo incorrecta.")
                return@launch
            }
            preferencesRepository.saveNewPin(newPin)
            onResult(true, "PIN restablecido correctamente. Ya puedes usarlo con =.")
        }
    }

    fun resetPinByClearingVault() {
        viewModelScope.launch {
            preferencesRepository.clearPinAndBackup()
            _isVaultUnlocked.value = false
            _calculatorState.update {
                it.copy(
                    expression = "",
                    previewResult = "",
                    inlineNotice = "Escribe tu nuevo PIN (4–8 dígitos) y pulsa ="
                )
            }
            _events.emit(UiEvent.ShowMessage("PIN restablecido. Escribe un nuevo PIN de 4–8 dígitos y pulsa =."))
        }
    }

    fun setAutoLockOnBackground(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoLockOnBackground(enabled)
        }
    }

    fun setHideFromRecents(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHideFromRecents(enabled)
        }
    }

    fun setBlockScreenshotsInVault(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setBlockScreenshotsInVault(enabled)
        }
    }

    fun lockVault(emitNavigation: Boolean = true) {
        if (!_isVaultUnlocked.value) return
        _isVaultUnlocked.value = false
        _vaultSearchQuery.value = ""
        if (emitNavigation) {
            viewModelScope.launch {
                _events.emit(UiEvent.LockToCalculator)
            }
        }
    }

    fun onAppWentToBackground() {
        if (securityState.value.autoLockOnBackground && _isVaultUnlocked.value) {
            lockVault(emitNavigation = true)
        }
    }

    // endregion

    // region Vault & Installed Apps Management

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingInstalled.value = true
            val apps = installedAppsRepository.loadCompatibleInstalledApps()
            _installedApps.value = apps
            _isLoadingInstalled.value = false
            refreshVaultAppsVisibility()
        }
    }

    fun refreshVaultAppsVisibility() {
        viewModelScope.launch {
            val vaulted = vaultRepository.vaultApps.first()
            val updatedMap = vaulted.associate { app ->
                app.packageName to installedAppsRepository.checkLauncherVisibility(app.packageName)
            }
            _appVisibilityMap.value = updatedMap
            _privateLauncherStatus.value = installedAppsRepository.getPrivateLauncherStatus()
        }
    }

    fun setPrivateLauncherEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val wasDefault = installedAppsRepository.isDefaultHomeLauncher()
            val updated = installedAppsRepository.setPrivateLauncherComponentEnabled(enabled)
            _privateLauncherStatus.value = installedAppsRepository.getPrivateLauncherStatus()
            if (!updated) {
                _events.emit(UiEvent.ShowMessage("No se pudo cambiar el estado del Lanzador Privado en este dispositivo."))
                return@launch
            }
            if (enabled) {
                installedAppsRepository.openHomeLauncherChooser()
                _events.emit(UiEvent.ShowMessage("Selecciona 'Calculadora Inicio' como pantalla principal para ocultar tus apps del cajón."))
            } else {
                if (wasDefault) {
                    installedAppsRepository.openHomeLauncherChooser()
                }
                _events.emit(UiEvent.ShowMessage("Modo Lanzador Privado desactivado."))
            }
        }
    }

    fun openHomeLauncherSettings() {
        if (!installedAppsRepository.isPrivateLauncherComponentEnabled()) {
            installedAppsRepository.setPrivateLauncherComponentEnabled(true)
        }
        _privateLauncherStatus.value = installedAppsRepository.getPrivateLauncherStatus()
        val opened = installedAppsRepository.openHomeLauncherChooser()
        if (!opened) {
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Abre Ajustes > Aplicaciones > App de inicio para seleccionar 'Calculadora Inicio'."))
            }
        }
    }

    fun ensureAppIconLoaded(packageName: String) {
        if (_appIcons.value.containsKey(packageName)) return
        viewModelScope.launch {
            val icon = installedAppsRepository.loadAppIcon(packageName)
            if (icon != null) {
                _appIcons.update { current -> current + (packageName to icon) }
            }
        }
    }

    fun updateVaultSearchQuery(query: String) {
        _vaultSearchQuery.value = query
    }

    fun updatePickerSearchQuery(query: String) {
        _pickerSearchQuery.value = query
    }

    fun setShowSystemAppsInPicker(show: Boolean) {
        _showSystemApps.value = show
    }

    fun importAppToVault(appInfo: InstalledAppInfo) {
        viewModelScope.launch {
            val activeFolder = _selectedFolderId.value?.takeIf { it != FOLDER_FILTER_PINNED }
            val entity = VaultAppEntity(
                packageName = appInfo.packageName,
                appName = appInfo.label,
                categoryLabel = appInfo.categoryLabel,
                folderId = activeFolder
            )
            vaultRepository.importApp(entity)
            ensureAppIconLoaded(appInfo.packageName)
            _appVisibilityMap.update { current ->
                current + (appInfo.packageName to installedAppsRepository.checkLauncherVisibility(appInfo.packageName))
            }
            val launcherStatus = installedAppsRepository.getPrivateLauncherStatus()
            _privateLauncherStatus.value = launcherStatus
            val msg = if (launcherStatus.isDefaultHome) {
                "${appInfo.label} oculta del Lanzador Privado y protegida con PIN."
            } else {
                "${appInfo.label} añadida al Espacio Privado."
            }
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun removeAppFromVault(packageName: String, appName: String) {
        viewModelScope.launch {
            vaultRepository.removeApp(packageName)
            _events.emit(UiEvent.ShowMessage("$appName quitada del Espacio Privado. No se ha eliminado del dispositivo."))
        }
    }

    fun togglePinVaultApp(app: VaultAppEntity) {
        viewModelScope.launch {
            vaultRepository.setPinned(app.packageName, !app.isPinned)
        }
    }

    fun launchVaultApp(app: VaultAppEntity) {
        viewModelScope.launch {
            val launched = installedAppsRepository.launchApp(app.packageName)
            if (launched) {
                vaultRepository.recordLaunch(app.packageName)
            } else {
                _events.emit(UiEvent.ShowMessage("No se pudo abrir ${app.appName}. Verifica que siga instalada en el sistema."))
            }
        }
    }

    fun openAppSystemDetails(packageName: String) {
        val opened = installedAppsRepository.openAppSystemDetails(packageName)
        if (!opened) {
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("No se pudo abrir la pantalla de información del sistema."))
            }
        }
    }

    fun isAppInstalled(packageName: String): Boolean =
        installedAppsRepository.isAppStillInstalled(packageName)

    // endregion

    // region Folders & App Ordering

    fun selectFolder(folderId: String?) {
        _selectedFolderId.value = folderId
    }

    fun toggleReorderMode() {
        _isReorderMode.update { !it }
    }

    fun setReorderMode(enabled: Boolean) {
        _isReorderMode.value = enabled
    }

    fun createFolder(name: String, accentHex: String = "#38BDF8") {
        viewModelScope.launch {
            val created = vaultRepository.createFolder(name, accentHex)
            if (created != null) {
                _selectedFolderId.value = created.id
                _events.emit(UiEvent.ShowMessage("Carpeta '${created.name}' creada."))
            }
        }
    }

    fun renameFolder(folderId: String, newName: String, accentHex: String) {
        viewModelScope.launch {
            vaultRepository.renameFolder(folderId, newName, accentHex)
            _events.emit(UiEvent.ShowMessage("Carpeta actualizada."))
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            vaultRepository.deleteFolder(folderId)
            if (_selectedFolderId.value == folderId) {
                _selectedFolderId.value = null
            }
            _events.emit(UiEvent.ShowMessage("Carpeta eliminada. Las apps siguen protegidas en Todas."))
        }
    }

    fun assignAppToFolder(packageName: String, folderId: String?) {
        viewModelScope.launch {
            vaultRepository.assignAppToFolder(packageName, folderId)
            val msg = if (folderId == null) {
                "App movida fuera de la carpeta."
            } else {
                val folderName = vaultUiState.value.folders.firstOrNull { it.id == folderId }?.name ?: "carpeta"
                "App movida a '$folderName'."
            }
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun moveVaultApp(packageName: String, delta: Int) {
        viewModelScope.launch {
            vaultRepository.moveAppOrder(
                packageName = packageName,
                delta = delta,
                visibleList = vaultUiState.value.vaultedApps
            )
        }
    }

    // endregion

    // region Drawer Personalization & Custom Themes

    fun setGalleryWallpaper(uri: Uri) {
        viewModelScope.launch {
            val appContext = getApplication<Application>()
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val destFile = File(appContext.filesDir, "vault_drawer_wallpaper.jpg")
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@runCatching null
                    destFile.absolutePath
                }.getOrNull()
            }

            if (savedPath != null) {
                preferencesRepository.setGalleryWallpaper(savedPath)
                _events.emit(UiEvent.ShowMessage("Fondo de galería aplicado al Espacio Privado."))
            } else {
                _events.emit(UiEvent.ShowMessage("No se pudo cargar la imagen seleccionada."))
            }
        }
    }

    fun clearGalleryWallpaper() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    File(getApplication<Application>().filesDir, "vault_drawer_wallpaper.jpg").delete()
                }
            }
            preferencesRepository.clearGalleryWallpaper()
            _events.emit(UiEvent.ShowMessage("Fondo negro AMOLED restaurado."))
        }
    }

    fun selectPresetBackground(presetId: String) {
        viewModelScope.launch {
            preferencesRepository.selectPresetBackground(presetId)
        }
    }

    fun setDrawerAccentColor(hex: String) {
        viewModelScope.launch {
            preferencesRepository.setDrawerColors(accentColorHex = hex)
        }
    }

    fun setDrawerClockColor(hex: String) {
        viewModelScope.launch {
            preferencesRepository.setDrawerColors(clockColorHex = hex)
        }
    }

    fun setDrawerSurfaceTint(hex: String) {
        viewModelScope.launch {
            preferencesRepository.setDrawerColors(surfaceTintHex = hex)
        }
    }

    fun setIconSize(option: DrawerIconSize) {
        viewModelScope.launch {
            preferencesRepository.setIconSize(option)
        }
    }

    fun setIconShape(option: DrawerIconShape) {
        viewModelScope.launch {
            preferencesRepository.setIconShape(option)
        }
    }

    fun setClockStyle(option: DrawerClockStyle) {
        viewModelScope.launch {
            preferencesRepository.setClockStyle(option)
        }
    }

    fun saveCustomTheme(name: String) {
        viewModelScope.launch {
            val saved = preferencesRepository.saveCustomTheme(name, customizationState.value)
            if (saved != null) {
                _events.emit(UiEvent.ShowMessage("Tema '${saved.name}' guardado."))
            }
        }
    }

    fun applyCustomTheme(preset: CustomThemePreset) {
        viewModelScope.launch {
            preferencesRepository.applyCustomTheme(preset)
            _events.emit(UiEvent.ShowMessage("Tema '${preset.name}' aplicado."))
        }
    }

    fun deleteCustomTheme(themeId: String) {
        viewModelScope.launch {
            preferencesRepository.deleteCustomTheme(themeId)
        }
    }

    companion object {
        const val FOLDER_FILTER_PINNED = "__PINNED__"
    }

    // endregion
}
