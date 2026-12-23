
package com.luna.womenshealth.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.luna.womenshealth.data.local.entity.DailyLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(log: DailyLog)

    @Update
    suspend fun update(log: DailyLog)

    @Delete
    suspend fun delete(log: DailyLog)

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: LocalDate): DailyLog?

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    fun observeByDate(date: LocalDate): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun observeAll(): Flow<List<DailyLog>>

    @Query("""
        SELECT * FROM daily_logs
        WHERE date BETWEEN :startDate AND :endDate
        ORDER BY date DESC
    """)
    fun observeBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyLog>>

    @Query("SELECT COUNT(*) FROM daily_logs")
    suspend fun getCount(): Int
}
