package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.device.InstalledAppsRepository.AppVisibilityStatus
import com.example.data.device.PrivateLauncherStatus
import com.example.data.local.DrawerBackgroundMode
import com.example.data.local.DrawerClockStyle
import com.example.data.local.DrawerIconShape
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultCustomizationState
import com.example.data.local.VaultFolderEntity
import com.example.ui.MainViewModel
import com.example.ui.VaultUiState
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrivateSpaceDrawerTab(
    uiState: VaultUiState,
    customization: VaultCustomizationState,
    isWide: Boolean,
    onLockClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenPicker: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenCreateFolder: () -> Unit,
    onEditFolder: (VaultFolderEntity) -> Unit,
    onSelectFolder: (String?) -> Unit,
    onToggleReorderMode: () -> Unit,
    onMoveApp: (String, Int) -> Unit,
    onLaunchApp: (VaultAppEntity) -> Unit,
    onOpenAppOptions: (VaultAppEntity) -> Unit,
    onSetPrivateLauncherEnabled: (Boolean) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onEnsureIconLoaded: (String) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val accentColor = remember(customization.accentColorHex) {
        VaultDrawerPalettes.parseHexColor(customization.accentColorHex, Color(0xFF38BDF8))
    }
    val clockColor = remember(customization.clockColorHex) {
        VaultDrawerPalettes.parseHexColor(customization.clockColorHex, Color(0xFFF8FAFC))
    }
    val surfaceTint = remember(customization.surfaceTintHex) {
        VaultDrawerPalettes.parseHexColor(customization.surfaceTintHex, Color(0xFF111624))
    }

    val galleryBitmap = remember(
        customization.backgroundMode,
        customization.galleryWallpaperPath,
        customization.galleryWallpaperVersion
    ) {
        if (customization.backgroundMode == DrawerBackgroundMode.GALLERY) {
            VaultDrawerPalettes.loadSampledWallpaper(customization.galleryWallpaperPath)
        } else {
            null
        }
    }

    val presetOption = remember(customization.presetWallpaperId) {
        VaultDrawerPalettes.presetBackgrounds.firstOrNull { it.id == customization.presetWallpaperId }
            ?: VaultDrawerPalettes.presetBackgrounds.first()
    }

    val filteredApps = remember(
        uiState.vaultedApps,
        uiState.vaultSearchQuery,
        uiState.selectedFolderId
    ) {
        val query = uiState.vaultSearchQuery.trim().lowercase()
        uiState.vaultedApps.filter { app ->
            val matchesFolder = when (uiState.selectedFolderId) {
                null -> true
                MainViewModel.FOLDER_FILTER_PINNED -> app.isPinned
                else -> app.folderId == uiState.selectedFolderId
            }
            val matchesQuery = query.isEmpty() ||
                app.appName.lowercase().contains(query) ||
                app.packageName.lowercase().contains(query)
            matchesFolder && matchesQuery
        }
    }

    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        val raw = SimpleDateFormat("EEEE, d 'de' MMMM", esLocale).format(Date(nowMillis))
        raw.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(esLocale) else ch.toString()
        }
    }

    val columnCount = if (isWide) 5 else 3

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Wallpaper Layer: True AMOLED Black by default, Preset Gradient, or Gallery Photo
        when {
            galleryBitmap != null -> {
                Image(
                    bitmap = galleryBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.68f),
                                    Color.Black.copy(alpha = 0.56f),
                                    Color.Black.copy(alpha = 0.82f)
                                )
                            )
                        )
                )
            }
            customization.backgroundMode == DrawerBackgroundMode.PRESET -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(presetOption.colors))
                )
            }
            else -> {
                // True AMOLED Black (#000000)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. TOP MENU HEADER: Big Digital Clock + Date on Left | Home + Customize + Lock on Right
            DrawerTopHeader(
                timeText = timeText,
                dateText = dateText,
                clockStyle = customization.clockStyleOption,
                clockColor = clockColor,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                launcherStatus = uiState.privateLauncherStatus,
                onHomeClick = {
                    if (uiState.privateLauncherStatus.isComponentEnabled) {
                        onOpenHomeLauncherSettings()
                    } else {
                        onSetPrivateLauncherEnabled(true)
                    }
                },
                onCustomizeClick = onOpenCustomize,
                onLockClick = onLockClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. SEARCH BAR WITH MAGNIFIER + QUICK TOOLBAR ACTIONS
            DrawerSearchAndActionsRow(
                searchQuery = uiState.vaultSearchQuery,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                isReorderMode = uiState.isReorderMode,
                onSearchChange = onSearchChange,
                onCreateFolder = onOpenCreateFolder,
                onToggleReorderMode = onToggleReorderMode,
                onOpenPicker = onOpenPicker
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3. COMPACT PRIVATE LAUNCHER STATUS STRIP (preserves private_hiding_mode_card without bloating layout)
            CompactPrivateLauncherStrip(
                launcherStatus = uiState.privateLauncherStatus,
                vaultedCount = uiState.vaultedApps.size,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                onActionClick = {
                    if (uiState.privateLauncherStatus.isComponentEnabled) {
                        onOpenHomeLauncherSettings()
                    } else {
                        onSetPrivateLauncherEnabled(true)
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4. FOLDER CHIPS STRIP (Todas, Fijadas, Custom Folders, + Carpeta)
            DrawerFolderStrip(
                vaultedApps = uiState.vaultedApps,
                folders = uiState.folders,
                selectedFolderId = uiState.selectedFolderId,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                onSelectFolder = onSelectFolder,
                onEditFolder = onEditFolder,
                onCreateFolder = onOpenCreateFolder
            )

            if (uiState.isReorderMode && filteredApps.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Toca ◀ o ▶ para mover tus apps",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Surface(
                            onClick = onToggleReorderMode,
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                Text("Listo", style = MaterialTheme.typography.labelMedium, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5. 3-COLUMN APP DRAWER GRID
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                contentPadding = PaddingValues(top = 4.dp, bottom = 108.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("vault_apps_grid")
            ) {
                if (filteredApps.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        CompactEmptyDrawerPrompt(
                            hasQuery = uiState.vaultSearchQuery.isNotBlank(),
                            hasFolderFilter = uiState.selectedFolderId != null,
                            accentColor = accentColor,
                            surfaceTint = surfaceTint,
                            onClearFilters = {
                                onSearchChange("")
                                onSelectFolder(null)
                            },
                            onOpenPicker = onOpenPicker
                        )
                    }
                } else {
                    items(filteredApps, key = { it.packageName }) { app ->
                        LaunchedEffect(app.packageName) {
                            onEnsureIconLoaded(app.packageName)
                        }
                        val visibilityStatus = uiState.appVisibilityMap[app.packageName]
                        val isHidden = visibilityStatus == AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM ||
                            uiState.privateLauncherStatus.isDefaultHome

                        DrawerAppTile(
                            app = app,
                            icon = uiState.appIcons[app.packageName],
                            iconSizeDp = customization.iconSizeOption.iconDp.dp,
                            iconShape = customization.iconShapeOption,
                            accentColor = accentColor,
                            surfaceTint = surfaceTint,
                            isHidden = isHidden,
                            isReorderMode = uiState.isReorderMode,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onOpenAppOptions(app) },
                            onMoveLeft = { onMoveApp(app.packageName, -1) },
                            onMoveRight = { onMoveApp(app.packageName, +1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerTopHeader(
    timeText: String,
    dateText: String,
    clockStyle: DrawerClockStyle,
    clockColor: Color,
    accentColor: Color,
    surfaceTint: Color,
    launcherStatus: PrivateLauncherStatus,
    onHomeClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onLockClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left: Large Digital Clock + Date underneath
        val clockModifier = if (clockStyle == DrawerClockStyle.PILL_FRAME) {
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(surfaceTint.copy(alpha = 0.85f))
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        } else {
            Modifier
        }

        Column(modifier = clockModifier.weight(1f, fill = false)) {
            val fontFamily = when (clockStyle) {
                DrawerClockStyle.BOLD_MONO -> JetBrainsMonoFontFamily
                DrawerClockStyle.MODERN_SANS, DrawerClockStyle.PILL_FRAME -> SpaceGroteskFontFamily
                DrawerClockStyle.MINIMAL_LIGHT -> PlusJakartaSansFontFamily
            }
            val fontWeight = when (clockStyle) {
                DrawerClockStyle.BOLD_MONO -> FontWeight.Bold
                DrawerClockStyle.MODERN_SANS, DrawerClockStyle.PILL_FRAME -> FontWeight.SemiBold
                DrawerClockStyle.MINIMAL_LIGHT -> FontWeight.Normal
            }
            val fontSize = when (clockStyle) {
                DrawerClockStyle.PILL_FRAME -> 40.sp
                else -> 46.sp
            }
            Text(
                text = timeText,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = fontSize,
                lineHeight = 48.sp,
                letterSpacing = (-1.2).sp,
                color = clockColor,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.7f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                ),
                modifier = Modifier.testTag("drawer_digital_clock")
            )
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.7f),
                        offset = Offset(0f, 1f),
                        blurRadius = 6f
                    )
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("drawer_date_label")
            )
        }

        // Right: Home button, Customize/Settings button, Lock button
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Button (corner top-right)
            Box(contentAlignment = Alignment.TopEnd) {
                Surface(
                    onClick = onHomeClick,
                    shape = RoundedCornerShape(16.dp),
                    color = surfaceTint.copy(alpha = 0.88f),
                    border = BorderStroke(
                        1.dp,
                        if (launcherStatus.isDefaultHome) EmeraldSafe.copy(alpha = 0.7f) else accentColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drawer_home_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = stringResource(R.string.cd_drawer_home),
                            tint = if (launcherStatus.isDefaultHome) EmeraldSafe else TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (launcherStatus.isDefaultHome) {
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldSafe)
                    )
                }
            }

            // Customize / Settings Button
            Surface(
                onClick = onCustomizeClick,
                shape = RoundedCornerShape(16.dp),
                color = surfaceTint.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("drawer_customize_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.cd_drawer_customize),
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Lock back to Calculator Button
            Surface(
                onClick = onLockClick,
                shape = RoundedCornerShape(16.dp),
                color = surfaceTint.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("lock_vault_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = stringResource(R.string.cd_lock_vault),
                        tint = RoyalPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSearchAndActionsRow(
    searchQuery: String,
    accentColor: Color,
    surfaceTint: Color,
    isReorderMode: Boolean,
    onSearchChange: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onToggleReorderMode: () -> Unit,
    onOpenPicker: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    text = "Buscar aplicaciones...",
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search_apps),
                    tint = accentColor
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = TextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceTint.copy(alpha = 0.9f),
                unfocusedContainerColor = surfaceTint.copy(alpha = 0.85f),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = accentColor
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("drawer_search_input")
        )

        // New Folder
        Surface(
            onClick = onCreateFolder,
            shape = RoundedCornerShape(16.dp),
            color = surfaceTint.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier
                .size(50.dp)
                .testTag("drawer_create_folder_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.CreateNewFolder,
                    contentDescription = stringResource(R.string.cd_create_folder),
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Reorder Toggle
        Surface(
            onClick = onToggleReorderMode,
            shape = RoundedCornerShape(16.dp),
            color = if (isReorderMode) accentColor.copy(alpha = 0.25f) else surfaceTint.copy(alpha = 0.88f),
            border = BorderStroke(
                1.dp,
                if (isReorderMode) accentColor else Color.White.copy(alpha = 0.14f)
            ),
            modifier = Modifier
                .size(50.dp)
                .testTag("drawer_reorder_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.SwapVert,
                    contentDescription = stringResource(R.string.cd_toggle_reorder),
                    tint = if (isReorderMode) accentColor else TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Import Apps (+)
        Surface(
            onClick = onOpenPicker,
            shape = RoundedCornerShape(16.dp),
            color = accentColor,
            modifier = Modifier
                .size(50.dp)
                .testTag("drawer_import_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_import_apps),
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactPrivateLauncherStrip(
    launcherStatus: PrivateLauncherStatus,
    vaultedCount: Int,
    accentColor: Color,
    surfaceTint: Color,
    onActionClick: () -> Unit
) {
    val (pillColor, statusLabel, actionLabel) = when {
        launcherStatus.isDefaultHome -> Triple(
            EmeraldSafe,
            "Lanzador Privado activo · $vaultedCount ocultas",
            "Inicio"
        )
        launcherStatus.isComponentEnabled -> Triple(
            AmberNotice,
            "Elige 'Calculadora Inicio' para ocultarlas",
            "Elegir"
        )
        else -> Triple(
            accentColor,
            "$vaultedCount apps · Toca para ocultar del menú",
            "Activar"
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = surfaceTint.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, pillColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("private_hiding_mode_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = null,
                    tint = pillColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(10.dp),
                color = pillColor.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, pillColor.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("private_hiding_mode_action")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = pillColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerFolderStrip(
    vaultedApps: List<VaultAppEntity>,
    folders: List<VaultFolderEntity>,
    selectedFolderId: String?,
    accentColor: Color,
    surfaceTint: Color,
    onSelectFolder: (String?) -> Unit,
    onEditFolder: (VaultFolderEntity) -> Unit,
    onCreateFolder: () -> Unit
) {
    val pinnedCount = remember(vaultedApps) { vaultedApps.count { it.isPinned } }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "all") {
            FolderPill(
                label = "Todas (${vaultedApps.size})",
                dotColor = accentColor,
                selected = selectedFolderId == null,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                onClick = { onSelectFolder(null) },
                onLongClick = null
            )
        }

        if (pinnedCount > 0) {
            item(key = "pinned") {
                FolderPill(
                    label = "Fijadas ($pinnedCount)",
                    dotColor = RoyalPurple,
                    selected = selectedFolderId == MainViewModel.FOLDER_FILTER_PINNED,
                    accentColor = RoyalPurple,
                    surfaceTint = surfaceTint,
                    onClick = { onSelectFolder(MainViewModel.FOLDER_FILTER_PINNED) },
                    onLongClick = null
                )
            }
        }

        items(folders, key = { it.id }) { folder ->
            val count = vaultedApps.count { it.folderId == folder.id }
            val folderColor = VaultDrawerPalettes.parseHexColor(folder.accentHex, accentColor)
            FolderPill(
                label = "${folder.name} ($count)",
                dotColor = folderColor,
                selected = selectedFolderId == folder.id,
                accentColor = folderColor,
                surfaceTint = surfaceTint,
                onClick = { onSelectFolder(folder.id) },
                onLongClick = { onEditFolder(folder) }
            )
        }

        item(key = "new_folder_chip") {
            Surface(
                onClick = onCreateFolder,
                shape = RoundedCornerShape(50),
                color = surfaceTint.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Folder, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                    Text("+ Carpeta", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderPill(
    label: String,
    dotColor: Color,
    selected: Boolean,
    accentColor: Color,
    surfaceTint: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) accentColor.copy(alpha = 0.22f) else surfaceTint.copy(alpha = 0.8f)
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppTile(
    app: VaultAppEntity,
    icon: ImageBitmap?,
    iconSizeDp: Dp,
    iconShape: DrawerIconShape,
    accentColor: Color,
    surfaceTint: Color,
    isHidden: Boolean,
    isReorderMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit
) {
    val outerShape = VaultDrawerPalettes.shapeFor(iconShape, iconSizeDp)
    val innerShape = VaultDrawerPalettes.innerImageShapeFor(iconShape, iconSizeDp)
    val fallbackBrush = remember(app.packageName) {
        VaultDrawerPalettes.iconGradientFor(app.packageName)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("vault_app_tile_${app.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            Box(
                modifier = Modifier
                    .size(iconSizeDp)
                    .clip(outerShape)
                    .then(
                        if (icon != null) {
                            Modifier
                                .background(surfaceTint.copy(alpha = 0.85f))
                                .border(
                                    width = 1.2.dp,
                                    color = if (app.isPinned) accentColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.16f),
                                    shape = outerShape
                                )
                        } else {
                            Modifier
                                .background(fallbackBrush)
                                .border(
                                    width = 1.2.dp,
                                    color = Color.White.copy(alpha = 0.28f),
                                    shape = outerShape
                                )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = app.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                            .clip(innerShape)
                    )
                } else {
                    Text(
                        text = app.appName.take(2).uppercase(),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (iconSizeDp.value * 0.34f).sp,
                        color = Color.White
                    )
                }
            }

            // Minimal micro-indicator (pinned or hidden badge)
            if (app.isPinned || isHidden) {
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.dp, if (app.isPinned) accentColor else EmeraldSafe, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (app.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Fijada",
                            tint = accentColor,
                            modifier = Modifier.size(10.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSafe)
                        )
                    }
                }
            }
        }

        Text(
            text = app.appName,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 15.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.9f),
                    offset = Offset(0f, 1f),
                    blurRadius = 6f
                )
            ),
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (isReorderMode) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onMoveLeft,
                    shape = CircleShape,
                    color = surfaceTint,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Mover antes",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onMoveRight,
                    shape = CircleShape,
                    color = surfaceTint,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Mover después",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactEmptyDrawerPrompt(
    hasQuery: Boolean,
    hasFolderFilter: Boolean,
    accentColor: Color,
    surfaceTint: Color,
    onClearFilters: () -> Unit,
    onOpenPicker: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = surfaceTint.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = when {
                    hasQuery -> "Sin apps con ese nombre"
                    hasFolderFilter -> "Esta carpeta aún no tiene apps"
                    else -> "Importa tus aplicaciones al cajón privado"
                },
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    hasQuery || hasFolderFilter -> "Limpia el filtro o mantén pulsada cualquier app para moverla aquí."
                    else -> "Añade tus apps instaladas para ver sus iconos grandes aquí y ocultarlas del inicio normal sin borrarlas."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = {
                    if (hasQuery || hasFolderFilter) onClearFilters() else onOpenPicker()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_import_button")
            ) {
                if (!hasQuery && !hasFolderFilter) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (hasQuery || hasFolderFilter) "Ver todas las apps" else "Importar aplicaciones",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
