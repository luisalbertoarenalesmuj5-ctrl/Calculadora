package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultAppDao {
    @Query("SELECT * FROM vault_apps ORDER BY isPinned DESC, addedAt DESC")
    fun observeAllVaultApps(): Flow<List<VaultAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVaultApp(app: VaultAppEntity)

    @Query("DELETE FROM vault_apps WHERE packageName = :packageName")
    suspend fun removeVaultApp(packageName: String)

    @Query("UPDATE vault_apps SET launchCount = launchCount + 1, lastLaunchedAt = :timestamp WHERE packageName = :packageName")
    suspend fun recordLaunch(packageName: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE vault_apps SET isPinned = :pinned WHERE packageName = :packageName")
    suspend fun setPinned(packageName: String, pinned: Boolean)
}
