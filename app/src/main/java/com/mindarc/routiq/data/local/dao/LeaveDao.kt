package com.mindarc.routiq.data.local.dao

import androidx.room.*
import com.mindarc.routiq.data.local.entity.LeaveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaveDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(leave: LeaveEntity): Long

    @Query("SELECT * FROM leaves WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LeaveEntity?

    @Query("SELECT * FROM leaves ORDER BY startDate DESC, startTime DESC")
    fun getAllLeaves(): Flow<List<LeaveEntity>>

    @Query("SELECT * FROM leaves ORDER BY startDate DESC, startTime DESC")
    suspend fun getAllLeavesSync(): List<LeaveEntity>

    @Query("DELETE FROM leaves WHERE id = :id")
    suspend fun deleteById(id: Long)
}
