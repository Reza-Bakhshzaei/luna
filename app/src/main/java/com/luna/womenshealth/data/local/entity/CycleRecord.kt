package com.luna.womenshealth.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "cycle_records",
    indices = [
        Index(value = ["startDate"], unique = true)
    ]
)
data class CycleRecord(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val startDate: LocalDate,

    val endDate: LocalDate? = null,

    val flowIntensity: Int? = null,

    val note: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)