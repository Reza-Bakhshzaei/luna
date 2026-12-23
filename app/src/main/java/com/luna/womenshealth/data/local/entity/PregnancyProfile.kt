
package com.luna.womenshealth.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "pregnancy_profiles")
data class PregnancyProfile(
    @PrimaryKey
    val id: Int = 1,

    val lastMenstrualPeriod: LocalDate,

    val dueDate: LocalDate,

    val isActive: Boolean = true,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
)
