package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultFolderDao {
    @Query("SELECT * FROM vault_folders ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllFolders(): Flow<List<VaultFolderEntity>>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM vault_folders")
    suspend fun getMaxFolderSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: VaultFolderEntity)

    @Query("UPDATE vault_folders SET name = :name, accentHex = :accentHex WHERE id = :folderId")
    suspend fun updateFolder(folderId: String, name: String, accentHex: String)

    @Query("DELETE FROM vault_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)
}
