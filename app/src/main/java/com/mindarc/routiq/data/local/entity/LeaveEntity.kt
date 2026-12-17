package com.mindarc.routiq.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaves")
data class LeaveEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startDate: String, // yyyy-MM-dd
    val startTime: String, // HH:mm
    val endDate: String,   // yyyy-MM-dd
    val endTime: String,   // HH:mm
    val reason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
