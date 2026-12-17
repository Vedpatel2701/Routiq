package com.mindarc.routiq.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["date", "session"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // yyyy-MM-dd
    val session: String, // MORNING or EVENING
    val status: String, // PRESENT, ABSENT, LEAVE
    val note: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
