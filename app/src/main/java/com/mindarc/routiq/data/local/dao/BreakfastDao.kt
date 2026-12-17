package com.mindarc.routiq.data.local.dao

import androidx.room.*
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreakfastDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(breakfast: BreakfastEntity)

    @Query("SELECT * FROM breakfast WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): BreakfastEntity?

    @Query("SELECT * FROM breakfast WHERE date = :date LIMIT 1")
    fun getBreakfastForDateFlow(date: String): Flow<BreakfastEntity?>

    @Query("SELECT * FROM breakfast WHERE date LIKE :monthPrefix || '%'")
    fun getBreakfastForMonth(monthPrefix: String): Flow<List<BreakfastEntity>>

    @Query("SELECT * FROM breakfast WHERE date LIKE :monthPrefix || '%'")
    suspend fun getBreakfastForMonthSync(monthPrefix: String): List<BreakfastEntity>

    @Query("SELECT * FROM breakfast")
    fun getAllBreakfast(): Flow<List<BreakfastEntity>>

    @Query("DELETE FROM breakfast WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
