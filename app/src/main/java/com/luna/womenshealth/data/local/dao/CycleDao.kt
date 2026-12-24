package com.luna.womenshealth.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.luna.womenshealth.data.local.entity.CycleRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(cycle: CycleRecord): Long

    @Update
    suspend fun update(cycle: CycleRecord)

    @Delete
    suspend fun delete(cycle: CycleRecord)

    @Query(
        """
        SELECT * FROM cycle_records
        ORDER BY startDate DESC
        """
    )
    fun observeAll(): Flow<List<CycleRecord>>

}