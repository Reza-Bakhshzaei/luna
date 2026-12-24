
package com.luna.womenshealth.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.luna.womenshealth.feature.pregnancy.PregnancyAppointment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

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

    @Query(
        "SELECT * FROM pregnancy_appointments WHERE date >= :today ORDER BY date ASC"
    )
    fun observeUpcoming(
        today: LocalDate
    ): Flow<List<PregnancyAppointment>>

    @Query(
        "DELETE FROM pregnancy_appointments WHERE id = :id"
    )
    suspend fun deleteById(id: Long)

    @Update
    suspend fun update(appointment: PregnancyAppointment)
}
