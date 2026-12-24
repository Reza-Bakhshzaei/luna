
package com.luna.womenshealth.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "pregnancy_appointments")
data class PregnancyAppointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val createdAt: Long = System.currentTimeMillis()
)
