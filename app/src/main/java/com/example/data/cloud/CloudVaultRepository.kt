package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.VaultAppEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudVaultRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para usar la base segura en la nube.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "La sesión activa cambió; operación cancelada por seguridad." }
        }
        return uid
    }

    fun observeHiddenApps(userId: String): Flow<List<CloudHiddenApp>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/hidden_apps"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("hidden_apps")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudHiddenApp::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<CloudHiddenApp> { it.pinned }
                            .thenByDescending { it.updatedAt?.seconds ?: 0L }
                            .thenBy { it.appName.lowercase() }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOrSyncHiddenApp(
        userId: String,
        app: VaultAppEntity,
        hideMode: HideProtectionMode,
        deviceBrand: String
    ): Result<Unit> {
        val safeDocId = toSafeFirestoreDocId(app.packageName)
        val docPath = "users/$userId/hidden_apps/$safeDocId"
        return try {
            val uid = requireUserId(userId)
            val cleanPackage = app.packageName.trim()
            val cleanName = app.appName.trim().take(120)
            val cleanCategory = app.categoryLabel.trim().ifBlank { "General" }.take(60)
            val cleanBrand = deviceBrand.trim().take(80)
            val safeLaunchCount = app.launchCount.coerceIn(0, 1_000_000).toLong()

            require(cleanPackage.length in 3..180) { "Nombre de paquete inválido." }
            require(cleanName.length in 1..120) { "Nombre de app inválido." }
            require(cleanCategory.length in 1..60) { "Categoría inválida." }

            val docRef = db.collection("users")
                .document(uid)
                .collection("hidden_apps")
                .document(safeDocId)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "packageName" to cleanPackage,
                    "appName" to cleanName,
                    "categoryLabel" to cleanCategory,
                    "pinned" to app.isPinned,
                    "hideMode" to hideMode.wireValue,
                    "deviceBrand" to cleanBrand,
                    "launchCount" to safeLaunchCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "appName" to cleanName,
                    "categoryLabel" to cleanCategory,
                    "pinned" to app.isPinned,
                    "hideMode" to hideMode.wireValue,
                    "deviceBrand" to cleanBrand,
                    "launchCount" to safeLaunchCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAllHiddenApps(
        userId: String,
        apps: List<VaultAppEntity>,
        hideMode: HideProtectionMode,
        deviceBrand: String
    ): Result<Int> {
        return try {
            var synced = 0
            for (app in apps) {
                val result = saveOrSyncHiddenApp(
                    userId = userId,
                    app = app,
                    hideMode = hideMode,
                    deviceBrand = deviceBrand
                )
                if (result.isFailure) {
                    return Result.failure(result.exceptionOrNull() ?: IllegalStateException("Error al sincronizar"))
                }
                synced++
            }
            Result.success(synced)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePinned(
        userId: String,
        packageName: String,
        pinned: Boolean
    ): Result<Unit> {
        val safeDocId = toSafeFirestoreDocId(packageName)
        val docPath = "users/$userId/hidden_apps/$safeDocId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users")
                .document(uid)
                .collection("hidden_apps")
                .document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHiddenApp(
        userId: String,
        packageName: String
    ): Result<Unit> {
        val safeDocId = toSafeFirestoreDocId(packageName)
        val docPath = "users/$userId/hidden_apps/$safeDocId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users")
                .document(uid)
                .collection("hidden_apps")
                .document(safeDocId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
