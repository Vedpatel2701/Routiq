package com.mindarc.routiq.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breakfast")
data class BreakfastEntity(
    @PrimaryKey
    val date: String, // yyyy-MM-dd
    val status: String, // YES, NO, LEAVE
    val isLocked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
