package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class VaultRepository(
    private val vaultAppDao: VaultAppDao,
    private val vaultFolderDao: VaultFolderDao? = null
) {
    val vaultApps: Flow<List<VaultAppEntity>> = vaultAppDao.observeAllVaultApps()
    val vaultFolders: Flow<List<VaultFolderEntity>> =
        vaultFolderDao?.observeAllFolders() ?: kotlinx.coroutines.flow.flowOf(emptyList())

    suspend fun importApp(app: VaultAppEntity) {
        val existing = vaultAppDao.getVaultAppByPackage(app.packageName)
        if (existing != null) {
            vaultAppDao.upsertVaultApp(
                app.copy(
                    addedAt = existing.addedAt,
                    launchCount = existing.launchCount,
                    lastLaunchedAt = existing.lastLaunchedAt,
                    isPinned = existing.isPinned,
                    folderId = existing.folderId,
                    sortOrder = existing.sortOrder
                )
            )
        } else {
            val nextOrder = vaultAppDao.getMaxSortOrder() + 1
            vaultAppDao.upsertVaultApp(app.copy(sortOrder = nextOrder))
        }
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

    suspend fun assignAppToFolder(packageName: String, folderId: String?) {
        vaultAppDao.setFolderId(packageName, folderId)
    }

    suspend fun moveAppOrder(packageName: String, delta: Int, visibleList: List<VaultAppEntity>? = null) {
        val allApps = visibleList ?: vaultAppDao.observeAllVaultApps().first()
        val mutable = allApps.toMutableList()
        val currentIndex = mutable.indexOfFirst { it.packageName == packageName }
        if (currentIndex == -1) return
        val targetIndex = (currentIndex + delta).coerceIn(0, mutable.lastIndex)
        if (targetIndex == currentIndex) return
        val item = mutable.removeAt(currentIndex)
        mutable.add(targetIndex, item)
        vaultAppDao.applyOrder(mutable.map { it.packageName })
    }

    suspend fun createFolder(name: String, accentHex: String = "#38BDF8"): VaultFolderEntity? {
        val dao = vaultFolderDao ?: return null
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val nextOrder = dao.getMaxFolderSortOrder() + 1
        val folder = VaultFolderEntity(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            accentHex = accentHex,
            sortOrder = nextOrder
        )
        dao.upsertFolder(folder)
        return folder
    }

    suspend fun renameFolder(folderId: String, newName: String, accentHex: String) {
        val dao = vaultFolderDao ?: return
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        dao.updateFolder(folderId, trimmed, accentHex)
    }

    suspend fun deleteFolder(folderId: String) {
        vaultAppDao.clearFolderAssignment(folderId)
        vaultFolderDao?.deleteFolder(folderId)
    }
}
