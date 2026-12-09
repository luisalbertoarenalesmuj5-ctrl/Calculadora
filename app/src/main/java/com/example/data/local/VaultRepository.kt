package com.example.data.local

import kotlinx.coroutines.flow.Flow

class VaultRepository(private val vaultAppDao: VaultAppDao) {
    val vaultApps: Flow<List<VaultAppEntity>> = vaultAppDao.observeAllVaultApps()

    suspend fun importApp(app: VaultAppEntity) {
        vaultAppDao.upsertVaultApp(app)
    }

    suspend fun removeApp(packageName: String) {
        vaultAppDao.removeVaultApp(packageName)
    }

    suspend fun recordLaunch(packageName: String) {
        vaultAppDao.recordLaunch(packageName)
    }

    suspend fun setPinned(packageName: String, pinned: Boolean) {
        vaultAppDao.setPinned(packageName, pinned)
    }
}
