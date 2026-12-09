package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomThemePreset
import com.example.data.local.DrawerBackgroundMode
import com.example.data.local.DrawerClockStyle
import com.example.data.local.DrawerIconShape
import com.example.data.local.DrawerIconSize
import com.example.data.local.VaultCustomizationState
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VaultCustomizationSheetContent(
    state: VaultCustomizationState,
    onPickGalleryWallpaper: (android.net.Uri) -> Unit,
    onClearGalleryWallpaper: () -> Unit,
    onSelectPresetBackground: (String) -> Unit,
    onSelectAccentColor: (String) -> Unit,
    onSelectClockColor: (String) -> Unit,
    onSelectSurfaceTint: (String) -> Unit,
    onSelectIconSize: (DrawerIconSize) -> Unit,
    onSelectIconShape: (DrawerIconShape) -> Unit,
    onSelectClockStyle: (DrawerClockStyle) -> Unit,
    onSaveCustomTheme: (String) -> Unit,
    onApplyCustomTheme: (CustomThemePreset) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onClose: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickGalleryWallpaper(uri)
        }
    }

    var newThemeName by remember { mutableStateOf("") }
    val activeAccent = VaultDrawerPalettes.parseHexColor(state.accentColorHex, Color(0xFF38BDF8))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.90f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Palette, contentDescription = null, tint = activeAccent)
                Column {
                    Text(
                        text = "Personalizar Espacio Privado",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Fondo, iconos, reloj y temas personalizados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextSecondary)
            }
        }

        // 1. FONDO DE PANTALLA (Galería + Fondos predeterminados)
        SectionTitle("Fondo del cajón")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = activeAccent, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("customize_gallery_button")
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Elegir de galería", fontWeight = FontWeight.SemiBold)
            }

            if (state.backgroundMode == DrawerBackgroundMode.GALLERY) {
                OutlinedButton(
                    onClick = onClearGalleryWallpaper,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Quitar", color = TextPrimary)
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(VaultDrawerPalettes.presetBackgrounds, key = { it.id }) { preset ->
                val isSelected = state.backgroundMode != DrawerBackgroundMode.GALLERY &&
                    state.presetWallpaperId == preset.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .width(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectPresetBackground(preset.id) }
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 80.dp, height = 56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(preset.colors))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) activeAccent else ObsidianBorder,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Outlined.Check, contentDescription = null, tint = activeAccent, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) activeAccent else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // 2. COLORES DEL TEMA
        SectionTitle("Colores")
        Text("Color de acento", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        ColorSwatchRow(
            swatches = VaultDrawerPalettes.accentColors,
            selectedHex = state.accentColorHex,
            onSelect = onSelectAccentColor
        )

        Text("Color del reloj", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        ColorSwatchRow(
            swatches = VaultDrawerPalettes.clockColors,
            selectedHex = state.clockColorHex,
            onSelect = onSelectClockColor
        )

        Text("Tinte de controles y barras", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        ColorSwatchRow(
            swatches = VaultDrawerPalettes.surfaceTints,
            selectedHex = state.surfaceTintHex,
            onSelect = onSelectSurfaceTint
        )

        HorizontalDivider(color = ObsidianBorder)

        // 3. TAMAÑO Y FORMA DE ICONOS
        SectionTitle("Tamaño de iconos")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrawerIconSize.entries.forEach { sizeOpt ->
                val selected = state.iconSizeOption == sizeOpt
                FilterChip(
                    selected = selected,
                    onClick = { onSelectIconSize(sizeOpt) },
                    label = { Text("${sizeOpt.label} (${sizeOpt.iconDp}dp)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeAccent.copy(alpha = 0.22f),
                        selectedLabelColor = activeAccent
                    ),
                    modifier = Modifier.testTag("icon_size_${sizeOpt.name}")
                )
            }
        }

        SectionTitle("Forma de iconos")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrawerIconShape.entries.forEach { shapeOpt ->
                val selected = state.iconShapeOption == shapeOpt
                FilterChip(
                    selected = selected,
                    onClick = { onSelectIconShape(shapeOpt) },
                    label = { Text(shapeOpt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeAccent.copy(alpha = 0.22f),
                        selectedLabelColor = activeAccent
                    ),
                    modifier = Modifier.testTag("icon_shape_${shapeOpt.name}")
                )
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // 4. ESTILO DEL RELOJ
        SectionTitle("Estilo del reloj")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(DrawerClockStyle.entries) { styleOpt ->
                val selected = state.clockStyleOption == styleOpt
                FilterChip(
                    selected = selected,
                    onClick = { onSelectClockStyle(styleOpt) },
                    leadingIcon = {
                        Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(styleOpt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeAccent.copy(alpha = 0.22f),
                        selectedLabelColor = activeAccent
                    ),
                    modifier = Modifier.testTag("clock_style_${styleOpt.name}")
                )
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // 5. CREAR Y APLICAR TEMAS PERSONALIZADOS
        SectionTitle("Temas personalizados")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newThemeName,
                onValueChange = { if (it.length <= 24) newThemeName = it },
                placeholder = { Text("Nombre del tema...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = vaultTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_theme_name_input")
            )
            Button(
                onClick = {
                    val trimmed = newThemeName.trim()
                    if (trimmed.isNotEmpty()) {
                        onSaveCustomTheme(trimmed)
                        newThemeName = ""
                    }
                },
                enabled = newThemeName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = activeAccent, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.testTag("save_custom_theme_button")
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Guardar", fontWeight = FontWeight.SemiBold)
            }
        }

        if (state.savedCustomThemes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.savedCustomThemes.forEach { preset ->
                    val swatchColor = VaultDrawerPalettes.parseHexColor(preset.accentColorHex, activeAccent)
                    Surface(
                        onClick = { onApplyCustomTheme(preset) },
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceVariant,
                        border = BorderStroke(1.dp, swatchColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                )
                                Column {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${preset.iconShapeOption.label} · ${preset.iconSizeOption.label} · ${preset.clockStyleOption.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteCustomTheme(preset.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Eliminar tema",
                                    tint = RoseAlert
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Combina fondo, colores, iconos y reloj y guárdalo aquí como tema reutilizable.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary
    )
}

@Composable
private fun ColorSwatchRow(
    swatches: List<AccentColorOption>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(swatches, key = { it.hex }) { swatch ->
            val isSelected = selectedHex.equals(swatch.hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(swatch.color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else ObsidianBorder,
                        shape = CircleShape
                    )
                    .clickable { onSelect(swatch.hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    val checkTint = if (swatch.hex.equals("#F8FAFC", ignoreCase = true)) Color.Black else Color.White
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = swatch.label,
                        tint = checkTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
