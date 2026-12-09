package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultAppDao {
    @Query("SELECT * FROM vault_apps ORDER BY isPinned DESC, sortOrder ASC, addedAt DESC")
    fun observeAllVaultApps(): Flow<List<VaultAppEntity>>

    @Query("SELECT * FROM vault_apps WHERE packageName = :packageName LIMIT 1")
    suspend fun getVaultAppByPackage(packageName: String): VaultAppEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM vault_apps")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVaultApp(app: VaultAppEntity)

    @Query("DELETE FROM vault_apps WHERE packageName = :packageName")
    suspend fun removeVaultApp(packageName: String)

    @Query("UPDATE vault_apps SET launchCount = launchCount + 1, lastLaunchedAt = :timestamp WHERE packageName = :packageName")
    suspend fun recordLaunch(packageName: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE vault_apps SET isPinned = :pinned WHERE packageName = :packageName")
    suspend fun setPinned(packageName: String, pinned: Boolean)

    @Query("UPDATE vault_apps SET folderId = :folderId WHERE packageName = :packageName")
    suspend fun setFolderId(packageName: String, folderId: String?)

    @Query("UPDATE vault_apps SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderAssignment(folderId: String)

    @Query("UPDATE vault_apps SET sortOrder = :sortOrder WHERE packageName = :packageName")
    suspend fun updateSortOrder(packageName: String, sortOrder: Int)

    @Transaction
    suspend fun applyOrder(orderedPackageNames: List<String>) {
        orderedPackageNames.forEachIndexed { index, packageName ->
            updateSortOrder(packageName, index)
        }
    }
}
