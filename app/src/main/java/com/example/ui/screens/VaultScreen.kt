package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.device.DeviceCompatibilityStatus
import com.example.data.device.InstalledAppInfo
import com.example.data.device.InstalledAppsRepository.AppVisibilityStatus
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultSecurityState
import com.example.ui.VaultUiState
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    uiState: VaultUiState,
    securityState: VaultSecurityState,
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
    onRefreshVisibility: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAppPicker by rememberSaveable { mutableStateOf(false) }
    var hideAssistantApp by remember { mutableStateOf<VaultAppEntity?>(null) }
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val isExpandedLayout = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpandedLayout) {
                NavigationRail(
                    containerColor = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .border(1.dp, ObsidianBorder)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    VaultRailItems(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it }
                    )
                }
            }

            Scaffold(
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ObsidianElevated,
                            contentColor = TextPrimary,
                            actionColor = CyberCyan
                        )
                    }
                },
                topBar = {
                    VaultTopBar(
                        onLockClick = onLockClick
                    )
                },
                bottomBar = {
                    if (!isExpandedLayout) {
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = ObsidianBorder,
                                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            )
                        ) {
                            VaultBottomBarItems(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it }
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (selectedTab == 0) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                onRefreshInstalledApps()
                                showAppPicker = true
                            },
                            containerColor = ElectricBlue,
                            contentColor = Color.White,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_import_apps)
                                )
                            },
                            text = { Text("Importar apps") },
                            modifier = Modifier.testTag("vault_import_fab")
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
                            .widthIn(max = 900.dp)
                    ) {
                        when (selectedTab) {
                            0 -> PrivateSpaceAppsTab(
                                uiState = uiState,
                                isWide = isExpandedLayout,
                                onSearchChange = onVaultSearchChange,
                                onOpenPicker = {
                                    onRefreshInstalledApps()
                                    showAppPicker = true
                                },
                                onLaunchApp = onLaunchApp,
                                onTogglePinApp = onTogglePinApp,
                                onRemoveApp = onRemoveApp,
                                onOpenAppSystemDetails = onOpenAppSystemDetails,
                                onOpenHideAssistant = { hideAssistantApp = it },
                                onRefreshVisibility = onRefreshVisibility,
                                onEnsureIconLoaded = onEnsureIconLoaded
                            )
                            1 -> CompatibilityTab(
                                deviceProfile = uiState.deviceProfile,
                                oemCatalog = uiState.oemCatalog
                            )
                            else -> SecurityTab(
                                securityState = securityState,
                                onChangePin = onChangePin,
                                onUpdateBackupPassword = onUpdateBackupPassword,
                                onSetAutoLockOnBackground = onSetAutoLockOnBackground,
                                onSetHideFromRecents = onSetHideFromRecents,
                                onSetBlockScreenshotsInVault = onSetBlockScreenshotsInVault,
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

    hideAssistantApp?.let { targetApp ->
        OemHideAssistantDialog(
            app = targetApp,
            visibilityStatus = uiState.appVisibilityMap[targetApp.packageName],
            deviceProfile = uiState.deviceProfile,
            onOpenOemHide = {
                OemCompatibilityAnalyzer.openOemNativeHideOrSecurity(context)
            },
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
            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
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
private fun androidx.compose.foundation.layout.RowScope.VaultBottomBarItems(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = CyberCyan,
        selectedTextColor = CyberCyan,
        indicatorColor = ElectricBlue.copy(alpha = 0.2f),
        unselectedIconColor = TextSecondary,
        unselectedTextColor = TextSecondary
    )
    NavigationBarItem(
        selected = selectedTab == 0,
        onClick = { onSelectTab(0) },
        icon = {
            Icon(
                if (selectedTab == 0) Icons.Filled.Apps else Icons.Outlined.Apps,
                contentDescription = "Espacio"
            )
        },
        label = { Text("Espacio") },
        colors = navColors,
        modifier = Modifier.testTag("tab_vault_space")
    )
    NavigationBarItem(
        selected = selectedTab == 1,
        onClick = { onSelectTab(1) },
        icon = {
            Icon(
                Icons.Outlined.PhoneAndroid,
                contentDescription = "Compatibilidad"
            )
        },
        label = { Text("Compatibilidad") },
        colors = navColors,
        modifier = Modifier.testTag("tab_compatibility")
    )
    NavigationBarItem(
        selected = selectedTab == 2,
        onClick = { onSelectTab(2) },
        icon = {
            Icon(
                if (selectedTab == 2) Icons.Filled.Security else Icons.Outlined.Security,
                contentDescription = "Seguridad"
            )
        },
        label = { Text("Seguridad") },
        colors = navColors,
        modifier = Modifier.testTag("tab_security")
    )
}

@Composable
private fun VaultRailItems(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = CyberCyan,
        selectedTextColor = CyberCyan,
        indicatorColor = ElectricBlue.copy(alpha = 0.2f),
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
        icon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = "Compatibilidad") },
        label = { Text("Marcas") },
        colors = railColors
    )
    NavigationRailItem(
        selected = selectedTab == 2,
        onClick = { onSelectTab(2) },
        icon = { Icon(if (selectedTab == 2) Icons.Filled.Security else Icons.Outlined.Security, contentDescription = "Seguridad") },
        label = { Text("Seguridad") },
        colors = railColors
    )
}

@Composable
private fun PrivateSpaceAppsTab(
    uiState: VaultUiState,
    isWide: Boolean,
    onSearchChange: (String) -> Unit,
    onOpenPicker: () -> Unit,
    onLaunchApp: (VaultAppEntity) -> Unit,
    onTogglePinApp: (VaultAppEntity) -> Unit,
    onRemoveApp: (String, String) -> Unit,
    onOpenAppSystemDetails: (String) -> Unit,
    onOpenHideAssistant: (VaultAppEntity) -> Unit,
    onRefreshVisibility: () -> Unit,
    onEnsureIconLoaded: (String) -> Unit
) {
    val filteredApps = remember(uiState.vaultedApps, uiState.vaultSearchQuery) {
        val q = uiState.vaultSearchQuery.trim().lowercase()
        if (q.isEmpty()) uiState.vaultedApps
        else uiState.vaultedApps.filter {
            it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(if (isWide) 2 else 1),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Hero Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            VaultHeroBanner(
                vaultedCount = uiState.vaultedApps.size,
                deviceProfile = uiState.deviceProfile
            )
        }

        // Search Bar
        if (uiState.vaultedApps.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.vaultSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Buscar en tu espacio privado...", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.cd_search_apps), tint = CyberCyan)
                        },
                        trailingIcon = {
                            if (uiState.vaultSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onRefreshVisibility,
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Verificar estado de visibilidad",
                                tint = CyberCyan
                            )
                        }
                    }
                }
            }
        }

        if (filteredApps.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyVaultStateCard(
                    hasQuery = uiState.vaultSearchQuery.isNotBlank(),
                    onOpenPicker = onOpenPicker
                )
            }
        } else {
            items(filteredApps, key = { it.packageName }) { app ->
                LaunchedEffect(app.packageName) {
                    onEnsureIconLoaded(app.packageName)
                }
                VaultAppCard(
                    app = app,
                    icon = uiState.appIcons[app.packageName],
                    visibilityStatus = uiState.appVisibilityMap[app.packageName],
                    onLaunch = { onLaunchApp(app) },
                    onHideAssistant = { onOpenHideAssistant(app) },
                    onTogglePin = { onTogglePinApp(app) },
                    onSystemDetails = { onOpenAppSystemDetails(app.packageName) },
                    onRemove = { onRemoveApp(app.packageName, app.appName) }
                )
            }
        }
    }
}

