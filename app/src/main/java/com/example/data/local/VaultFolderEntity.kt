package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_folders")
data class VaultFolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val accentHex: String = "#38BDF8",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
