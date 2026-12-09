package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.example.ui.theme.ElectricBlue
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
        VaultDrawerPalettes.parseHexColor(customization.surfaceTintHex, Color(0xFF0B101D))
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
        SimpleDateFormat("EEE, d MMM", esLocale)
            .format(Date(nowMillis))
            .replace(".", "")
            .lowercase(esLocale)
    }

    val columnCount = if (isWide) 5 else 3

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. AMOLED / Preset / Gallery Wallpaper Layer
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
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.85f)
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
        }

        // Subtle glowing blue-violet light wave accent sweeping behind the clock on AMOLED / Preset modes
        if (galleryBitmap == null) {
            HeaderNeonWaveGlow(
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 2. TOP BRAND & ACTION BAR (Shield Icon + "Calculator Vault Pro" | Home Pill + Customize Gear + Lock)
            DrawerBrandTopBar(
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                launcherStatus = uiState.privateLauncherStatus,
                vaultedCount = uiState.vaultedApps.size,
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

            Spacer(modifier = Modifier.height(10.dp))

            // 3. LARGE DIGITAL CLOCK & DATE ON TOP-LEFT
            DrawerClockAndDateBlock(
                timeText = timeText,
                dateText = dateText,
                clockStyle = customization.clockStyleOption,
                clockColor = clockColor,
                accentColor = accentColor,
                surfaceTint = surfaceTint
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. SLEEK DARK PILL SEARCH BAR + COMPACT TOOLBAR ICONS
            DrawerPillSearchBar(
                searchQuery = uiState.vaultSearchQuery,
                accentColor = accentColor,
                surfaceTint = surfaceTint,
                isReorderMode = uiState.isReorderMode,
                onSearchChange = onSearchChange,
                onCreateFolder = onOpenCreateFolder,
                onToggleReorderMode = onToggleReorderMode,
                onOpenPicker = onOpenPicker
            )

            // Minimal Folder Filter Row (only shows compact pills cleanly when folders/pinned exist or user wants quick filter)
            if (uiState.folders.isNotEmpty() || uiState.vaultedApps.any { it.isPinned }) {
                Spacer(modifier = Modifier.height(10.dp))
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
            }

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
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modo orden: toca ◀ o ▶ en cada app",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Surface(
                            onClick = onToggleReorderMode,
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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

            Spacer(modifier = Modifier.height(14.dp))

            // 5. 3-COLUMN GLOWING ROUNDED ICON GRID
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                contentPadding = PaddingValues(top = 2.dp, bottom = 112.dp),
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
private fun HeaderNeonWaveGlow(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ambient soft blue/violet radial glow on the right behind the wave
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricBlue.copy(alpha = 0.28f),
                    RoyalPurple.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.82f, h * 0.66f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.82f, h * 0.66f)
        )

        val wave1 = Path().apply {
            moveTo(w * 0.40f, h * 0.92f)
            cubicTo(w * 0.58f, h * 0.90f, w * 0.68f, h * 0.42f, w * 1.04f, h * 0.34f)
        }
        val wave2 = Path().apply {
            moveTo(w * 0.46f, h * 0.98f)
            cubicTo(w * 0.64f, h * 0.88f, w * 0.72f, h * 0.52f, w * 1.05f, h * 0.48f)
        }
        val wave3 = Path().apply {
            moveTo(w * 0.35f, h * 0.88f)
            cubicTo(w * 0.56f, h * 0.82f, w * 0.66f, h * 0.36f, w * 1.03f, h * 0.26f)
        }

        drawPath(
            path = wave3,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, RoyalPurple.copy(alpha = 0.42f), accentColor.copy(alpha = 0.55f)),
                startX = w * 0.35f,
                endX = w
            ),
            style = Stroke(width = 16f, cap = StrokeCap.Round)
        )
        drawPath(
            path = wave1,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.85f), ElectricBlue.copy(alpha = 0.90f)),
                startX = w * 0.40f,
                endX = w
            ),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
        drawPath(
            path = wave2,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, RoyalPurple.copy(alpha = 0.78f), Color(0xFFC084FC).copy(alpha = 0.65f)),
                startX = w * 0.46f,
                endX = w
            ),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun DrawerBrandTopBar(
    accentColor: Color,
    surfaceTint: Color,
    launcherStatus: PrivateLauncherStatus,
    vaultedCount: Int,
    onHomeClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onLockClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Top-Left: Glowing Shield Lock Emblem + Two-Line App Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.28f),
                                RoyalPurple.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(34.dp)
                )
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color(0xFF060911),
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    ) {
                        append("Calculator\n")
                    }
                    withStyle(
                        SpanStyle(
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    ) {
                        append("Vault Pro")
                    }
                },
                lineHeight = 20.sp,
                fontFamily = SpaceGroteskFontFamily
            )
        }

        // Top-Right: Pill "Inicio / Oculto" Home Launcher button + Customize Gear + Lock
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pillColor = when {
                launcherStatus.isDefaultHome -> EmeraldSafe
                launcherStatus.isComponentEnabled -> AmberNotice
                else -> RoyalPurple
            }
            val pillLabel = when {
                launcherStatus.isDefaultHome -> "Oculto ($vaultedCount)"
                launcherStatus.isComponentEnabled -> "Elegir Inicio"
                else -> "Inicio"
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = surfaceTint.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, pillColor.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("private_hiding_mode_card")
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onHomeClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("private_hiding_mode_action"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = stringResource(R.string.cd_drawer_home),
                        tint = if (launcherStatus.isDefaultHome) EmeraldSafe else accentColor,
                        modifier = Modifier
                            .size(16.dp)
                            .testTag("drawer_home_button")
                    )
                    Text(
                        text = pillLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onCustomizeClick,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("drawer_customize_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_drawer_customize),
                    tint = Color(0xFF9FB2CE),
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = onLockClick,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("lock_vault_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.cd_lock_vault),
                    tint = RoyalPurple,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun DrawerClockAndDateBlock(
    timeText: String,
    dateText: String,
    clockStyle: DrawerClockStyle,
    clockColor: Color,
    accentColor: Color,
    surfaceTint: Color
) {
    val clockModifier = if (clockStyle == DrawerClockStyle.PILL_FRAME) {
        Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(surfaceTint.copy(alpha = 0.85f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    } else {
        Modifier
    }

    Column(modifier = clockModifier) {
        val fontFamily = when (clockStyle) {
            DrawerClockStyle.BOLD_MONO -> JetBrainsMonoFontFamily
            DrawerClockStyle.MODERN_SANS, DrawerClockStyle.PILL_FRAME -> SpaceGroteskFontFamily
            DrawerClockStyle.MINIMAL_LIGHT -> PlusJakartaSansFontFamily
        }
        val fontWeight = when (clockStyle) {
            DrawerClockStyle.BOLD_MONO -> FontWeight.SemiBold
            DrawerClockStyle.MODERN_SANS, DrawerClockStyle.PILL_FRAME -> FontWeight.Normal
            DrawerClockStyle.MINIMAL_LIGHT -> FontWeight.Light
        }
        val fontSize = when (clockStyle) {
            DrawerClockStyle.PILL_FRAME -> 46.sp
            else -> 54.sp
        }
        Text(
            text = timeText,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = 56.sp,
            letterSpacing = (-1.5).sp,
            color = clockColor,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.75f),
                    offset = Offset(0f, 2f),
                    blurRadius = 10f
                )
            ),
            modifier = Modifier.testTag("drawer_digital_clock")
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.75f),
                    offset = Offset(0f, 1f),
                    blurRadius = 6f
                )
            ),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("drawer_date_label")
        )
    }
}

