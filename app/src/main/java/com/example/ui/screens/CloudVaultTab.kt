package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.cloud.CloudHiddenApp
import com.example.data.cloud.CloudVaultRepository
import com.example.data.cloud.attemptAutoSignIn
import com.example.data.cloud.authStateFlow
import com.example.data.cloud.onGoogleSignInClicked
import com.example.data.cloud.signOutGoogleCloud
import com.example.data.device.DeviceRuntimeProfile
import com.example.data.device.PrivateLauncherStatus
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultRepository
import com.example.ui.CloudVaultUiState
import com.example.ui.CloudVaultViewModel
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
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CloudVaultTab(
    localApps: List<VaultAppEntity>,
    privateLauncherStatus: PrivateLauncherStatus,
    deviceProfile: DeviceRuntimeProfile,
    isAppInstalled: (String) -> Boolean,
    onShowMessage: (String) -> Unit,
    onRefreshVisibility: () -> Unit
) {
    val context = LocalContext.current
    val auth = remember(context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            Firebase.auth
        } catch (_: Exception) {
            null
        }
    }

    if (auth == null) {
        CloudUnavailableCard()
        return
    }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        CloudVaultAuthGateScreen(
            localAppsCount = localApps.size,
            onAuthError = onShowMessage,
            onAuthSuccess = {
                onShowMessage("Base segura conectada con tu cuenta de Google.")
            }
        )
    } else {
        key(user.uid) {
            CloudVaultAuthenticatedContent(
                user = user,
                localApps = localApps,
                privateLauncherStatus = privateLauncherStatus,
                deviceProfile = deviceProfile,
                isAppInstalled = isAppInstalled,
                onShowMessage = onShowMessage,
                onRefreshVisibility = onRefreshVisibility
            )
        }
    }
}

@Composable
private fun CloudUnavailableCard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Base segura en la nube no disponible",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Tus aplicaciones siguen protegidas en la base local del dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CloudVaultAuthGateScreen(
    localAppsCount: Int,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cloud_vault_auth_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            ElectricBlue.copy(alpha = 0.28f),
                                            RoyalPurple.copy(alpha = 0.28f)
                                        )
                                    )
                                )
                                .border(1.dp, CyberCyan.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = stringResource(R.string.cd_cloud_vault),
                                tint = CyberCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Base Segura para tus Apps",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "$localAppsCount ${if (localAppsCount == 1) "app local lista" else "apps locales listas"} para respaldar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberCyan
                            )
                        }
                    }

                    Text(
                        text = "Guarda la lista de aplicaciones ocultas en tu base de datos privada en la nube asociada únicamente a tu cuenta de Google. Así no perderás tu bóveda si cambias de teléfono o reinstalas la calculadora.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceVariant,
                        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = EmeraldSafe,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Acceso privado exclusivo con tu UID. La calculadora normal permanece intacta en la entrada sin mostrar cuentas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    onAuthError(msg)
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isSigningIn = false
                                }
                            )
                        },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("cloud_google_signin_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Outlined.VerifiedUser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Conectar base segura con Google")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudVaultAuthenticatedContent(
    user: FirebaseUser,
    localApps: List<VaultAppEntity>,
    privateLauncherStatus: PrivateLauncherStatus,
    deviceProfile: DeviceRuntimeProfile,
    isAppInstalled: (String) -> Boolean,
    onShowMessage: (String) -> Unit,
    onRefreshVisibility: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val cloudViewModel: CloudVaultViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val cloudRepo = CloudVaultRepository(firestore)
                val localRepo = VaultRepository(VaultDatabase.getInstance(app).vaultAppDao())
                CloudVaultViewModel(
                    cloudRepository = cloudRepo,
                    localRepository = localRepo,
                    currentUserId = user.uid
                )
            }
        }
    )

    val cloudState by cloudViewModel.cloudAppsState.collectAsStateWithLifecycle()
    val isBusy by cloudViewModel.isBusy.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cloud_vault_authenticated_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Base Segura Activa",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldSafe
                            )
                            Text(
                                text = user.email ?: user.displayName ?: "Cuenta Google conectada",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                signOutGoogleCloud(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        onShowMessage("Sesión de respaldo cerrada.")
                                    }
                                )
                            },
                            modifier = Modifier.testTag("cloud_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = stringResource(R.string.cd_sign_out_cloud),
                                tint = TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                cloudViewModel.syncLocalAppsToCloud(
                                    localApps = localApps,
                                    isPrivateLauncherDefault = privateLauncherStatus.isDefaultHome,
                                    deviceBrand = deviceProfile.manufacturer.ifBlank { deviceProfile.brand }
                                ) { _, msg ->
                                    onShowMessage(msg)
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_sync_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudUpload,
                                contentDescription = stringResource(R.string.cd_sync_cloud_vault),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar (${localApps.size})")
                        }

                        val cloudList = (cloudState as? CloudVaultUiState.Success)?.apps.orEmpty()
                        OutlinedButton(
                            onClick = {
                                cloudViewModel.restoreCloudAppsToLocal(cloudList) { ok, msg ->
                                    onShowMessage(msg)
                                    if (ok) onRefreshVisibility()
                                }
                            },
                            enabled = !isBusy && cloudList.isNotEmpty(),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_restore_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = stringResource(R.string.cd_restore_cloud_vault),
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restaurar", color = CyberCyan)
                        }
                    }
                }
            }
        }

        when (val state = cloudState) {
            is CloudVaultUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CyberCyan)
                    }
                }
            }

            is CloudVaultUiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Error al leer la base segura",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoseAlert
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            is CloudVaultUiState.Success -> {
                if (state.apps.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudSync,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Sin apps respaldadas todavía",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Pulsa \"Guardar\" para almacenar en tu base segura las apps que tienes ocultas en este teléfono.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.apps, key = { it.id.ifBlank { it.packageName } }) { cloudApp ->
                        CloudHiddenAppCard(
                            app = cloudApp,
                            installedLocally = isAppInstalled(cloudApp.packageName),
                            onDeleteFromCloud = {
                                cloudViewModel.removeCloudApp(
                                    packageName = cloudApp.packageName,
                                    appName = cloudApp.appName
                                ) { _, msg ->
                                    onShowMessage(msg)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudHiddenAppCard(
    app: CloudHiddenApp,
    installedLocally: Boolean,
    onDeleteFromCloud: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val updatedText = remember(app.updatedAt, app.createdAt) {
        val ts = app.updatedAt ?: app.createdAt
        if (ts != null) dateFormat.format(ts.toDate()) else "Guardada ahora"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianElevated
                    ) {
                        Text(
                            text = app.protectionMode().displayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (installedLocally) {
                            EmeraldSafe.copy(alpha = 0.14f)
                        } else {
                            AmberNotice.copy(alpha = 0.14f)
                        }
                    ) {
                        Text(
                            text = if (installedLocally) "Instalada" else "Falta instalar",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (installedLocally) EmeraldSafe else AmberNotice,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Respaldo: $updatedText" + if (app.deviceBrand.isNotBlank()) " · ${app.deviceBrand}" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            IconButton(onClick = onDeleteFromCloud) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Eliminar respaldo en la nube",
                    tint = RoseAlert.copy(alpha = 0.85f)
                )
            }
        }
    }
}
