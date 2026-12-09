package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.device.InstalledAppInfo
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.local.CustomThemePreset
import com.example.data.local.DrawerClockStyle
import com.example.data.local.DrawerIconShape
import com.example.data.local.DrawerIconSize
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultCustomizationState
import com.example.data.local.VaultFolderEntity
import com.example.data.local.VaultSecurityState
import com.example.ui.VaultUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    uiState: VaultUiState,
    securityState: VaultSecurityState,
    customizationState: VaultCustomizationState,
    snackbarHostState: SnackbarHostState,
    onLockClick: () -> Unit,
    onVaultSearchChange: (String) -> Unit,
    onPickerSearchChange: (String) -> Unit,
    onToggleShowSystemApps: (Boolean) -> Unit,
    onRefreshInstalledApps: () -> Unit,
    onImportApp: (InstalledAppInfo) -> Unit,
    onRemoveApp: (String, String) -> Unit,
    onTogglePinApp: (VaultAppEntity) -> Unit,
    onLaunchApp: (VaultAppEntity) -> Unit,
    onOpenAppSystemDetails: (String) -> Unit,
    onEnsureIconLoaded: (String) -> Unit,
    onChangePin: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onUpdateBackupPassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onSetAutoLockOnBackground: (Boolean) -> Unit,
    onSetHideFromRecents: (Boolean) -> Unit,
    onSetBlockScreenshotsInVault: (Boolean) -> Unit,
    onSetPrivateLauncherEnabled: (Boolean) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onRefreshVisibility: () -> Unit,
    onSelectFolder: (String?) -> Unit = {},
    onCreateFolder: (String, String) -> Unit = { _, _ -> },
    onRenameFolder: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteFolder: (String) -> Unit = {},
    onAssignAppToFolder: (String, String?) -> Unit = { _, _ -> },
    onToggleReorderMode: () -> Unit = {},
    onMoveApp: (String, Int) -> Unit = { _, _ -> },
    onPickGalleryWallpaper: (Uri) -> Unit = {},
    onClearGalleryWallpaper: () -> Unit = {},
    onSelectPresetBackground: (String) -> Unit = {},
    onSelectAccentColor: (String) -> Unit = {},
    onSelectClockColor: (String) -> Unit = {},
    onSelectSurfaceTint: (String) -> Unit = {},
    onSelectIconSize: (DrawerIconSize) -> Unit = {},
    onSelectIconShape: (DrawerIconShape) -> Unit = {},
    onSelectClockStyle: (DrawerClockStyle) -> Unit = {},
    onSaveCustomTheme: (String) -> Unit = {},
    onApplyCustomTheme: (CustomThemePreset) -> Unit = {},
    onDeleteCustomTheme: (String) -> Unit = {},
    isAppInstalled: (String) -> Boolean = { true },
    onShowMessage: (String) -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAppPicker by rememberSaveable { mutableStateOf(false) }
    var showCustomizeSheet by rememberSaveable { mutableStateOf(false) }
    var showCreateFolderDialog by rememberSaveable { mutableStateOf(false) }
    var editingFolder by remember { mutableStateOf<VaultFolderEntity?>(null) }
    var hideAssistantApp by remember { mutableStateOf<VaultAppEntity?>(null) }
    var optionsApp by remember { mutableStateOf<VaultAppEntity?>(null) }
    val context = LocalContext.current

    val activeAccent = remember(customizationState.accentColorHex) {
        VaultDrawerPalettes.parseHexColor(customizationState.accentColorHex, CyberCyan)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (selectedTab == 0) Color.Black else ObsidianBlack)
    ) {
        val isExpandedLayout = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpandedLayout) {
                NavigationRail(
                    containerColor = Color(0xFF090B10),
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .border(1.dp, ObsidianBorder)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    VaultRailItems(
                        selectedTab = selectedTab,
                        accentColor = activeAccent,
                        onSelectTab = { selectedTab = it }
                    )
                }
            }

            Scaffold(
                containerColor = if (selectedTab == 0) Color.Black else ObsidianBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ObsidianElevated,
                            contentColor = TextPrimary,
                            actionColor = activeAccent
                        )
                    }
                },
                topBar = {
                    if (selectedTab != 0) {
                        VaultTopBar(onLockClick = onLockClick)
                    }
                },
                bottomBar = {
                    if (!isExpandedLayout) {
                        FloatingCapsuleBottomBar(
                            selectedTab = selectedTab,
                            accentColor = activeAccent,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 920.dp)
                    ) {
                        when (selectedTab) {
                            0 -> PrivateSpaceDrawerTab(
                                uiState = uiState,
                                customization = customizationState,
                                isWide = isExpandedLayout,
                                onLockClick = onLockClick,
                                onSearchChange = onVaultSearchChange,
                                onOpenPicker = {
                                    onRefreshInstalledApps()
                                    showAppPicker = true
                                },
                                onOpenCustomize = { showCustomizeSheet = true },
                                onOpenCreateFolder = { showCreateFolderDialog = true },
                                onEditFolder = { editingFolder = it },
                                onSelectFolder = onSelectFolder,
                                onToggleReorderMode = onToggleReorderMode,
                                onMoveApp = onMoveApp,
                                onLaunchApp = onLaunchApp,
                                onOpenAppOptions = { optionsApp = it },
                                onSetPrivateLauncherEnabled = onSetPrivateLauncherEnabled,
                                onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
                                onEnsureIconLoaded = onEnsureIconLoaded
                            )
                            1 -> CloudVaultTab(
                                localApps = uiState.vaultedApps,
                                privateLauncherStatus = uiState.privateLauncherStatus,
                                deviceProfile = uiState.deviceProfile,
                                isAppInstalled = isAppInstalled,
                                onShowMessage = onShowMessage,
                                onRefreshVisibility = onRefreshVisibility
                            )
                            2 -> CompatibilityTab(
                                deviceProfile = uiState.deviceProfile,
                                oemCatalog = uiState.oemCatalog
                            )
                            else -> SecurityTab(
                                securityState = securityState,
                                privateLauncherStatus = uiState.privateLauncherStatus,
                                onChangePin = onChangePin,
                                onUpdateBackupPassword = onUpdateBackupPassword,
                                onSetAutoLockOnBackground = onSetAutoLockOnBackground,
                                onSetHideFromRecents = onSetHideFromRecents,
                                onSetBlockScreenshotsInVault = onSetBlockScreenshotsInVault,
                                onSetPrivateLauncherEnabled = onSetPrivateLauncherEnabled,
                                onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
                                onLockNow = onLockClick
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAppPicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAppPicker = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary
        ) {
            AppPickerSheetContent(
                installedApps = uiState.installedApps,
                vaultedPackages = uiState.vaultedApps.map { it.packageName }.toSet(),
                isLoading = uiState.isLoadingInstalledApps,
                searchQuery = uiState.pickerSearchQuery,
                showSystemApps = uiState.showSystemAppsInPicker,
                appIcons = uiState.appIcons,
                onSearchChange = onPickerSearchChange,
                onToggleSystemApps = onToggleShowSystemApps,
                onRefresh = onRefreshInstalledApps,
                onImportApp = onImportApp,
                onRemoveApp = onRemoveApp,
                onEnsureIconLoaded = onEnsureIconLoaded,
                onClose = { showAppPicker = false }
            )
        }
    }

    if (showCustomizeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary
        ) {
            VaultCustomizationSheetContent(
                state = customizationState,
                onPickGalleryWallpaper = onPickGalleryWallpaper,
                onClearGalleryWallpaper = onClearGalleryWallpaper,
                onSelectPresetBackground = onSelectPresetBackground,
                onSelectAccentColor = onSelectAccentColor,
                onSelectClockColor = onSelectClockColor,
                onSelectSurfaceTint = onSelectSurfaceTint,
                onSelectIconSize = onSelectIconSize,
                onSelectIconShape = onSelectIconShape,
                onSelectClockStyle = onSelectClockStyle,
                onSaveCustomTheme = onSaveCustomTheme,
                onApplyCustomTheme = onApplyCustomTheme,
                onDeleteCustomTheme = onDeleteCustomTheme,
                onClose = { showCustomizeSheet = false }
            )
        }
    }

    optionsApp?.let { targetApp ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { optionsApp = null },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary
        ) {
            AppTileOptionsSheetContent(
                app = targetApp,
                icon = uiState.appIcons[targetApp.packageName],
                folders = uiState.folders,
                accentColor = activeAccent,
                isHiddenInPrivateLauncher = uiState.privateLauncherStatus.isDefaultHome,
                onLaunch = { onLaunchApp(targetApp) },
                onHideAssistant = { hideAssistantApp = targetApp },
                onTogglePin = { onTogglePinApp(targetApp) },
                onMoveUp = { onMoveApp(targetApp.packageName, -1) },
                onMoveDown = { onMoveApp(targetApp.packageName, +1) },
                onAssignFolder = { folderId -> onAssignAppToFolder(targetApp.packageName, folderId) },
                onSystemDetails = { onOpenAppSystemDetails(targetApp.packageName) },
                onRemove = { onRemoveApp(targetApp.packageName, targetApp.appName) },
                onClose = { optionsApp = null }
            )
        }
    }

    if (showCreateFolderDialog) {
        CreateOrEditFolderDialog(
            existingFolder = null,
            onConfirm = { name, hex -> onCreateFolder(name, hex) },
            onDismiss = { showCreateFolderDialog = false }
        )
    }

    editingFolder?.let { targetFolder ->
        CreateOrEditFolderDialog(
            existingFolder = targetFolder,
            onConfirm = { name, hex -> onRenameFolder(targetFolder.id, name, hex) },
            onDelete = { onDeleteFolder(targetFolder.id) },
            onDismiss = { editingFolder = null }
        )
    }

    hideAssistantApp?.let { targetApp ->
        OemHideAssistantDialog(
            app = targetApp,
            visibilityStatus = uiState.appVisibilityMap[targetApp.packageName],
            privateLauncherStatus = uiState.privateLauncherStatus,
            deviceProfile = uiState.deviceProfile,
            onEnablePrivateLauncher = { onSetPrivateLauncherEnabled(true) },
            onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
            onOpenOemHide = { OemCompatibilityAnalyzer.openOemNativeHideOrSecurity(context) },
            onOpenAppSystemDetails = { onOpenAppSystemDetails(targetApp.packageName) },
            onRefreshStatus = onRefreshVisibility,
            onDismiss = { hideAssistantApp = null }
        )
    }
}

