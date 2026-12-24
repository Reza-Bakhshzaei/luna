
package com.luna.womenshealth.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.luna.womenshealth.data.local.entity.PregnancyAppointment

@Dao
interface PregnancyAppointmentDao {

    @Query(
        "SELECT * FROM pregnancy_appointments ORDER BY date ASC"
    )
    fun observeAll(): Flow<List<PregnancyAppointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        appointment: PregnancyAppointment
    ): Long

    @Delete
    suspend fun delete(
        appointment: PregnancyAppointment
    )

    @Update
    suspend fun update(appointment: PregnancyAppointment)
}