@Composable
private fun VaultHeroBanner(
    vaultedCount: Int,
    deviceProfile: com.example.data.device.DeviceRuntimeProfile
) {
    val statusColor = when (deviceProfile.status) {
        DeviceCompatibilityStatus.SUPPORTED_TARGET_OEM,
        DeviceCompatibilityStatus.SUPPORTED_GENERIC_ANDROID -> EmeraldSafe
        DeviceCompatibilityStatus.EXCLUDED_SAMSUNG -> RoseAlert
        DeviceCompatibilityStatus.UNSUPPORTED_OLD_ANDROID -> AmberNotice
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_vault_banner_1796774415868),
            contentDescription = stringResource(R.string.cd_vault_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.94f),
                            ObsidianSurface.copy(alpha = 0.80f),
                            ObsidianBlack.copy(alpha = 0.55f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.18f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = deviceProfile.matchedProfileTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "$vaultedCount ${if (vaultedCount == 1) "app protegida" else "apps protegidas"}",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Text(
                text = "Lanzador privado con PIN. No eliminamos ni modificamos tus aplicaciones originales ni recopilamos datos.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyVaultStateCard(
    hasQuery: Boolean,
    onOpenPicker: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.25f), RoyalPurple.copy(alpha = 0.25f))))
                    .border(1.dp, ElectricBlue.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = if (hasQuery) "Sin coincidencias" else "Tu Espacio Privado está vacío",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Text(
                text = if (hasQuery) {
                    "Prueba con otro nombre de aplicación."
                } else {
                    "Importa aplicaciones compatibles instaladas en tu teléfono para organizarlas y abrirlas tras tu calculadora con PIN. Las apps originales no se borran ni se alteran."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (!hasQuery) {
                Button(
                    onClick = onOpenPicker,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("empty_import_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Importar aplicaciones compatibles")
                }
            }
        }
    }
}

