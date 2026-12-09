package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.device.DeviceCompatibilityStatus
import com.example.data.device.DeviceRuntimeProfile
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.device.OemCompatibilityEntry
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
fun CompatibilityTab(
    deviceProfile: DeviceRuntimeProfile,
    oemCatalog: List<OemCompatibilityEntry>
) {
    val context = LocalContext.current
    var expandedOemId by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Device Compatibility Analyzer
        item {
            DeviceStatusCard(
                profile = deviceProfile,
                onOpenSecuritySettings = {
                    if (!OemCompatibilityAnalyzer.openSystemSecuritySettings(context)) {
                        Toast.makeText(context, "No se pudo abrir Ajustes de seguridad.", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenAppSettings = {
                    if (!OemCompatibilityAnalyzer.openManageApplicationsSettings(context)) {
                        Toast.makeText(context, "No se pudo abrir Ajustes de aplicaciones.", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        // 2. Android System Limitations Explanation
        item {
            AndroidLimitationsCard()
        }

        // 3. Permissions Transparency Card
        item {
            PermissionsTransparencyCard()
        }

        // 4. Target OEM Matrix Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Compatibilidad por fabricante",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Compatible desde Android 8.0 hasta versiones recientes. Toca cada marca para ver su integración recomendada (Samsung excluido).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        items(oemCatalog, key = { it.id }) { oem ->
            val isExpanded = expandedOemId == oem.id
            OemCompatibilityCard(
                entry = oem,
                isExpanded = isExpanded,
                onToggle = {
                    expandedOemId = if (isExpanded) null else oem.id
                }
            )
        }

        // Explicit Samsung Exclusion Notice
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RoseAlert.copy(alpha = 0.09f),
                border = androidx.compose.foundation.BorderStroke(1.dp, RoseAlert.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Block,
                        contentDescription = null,
                        tint = RoseAlert
                    )
                    Text(
                        text = "Alcance de marcas: Los dispositivos Samsung no están incluidos como objetivo ni soportan guías de integración OEM en Calculator Vault Pro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceStatusCard(
    profile: DeviceRuntimeProfile,
    onOpenSecuritySettings: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    val (accentColor, statusIcon, statusTag) = when (profile.status) {
        DeviceCompatibilityStatus.SUPPORTED_TARGET_OEM ->
            Triple(EmeraldSafe, Icons.Outlined.CheckCircle, "FABRICANTE OBJETIVO COMPATIBLE")
        DeviceCompatibilityStatus.SUPPORTED_GENERIC_ANDROID ->
            Triple(CyberCyan, Icons.Outlined.Android, "ANDROID COMPATIBLE")
        DeviceCompatibilityStatus.EXCLUDED_SAMSUNG ->
            Triple(RoseAlert, Icons.Outlined.Block, "SAMSUNG EXCLUIDO")
        DeviceCompatibilityStatus.UNSUPPORTED_OLD_ANDROID ->
            Triple(AmberNotice, Icons.Outlined.WarningAmber, "ANDROID < 8.0")
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_compatibility_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(statusIcon, contentDescription = null, tint = accentColor)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                    Text(
                        text = profile.matchedProfileTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianElevated)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DeviceMetric("Marca", profile.manufacturer.ifBlank { "-" })
                DeviceMetric("Modelo", profile.model.ifBlank { "-" })
                DeviceMetric("Sistema", "${profile.androidVersionName} (API ${profile.sdkInt})")
            }

            Text(
                text = profile.statusSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenSecuritySettings,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Seguridad sistema", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenAppSettings,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apps sistema", color = TextPrimary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun DeviceMetric(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}

@Composable
private fun AndroidLimitationsCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = RoyalPurple)
                Text(
                    text = "Limitaciones reales de Android (8 a 15+)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            Text(
                text = "Por arquitectura de seguridad de Android (aislamiento de aplicaciones), ninguna aplicación estándar puede eliminar ni ocultar por la fuerza los iconos de otras apps en el lanzador principal sin privilegios de sistema, Root o administrador empresarial (Device Owner).",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Cómo protege Calculator Vault Pro tu privacidad:",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan
                )
                BulletLine("Disfraza el acceso detrás de una calculadora real funcional con PIN local.")
                BulletLine("Alternativa universal compatible (Modo Lanzador Privado): reemplaza opcionalmente el cajón de aplicaciones para ocultar de inmediato los iconos importados sin root.")
                BulletLine("Nunca elimina, desinstala ni modifica los archivos de tus aplicaciones originales.")
                BulletLine("Te guía paso a paso al ajuste nativo de tu fabricante (Xiaomi, Redmi, Motorola, Huawei, Honor, OPPO, Realme, Vivo, Tecno e Infinix) si prefieres mantener tu lanzador original.")
            }
        }
    }
}

@Composable
private fun PermissionsTransparencyCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = EmeraldSafe)
                Text(
                    text = "Transparencia de permisos y cero recopilación",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            BulletLine("Consulta de lanzador (<queries> MAIN/LAUNCHER): Solo se usa localmente en tu dispositivo para detectar las apps instaladas compatibles que puedes importar.")
            BulletLine("Sin permiso de Internet: La aplicación no tiene acceso a red, lo que garantiza que no recopila información personal ni contraseñas.")
            BulletLine("Sin permisos invasivos: No solicitamos cámara, ubicación, contactos ni acceso amplio al almacenamiento.")
        }
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(text = "•", color = CyberCyan, fontWeight = FontWeight.Bold)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun OemCompatibilityCard(
    entry: OemCompatibilityEntry,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isExpanded) ElectricBlue.copy(alpha = 0.6f) else ObsidianBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.manufacturerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldSafe.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = entry.minAndroidVersion,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSafe,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${entry.systemUiName} · ${entry.nativeHideFeatureName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer guía" else "Expandir guía",
                    tint = CyberCyan
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(ElectricBlue, RoyalPurple))
                            )
                    )
                    entry.integrationSteps.forEachIndexed { index, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberCyan
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
