
package com.luna.womenshealth.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey
    val date: LocalDate,

    val bleedingIntensity: String? = null,
    val symptoms: String = "",
    val mood: String? = null,
    val energyLevel: Int? = null,
    val sleepQuality: Int? = null,
    val note: String? = null,

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