@Composable
private fun VaultAppCard(
    app: VaultAppEntity,
    icon: ImageBitmap?,
    visibilityStatus: AppVisibilityStatus?,
    onLaunch: () -> Unit,
    onHideAssistant: () -> Unit,
    onTogglePin: () -> Unit,
    onSystemDetails: () -> Unit,
    onRemove: () -> Unit
) {
    val (statusLabel, statusColor) = when (visibilityStatus) {
        AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM -> "Oculta en lanzador" to EmeraldSafe
        AppVisibilityStatus.NOT_INSTALLED -> "No instalada" to RoseAlert
        else -> "Icono visible en inicio" to AmberNotice
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (app.isPinned) RoyalPurple.copy(alpha = 0.65f) else ObsidianBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLaunch)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconAvatar(icon = icon, label = app.appName)

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (app.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Fijada",
                                tint = RoyalPurple,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianElevated
                        ) {
                            Text(
                                text = app.categoryLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onHideAssistant,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (visibilityStatus == AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM) {
                        EmeraldSafe.copy(alpha = 0.45f)
                    } else {
                        RoyalPurple.copy(alpha = 0.55f)
                    }
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hide_icon_assistant_${app.packageName}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = null,
                    tint = if (visibilityStatus == AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM) EmeraldSafe else RoyalPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (visibilityStatus == AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM) {
                        "Oculta en lanzador · Gestionar"
                    } else {
                        "Ocultar icono del escritorio"
                    },
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onTogglePin) {
                        Icon(
                            imageVector = if (app.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = stringResource(R.string.cd_pin_app),
                            tint = if (app.isPinned) RoyalPurple else TextSecondary
                        )
                    }
                    IconButton(onClick = onSystemDetails) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_system_app_info),
                            tint = TextSecondary
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_from_vault),
                            tint = RoseAlert.copy(alpha = 0.85f)
                        )
                    }
                }

                Button(
                    onClick = onLaunch,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Launch,
                        contentDescription = stringResource(R.string.cd_open_app),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Abrir")
                }
            }
        }
    }
}

