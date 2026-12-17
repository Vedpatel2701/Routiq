package com.mindarc.routiq.data.local.dao

import androidx.room.*
import com.mindarc.routiq.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(attendance: AttendanceEntity): Long

    @Query("SELECT * FROM attendance WHERE date = :date AND session = :session LIMIT 1")
    suspend fun getByDateAndSession(date: String, session: String): AttendanceEntity?

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE date LIKE :monthPrefix || '%'")
    fun getAttendanceForMonth(monthPrefix: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE date LIKE :monthPrefix || '%'")
    suspend fun getAttendanceForMonthSync(monthPrefix: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attendance WHERE date = :date AND session = :session")
    suspend fun deleteByDateAndSession(date: String, session: String)
}