@Composable
private fun DrawerPillSearchBar(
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
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onCreateFolder,
                        modifier = Modifier.testTag("drawer_create_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = stringResource(R.string.cd_create_folder),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleReorderMode,
                        modifier = Modifier.testTag("drawer_reorder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = stringResource(R.string.cd_toggle_reorder),
                            tint = if (isReorderMode) accentColor else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF080B12).copy(alpha = 0.92f),
                unfocusedContainerColor = Color(0xFF080B12).copy(alpha = 0.88f),
                focusedBorderColor = accentColor.copy(alpha = 0.85f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = accentColor
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("drawer_search_input")
        )

        Surface(
            onClick = onOpenPicker,
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .size(50.dp)
                .testTag("drawer_import_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_import_apps),
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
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
                    label = "Favoritos ($pinnedCount)",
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
                color = surfaceTint.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                if (selected) accentColor.copy(alpha = 0.22f) else surfaceTint.copy(alpha = 0.85f)
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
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
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("vault_app_tile_${app.packageName}")
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            // Soft dark glossy squircle frame matching the reference screenshot
            Box(
                modifier = Modifier
                    .size(iconSizeDp)
                    .clip(outerShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                surfaceTint.copy(alpha = 0.96f),
                                Color(0xFF070A12)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (app.isPinned) accentColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.22f),
                                accentColor.copy(alpha = 0.14f)
                            )
                        ),
                        shape = outerShape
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
                            .padding(8.dp)
                            .clip(innerShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(innerShape)
                            .background(fallbackBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.appName.take(2).uppercase(),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (iconSizeDp.value * 0.30f).sp,
                            color = Color.White
                        )
                    }
                }
            }

            if (app.isPinned || isHidden) {
                Box(
                    modifier = Modifier
                        .padding(3.dp)
                        .size(16.dp)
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
                            modifier = Modifier.size(9.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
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
                fontSize = 13.sp,
                lineHeight = 16.sp,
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
            .padding(top = 8.dp)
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
                    else -> "Importa tus aplicaciones al espacio privado"
                },
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    hasQuery || hasFolderFilter -> "Limpia el filtro o mantén pulsada cualquier app para moverla aquí."
                    else -> "Añade tus apps instaladas para ver sus iconos en 3 columnas y ocultarlas del cajón sin borrarlas."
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
