package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.R
import com.example.data.local.VaultSecurityState
import com.example.domain.CalculationHistoryItem
import com.example.ui.CalculatorUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepCobalt
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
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

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    securityState: VaultSecurityState,
    onDigitClick: (String) -> Unit,
    onOperatorClick: (String) -> Unit,
    onDecimalClick: () -> Unit,
    onPercentClick: () -> Unit,
    onParenthesisClick: () -> Unit,
    onToggleSignClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    onEqualsClick: () -> Unit,
    onEqualsLongClick: () -> Unit,
    onHistoryItemSelected: (CalculationHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    onRecoverPinWithPassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onResetPinWithoutBackup: () -> Unit
) {
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showRecoveryDialog by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                // Subtle atmospheric glow in deep blue and purple
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.14f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.14f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoyalPurple.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.35f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.35f),
                    radius = size.width * 0.55f
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = if (isWideScreen) 520.dp else maxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Clean normal calculator top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculadora",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary
                    )

                    IconButton(
                        onClick = { showHistory = !showHistory },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("calc_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = if (showHistory) CyberCyan else TextSecondary
                        )
                    }
                }

                // Optional collapsible calculation history
                AnimatedVisibility(
                    visible = showHistory,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    CalculatorHistoryPanel(
                        history = uiState.history,
                        onSelect = {
                            onHistoryItemSelected(it)
                            showHistory = false
                        },
                        onClear = onClearHistory
                    )
                }

                // Display Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (uiState.lastEvaluatedExpression.isNotEmpty()) {
                        Text(
                            text = uiState.lastEvaluatedExpression,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    val mainText = uiState.expression.ifEmpty { "0" }
                    val dynamicSize = when {
                        mainText.length <= 9 -> 50.sp
                        mainText.length <= 14 -> 38.sp
                        else -> 28.sp
                    }

                    Text(
                        text = mainText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = dynamicSize,
                        lineHeight = (dynamicSize.value + 6).sp,
                        color = if (uiState.expression.isEmpty()) TextMuted else TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_display_text")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            when {
                                uiState.errorMessage != null -> {
                                    Text(
                                        text = uiState.errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoseAlert
                                    )
                                }
                                uiState.inlineNotice != null -> {
                                    Text(
                                        text = uiState.inlineNotice,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberCyan,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("calc_inline_notice")
                                    )
                                }
                                uiState.previewResult.isNotEmpty() -> {
                                    Text(
                                        text = "= ${uiState.previewResult}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 22.sp,
                                        color = CyberCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("calc_preview_text")
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onBackspaceClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calc_backspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                contentDescription = stringResource(R.string.cd_backspace),
                                tint = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.65f))
                }

                // Pro 5x4 Circular Phone-Model Keypad
                val keypadMaxWidth = if (isWideScreen) 380.dp else (this@BoxWithConstraints.maxWidth - 32.dp)
                val computedCircleSize = ((keypadMaxWidth - 42.dp) / 4f)
                    .coerceIn(52.dp, if (this@BoxWithConstraints.maxHeight < 680.dp) 62.dp else 76.dp)
                val buttonHeight: Dp = computedCircleSize
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Row 1: AC, ( ), %, ÷
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalcKeyButton(
                            label = "AC",
                            style = CalcKeyStyle.FUNCTION,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_ac"),
                            onClick = onClearClick,
                            onLongClick = {
                                if (securityState.isPinConfigured) {
                                    showRecoveryDialog = true
                                } else {
                                    onEqualsLongClick()
                                }
                            }
                        )
                        CalcKeyButton(
                            label = "( )",
                            style = CalcKeyStyle.FUNCTION,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_parens"),
                            onClick = onParenthesisClick
                        )
                        CalcKeyButton(
                            label = "%",
                            style = CalcKeyStyle.FUNCTION,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_percent"),
                            onClick = onPercentClick
                        )
                        CalcKeyButton(
                            label = "÷",
                            style = CalcKeyStyle.OPERATOR,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_div"),
                            onClick = { onOperatorClick("÷") }
                        )
                    }

                    // Row 2: 7, 8, 9, ×
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("7", "8", "9").forEach { digit ->
                            CalcKeyButton(
                                label = digit,
                                style = CalcKeyStyle.DIGIT,
                                height = buttonHeight,
                                modifier = Modifier
                                    .size(buttonHeight)
                                    .testTag("calc_key_$digit"),
                                onClick = { onDigitClick(digit) }
                            )
                        }
                        CalcKeyButton(
                            label = "×",
                            style = CalcKeyStyle.OPERATOR,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_mul"),
                            onClick = { onOperatorClick("×") }
                        )
                    }

                    // Row 3: 4, 5, 6, -
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("4", "5", "6").forEach { digit ->
                            CalcKeyButton(
                                label = digit,
                                style = CalcKeyStyle.DIGIT,
                                height = buttonHeight,
                                modifier = Modifier
                                    .size(buttonHeight)
                                    .testTag("calc_key_$digit"),
                                onClick = { onDigitClick(digit) }
                            )
                        }
                        CalcKeyButton(
                            label = "-",
                            style = CalcKeyStyle.OPERATOR,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_sub"),
                            onClick = { onOperatorClick("-") }
                        )
                    }

                    // Row 4: 1, 2, 3, +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("1", "2", "3").forEach { digit ->
                            CalcKeyButton(
                                label = digit,
                                style = CalcKeyStyle.DIGIT,
                                height = buttonHeight,
                                modifier = Modifier
                                    .size(buttonHeight)
                                    .testTag("calc_key_$digit"),
                                onClick = { onDigitClick(digit) }
                            )
                        }
                        CalcKeyButton(
                            label = "+",
                            style = CalcKeyStyle.OPERATOR,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_add"),
                            onClick = { onOperatorClick("+") }
                        )
                    }

                    // Row 5: ±, 0, ., =
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalcKeyButton(
                            label = "±",
                            style = CalcKeyStyle.DIGIT,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_sign"),
                            onClick = onToggleSignClick
                        )
                        CalcKeyButton(
                            label = "0",
                            style = CalcKeyStyle.DIGIT,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_0"),
                            onClick = { onDigitClick("0") }
                        )
                        CalcKeyButton(
                            label = ".",
                            style = CalcKeyStyle.DIGIT,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_dot"),
                            onClick = onDecimalClick
                        )
                        CalcKeyButton(
                            label = "=",
                            style = CalcKeyStyle.EQUALS,
                            height = buttonHeight,
                            modifier = Modifier
                                .size(buttonHeight)
                                .testTag("calc_key_equals"),
                            onClick = onEqualsClick,
                            onLongClick = onEqualsLongClick
                        )
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        PinRecoveryDialog(
            hasBackupPassword = securityState.hasBackupPassword,
            onDismiss = { showRecoveryDialog = false },
            onRecover = onRecoverPinWithPassword,
            onResetWithoutBackup = {
                showRecoveryDialog = false
                onResetPinWithoutBackup()
            }
        )
    }
}

