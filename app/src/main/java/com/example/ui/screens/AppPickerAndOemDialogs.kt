package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.device.DeviceCompatibilityStatus
import com.example.data.device.DeviceRuntimeProfile
import com.example.data.device.InstalledAppInfo
import com.example.data.device.InstalledAppsRepository.AppVisibilityStatus
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.device.PrivateLauncherStatus
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultFolderEntity
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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
fun AppTileOptionsSheetContent(
    app: VaultAppEntity,
    icon: ImageBitmap?,
    folders: List<VaultFolderEntity>,
    accentColor: Color,
    isHiddenInPrivateLauncher: Boolean,
    onLaunch: () -> Unit,
    onHideAssistant: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onAssignFolder: (String?) -> Unit,
    onSystemDetails: () -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit
) {
    var showFolderPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            AppIconAvatar(icon = icon, label = app.appName, modifier = Modifier.size(52.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${app.categoryLabel} · ${if (isHiddenInPrivateLauncher) "Oculta en Lanzador" else "En Espacio Privado"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        DrawerOptionRow(
            icon = Icons.AutoMirrored.Outlined.Launch,
            title = "Abrir aplicación",
            tint = accentColor,
            onClick = {
                onClose()
                onLaunch()
            }
        )
        DrawerOptionRow(
            icon = Icons.Outlined.VisibilityOff,
            title = if (isHiddenInPrivateLauncher) "Oculta · Gestionar ocultación" else "Ocultar icono del escritorio",
            tint = if (isHiddenInPrivateLauncher) EmeraldSafe else RoyalPurple,
            onClick = {
                onClose()
                onHideAssistant()
            }
        )
        DrawerOptionRow(
            icon = Icons.AutoMirrored.Outlined.DriveFileMove,
            title = if (showFolderPicker) "Ocultar lista de carpetas" else "Mover a carpeta",
            tint = CyberCyan,
            onClick = { showFolderPicker = !showFolderPicker }
        )

        if (showFolderPicker) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianSurfaceVariant,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onAssignFolder(null)
                                onClose()
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sin carpeta (Todas)", color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                        if (app.folderId == null) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                        }
                    }
                    folders.forEach { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onAssignFolder(folder.id)
                                    onClose()
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = VaultDrawerPalettes.parseHexColor(folder.accentHex, CyberCyan),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(folder.name, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (app.folderId == folder.id) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        DrawerOptionRow(
            icon = if (app.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            title = if (app.isPinned) "Desfijar del inicio" else "Fijar al principio",
            tint = RoyalPurple,
            onClick = {
                onTogglePin()
                onClose()
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onMoveUp()
                    onClose()
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Subir orden", color = TextPrimary)
            }
            OutlinedButton(
                onClick = {
                    onMoveDown()
                    onClose()
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Bajar orden", color = TextPrimary)
            }
        }

        DrawerOptionRow(
            icon = Icons.Outlined.Settings,
            title = "Información del sistema",
            tint = TextSecondary,
            onClick = {
                onClose()
                onSystemDetails()
            }
        )
        DrawerOptionRow(
            icon = Icons.Outlined.DeleteOutline,
            title = "Quitar del Espacio Privado",
            tint = RoseAlert,
            onClick = {
                onClose()
                onRemove()
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DrawerOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceVariant,
        border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun CreateOrEditFolderDialog(
    existingFolder: VaultFolderEntity? = null,
    onConfirm: (name: String, accentHex: String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var folderName by remember(existingFolder) { mutableStateOf(existingFolder?.name ?: "") }
    var selectedHex by remember(existingFolder) { mutableStateOf(existingFolder?.accentHex ?: "#38BDF8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(if (existingFolder == null) "Nueva carpeta" else "Editar carpeta")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { if (it.length <= 24) folderName = it },
                    label = { Text("Nombre de la carpeta") },
                    placeholder = { Text("Ej. Bancos, Redes, Mensajes") },
                    singleLine = true,
                    colors = vaultTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_name_input")
                )

                Text("Color identificador", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VaultDrawerPalettes.accentColors.take(6).forEach { swatch ->
                        val isSelected = selectedHex.equals(swatch.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatch.color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { selectedHex = swatch.hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (folderName.trim().isNotEmpty()) {
                        onConfirm(folderName.trim(), selectedHex)
                        onDismiss()
                    }
                },
                enabled = folderName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.testTag("confirm_folder_button")
            ) {
                Text(if (existingFolder == null) "Crear" else "Guardar")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (existingFolder != null && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete()
                            onDismiss()
                        }
                    ) {
                        Text("Eliminar", color = RoseAlert)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun OemHideAssistantDialog(
    app: VaultAppEntity,
    visibilityStatus: AppVisibilityStatus?,
    privateLauncherStatus: PrivateLauncherStatus,
    deviceProfile: DeviceRuntimeProfile,
    onEnablePrivateLauncher: () -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onOpenOemHide: () -> Unit,
    onOpenAppSystemDetails: () -> Unit,
    onRefreshStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    val oemGuide = remember(deviceProfile) {
        OemCompatibilityAnalyzer.getCurrentOemGuide(deviceProfile)
    }
    val isExcludedSamsung = deviceProfile.status == DeviceCompatibilityStatus.EXCLUDED_SAMSUNG
    val (statusText, statusColor) = when {
        visibilityStatus == AppVisibilityStatus.NOT_INSTALLED ->
            "No encontrada en el dispositivo" to RoseAlert
        visibilityStatus == AppVisibilityStatus.HIDDEN_OR_DISABLED_IN_SYSTEM ->
            "Oculta o deshabilitada en el sistema" to EmeraldSafe
        privateLauncherStatus.isDefaultHome ->
            "Oculta activamente en el Lanzador Privado" to EmeraldSafe
        else ->
            "Visible actualmente en el lanzador del teléfono" to AmberNotice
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
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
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
                    text = "Por seguridad de Android (8–15+), una app externa no puede borrar iconos de otro lanzador sin root. Elige cómo ocultarla sin eliminar la app original:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Button(
                    onClick = {
                        if (privateLauncherStatus.isComponentEnabled) {
                            onOpenHomeLauncherSettings()
                        } else {
                            onEnablePrivateLauncher()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activate_private_launcher_dialog_button")
                ) {
                    Text(
                        text = when {
                            privateLauncherStatus.isDefaultHome -> "Lanzador Privado activo · Cambiar"
                            privateLauncherStatus.isComponentEnabled -> "Elegir 'Calculadora Inicio' como inicio"
                            else -> "Activar Lanzador Privado (Ocultar ahora)"
                        }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurfaceVariant,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val headerTitle = if (isExcludedSamsung) {
                            "Dispositivo Samsung excluido de soporte OEM"
                        } else {
                            "${oemGuide.manufacturerName} · ${oemGuide.nativeHideFeatureName}"
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isExcludedSamsung) RoseAlert else CyberCyan
                        )
                        if (isExcludedSamsung) {
                            Text(
                                text = "Samsung no está incluido como dispositivo objetivo en Calculator Vault Pro.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        } else {
                            oemGuide.integrationSteps.forEachIndexed { index, step ->
                                Text(
                                    text = "${index + 1}. $step",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                if (!isExcludedSamsung) {
                    Button(
                        onClick = onOpenOemHide,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_oem_hide_settings_button")
                    ) {
                        Text("Abrir ocultación nativa (${oemGuide.manufacturerName})")
                    }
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
fun AppPickerSheetContent(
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
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f))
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
                        border = BorderStroke(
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
                                    border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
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