@Composable
private fun OemHideAssistantDialog(
    app: VaultAppEntity,
    visibilityStatus: AppVisibilityStatus?,
    deviceProfile: com.example.data.device.DeviceRuntimeProfile,
    onOpenOemHide: () -> Unit,
    onOpenAppSystemDetails: () -> Unit,
    onRefreshStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    val oemGuide = remember(deviceProfile) {
        OemCompatibilityAnalyzer.getCurrentOemGuide(deviceProfile)
    }
    val (statusText, statusColor) = when (visibilityStatus) {
        AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM -> "Oculta o deshabilitada en el sistema" to EmeraldSafe
        AppVisibilityStatus.NOT_INSTALLED -> "No encontrada en el dispositivo" to RoseAlert
        else -> "Visible actualmente en el lanzador del teléfono" to AmberNotice
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = null,
                    tint = RoyalPurple
                )
                Text(
                    text = "Ocultar ${app.appName}",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Estado real: $statusText",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = "Android (8–15+) impide por seguridad que apps externas borren iconos del escritorio de otras apps sin permisos del sistema. Usa el ajuste nativo de tu dispositivo para ocultarla del lanzador sin eliminarla:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val headerTitle = if (deviceProfile.status == DeviceCompatibilityStatus.EXCLUDED_SAMSUNG) {
                            "Ajustes del sistema (Samsung excluido)"
                        } else {
                            "${oemGuide.manufacturerName} · ${oemGuide.nativeHideFeatureName}"
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberCyan
                        )
                        oemGuide.integrationSteps.forEachIndexed { index, step ->
                            Text(
                                text = "${index + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Button(
                    onClick = onOpenOemHide,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_oem_hide_settings_button")
                ) {
                    Text("Abrir ocultación / seguridad del sistema")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenAppSystemDetails,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Info de app", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRefreshStatus,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Verificar", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CyberCyan)
            }
        }
    )
}

@Composable
fun AppIconAvatar(
    icon: ImageBitmap?,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianElevated)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = stringResource(R.string.cd_app_icon),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = CyberCyan
            )
        }
    }
}

@Composable
private fun AppPickerSheetContent(
    installedApps: List<InstalledAppInfo>,
    vaultedPackages: Set<String>,
    isLoading: Boolean,
    searchQuery: String,
    showSystemApps: Boolean,
    appIcons: Map<String, ImageBitmap>,
    onSearchChange: (String) -> Unit,
    onToggleSystemApps: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onImportApp: (InstalledAppInfo) -> Unit,
    onRemoveApp: (String, String) -> Unit,
    onEnsureIconLoaded: (String) -> Unit,
    onClose: () -> Unit
) {
    val visibleApps = remember(installedApps, searchQuery, showSystemApps) {
        val q = searchQuery.trim().lowercase()
        installedApps.filter { app ->
            (showSystemApps || !app.isSystemApp) &&
                (q.isEmpty() || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Importar apps compatibles",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${visibleApps.size} aplicaciones detectadas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar lista", tint = CyberCyan)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextSecondary)
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ElectricBlue.copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Text(
                    text = "Las aplicaciones originales NO se eliminan ni modifican. Se vinculan localmente en tu Espacio Privado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar app instalada...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = CyberCyan) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = vaultTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showSystemApps,
                onClick = { onToggleSystemApps(false) },
                label = { Text("Apps instaladas") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                    selectedLabelColor = CyberCyan
                )
            )
            FilterChip(
                selected = showSystemApps,
                onClick = { onToggleSystemApps(true) },
                label = { Text("Incluir sistema") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalPurple.copy(alpha = 0.25f),
                    selectedLabelColor = RoyalPurple
                )
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CyberCyan)
            }
        } else if (visibleApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron aplicaciones compatibles con ese filtro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleApps, key = { it.packageName }) { app ->
                    LaunchedEffect(app.packageName) {
                        onEnsureIconLoaded(app.packageName)
                    }
                    val isImported = app.packageName in vaultedPackages
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isImported) EmeraldSafe.copy(alpha = 0.45f) else ObsidianBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppIconAvatar(icon = appIcons[app.packageName], label = app.label)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${app.categoryLabel} · v${app.versionName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isImported) {
                                OutlinedButton(
                                    onClick = { onRemoveApp(app.packageName, app.label) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSafe,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("En espacio", color = EmeraldSafe)
                                }
                            } else {
                                Button(
                                    onClick = { onImportApp(app) },
                                    enabled = app.isLaunchable,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(if (app.isLaunchable) "Importar" else "No compatible")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