@Composable
private fun VaultTopBar(onLockClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(ElectricBlue, RoyalPurple))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "Calculator Vault Pro",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Espacio Privado Local",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberCyan
                )
            }
        }

        Surface(
            onClick = onLockClick,
            shape = RoundedCornerShape(50),
            color = ObsidianSurfaceVariant,
            border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
            modifier = Modifier.testTag("lock_vault_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.cd_lock_vault),
                    tint = RoyalPurple,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Bloquear",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun FloatingCapsuleBottomBar(
    selectedTab: Int,
    accentColor: Color,
    onSelectTab: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0A0E18).copy(alpha = 0.96f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapsuleNavTabItem(
                    label = "Inicio",
                    selected = selectedTab == 0,
                    icon = if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_vault_space"),
                    onClick = { onSelectTab(0) }
                )
                CapsuleDivider()
                CapsuleNavTabItem(
                    label = "Base",
                    selected = selectedTab == 1,
                    icon = if (selectedTab == 1) Icons.Filled.CloudDone else Icons.Outlined.CloudDone,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_cloud_base"),
                    onClick = { onSelectTab(1) }
                )
                CapsuleDivider()
                CapsuleNavTabItem(
                    label = "Marcas",
                    selected = selectedTab == 2,
                    icon = Icons.Outlined.PhoneAndroid,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_compatibility"),
                    onClick = { onSelectTab(2) }
                )
                CapsuleDivider()
                CapsuleNavTabItem(
                    label = "Seguridad",
                    selected = selectedTab == 3,
                    icon = if (selectedTab == 3) Icons.Filled.Security else Icons.Outlined.Security,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_security"),
                    onClick = { onSelectTab(3) }
                )
            }
        }
    }
}