private enum class CalcKeyStyle {
    DIGIT, FUNCTION, OPERATOR, EQUALS
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalcKeyButton(
    label: String,
    style: CalcKeyStyle,
    height: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "key_scale"
    )

    val shape = CircleShape
    val backgroundModifier = when (style) {
        CalcKeyStyle.DIGIT -> Modifier
            .background(ObsidianSurfaceVariant, shape)
            .border(1.dp, ObsidianBorder, shape)
        CalcKeyStyle.FUNCTION -> Modifier
            .background(ObsidianElevated, shape)
            .border(1.dp, ElectricBlue.copy(alpha = 0.28f), shape)
        CalcKeyStyle.OPERATOR -> Modifier
            .background(
                Brush.linearGradient(
                    listOf(RoyalPurple.copy(alpha = 0.85f), DeepCobalt.copy(alpha = 0.90f))
                ),
                shape
            )
            .border(1.dp, RoyalPurple.copy(alpha = 0.65f), shape)
        CalcKeyStyle.EQUALS -> Modifier
            .background(
                Brush.linearGradient(listOf(ElectricBlue, CyberCyan)),
                shape
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
    }

    val textColor = when (style) {
        CalcKeyStyle.DIGIT -> TextPrimary
        CalcKeyStyle.FUNCTION -> CyberCyan
        CalcKeyStyle.OPERATOR -> Color.White
        CalcKeyStyle.EQUALS -> Color.White
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(backgroundModifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = CyberCyan.copy(alpha = 0.25f)),
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = onLongClick?.let { cb ->
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        cb()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (style == CalcKeyStyle.EQUALS || style == CalcKeyStyle.OPERATOR) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            fontSize = if (label.length > 2) 18.sp else 24.sp,
            color = textColor
        )
    }
}

@Composable
private fun CalculatorHistoryPanel(
    history: List<CalculationHistoryItem>,
    onSelect: (CalculationHistoryItem) -> Unit,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historial reciente",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Limpiar historial",
                            modifier = Modifier.size(16.dp),
                            tint = CyberCyan
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Limpiar", color = CyberCyan)
                    }
                }
            }

            if (history.isEmpty()) {
                Text(
                    text = "Tus cálculos aparecerán aquí.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(history) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(item) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.expression,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "= ${item.result}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }
        }
    }
}



@Composable
private fun PinRecoveryDialog(
    hasBackupPassword: Boolean,
    onDismiss: () -> Unit,
    onRecover: (String, String, (Boolean, String) -> Unit) -> Unit,
    onResetWithoutBackup: () -> Unit
) {
    var backupPwd by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Recuperar acceso privado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!hasBackupPassword) {
                    Text(
                        text = "Si olvidaste tu PIN y no configuraste una contraseña de respaldo, puedes restablecer el PIN para crear uno nuevo en la calculadora (tus aplicaciones instaladas en el teléfono no se borran).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        text = "Ingresa tu contraseña de respaldo local para definir un nuevo PIN.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = backupPwd,
                        onValueChange = { backupPwd = it },
                        label = { Text("Contraseña de respaldo") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it },
                        label = { Text("Nuevo PIN (4–8 dígitos)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (statusMessage != null) {
                    Text(
                        text = statusMessage.orEmpty(),
                        color = if (isError) RoseAlert else CyberCyan,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            if (hasBackupPassword) {
                Button(
                    onClick = {
                        onRecover(backupPwd, newPin) { ok, msg ->
                            isError = !ok
                            statusMessage = msg
                            if (ok) onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Restablecer PIN")
                }
            } else {
                Button(
                    onClick = onResetWithoutBackup,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Crear nuevo PIN")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}

@Composable
fun vaultTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricBlue,
    unfocusedBorderColor = ObsidianBorder,
    focusedLabelColor = CyberCyan,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = CyberCyan
)
