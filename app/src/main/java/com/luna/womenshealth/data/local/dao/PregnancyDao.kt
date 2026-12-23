
package com.luna.womenshealth.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.luna.womenshealth.data.local.entity.PregnancyProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface PregnancyDao {

    @Query("SELECT * FROM pregnancy_profiles WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<PregnancyProfile?>

    @Query("SELECT * FROM pregnancy_profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): PregnancyProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: PregnancyProfile)

    @Query("""
        UPDATE pregnancy_profiles
        SET isActive = :isActive,
            updatedAt = :updatedAt
        WHERE id = 1
    """)
    suspend fun updateActiveStatus(
        isActive: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM pregnancy_profiles WHERE id = 1")
    suspend fun deleteProfile()
}