@Composable
private fun CapsuleDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(Color.White.copy(alpha = 0.08f))
    )
}

@Composable
private fun CapsuleNavTabItem(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) accentColor else TextSecondary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun VaultRailItems(
    selectedTab: Int,
    accentColor: Color,
    onSelectTab: (Int) -> Unit
) {
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = accentColor,
        selectedTextColor = accentColor,
        indicatorColor = accentColor.copy(alpha = 0.18f),
        unselectedIconColor = TextSecondary,
        unselectedTextColor = TextSecondary
    )
    NavigationRailItem(
        selected = selectedTab == 0,
        onClick = { onSelectTab(0) },
        icon = { Icon(if (selectedTab == 0) Icons.Filled.Apps else Icons.Outlined.Apps, contentDescription = "Espacio") },
        label = { Text("Espacio") },
        colors = railColors
    )
    NavigationRailItem(
        selected = selectedTab == 1,
        onClick = { onSelectTab(1) },
        icon = { Icon(if (selectedTab == 1) Icons.Filled.CloudDone else Icons.Outlined.CloudDone, contentDescription = "Base Segura") },
        label = { Text("Base") },
        colors = railColors
    )
    NavigationRailItem(
        selected = selectedTab == 2,
        onClick = { onSelectTab(2) },
        icon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = "Compatibilidad") },
        label = { Text("Marcas") },
        colors = railColors
    )
    NavigationRailItem(
        selected = selectedTab == 3,
        onClick = { onSelectTab(3) },
        icon = { Icon(if (selectedTab == 3) Icons.Filled.Security else Icons.Outlined.Security, contentDescription = "Seguridad") },
        label = { Text("Seguridad") },
        colors = railColors
    )
}
