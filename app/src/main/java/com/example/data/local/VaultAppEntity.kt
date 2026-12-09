package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_apps")
data class VaultAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val categoryLabel: String,
    val addedAt: Long = System.currentTimeMillis(),
    val launchCount: Int = 0,
    val lastLaunchedAt: Long? = null,
    val isPinned: Boolean = false,
    val folderId: String? = null,
    val sortOrder: Int = 0
)
