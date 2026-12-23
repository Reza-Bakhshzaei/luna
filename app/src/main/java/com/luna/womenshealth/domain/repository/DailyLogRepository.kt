package com.luna.womenshealth.domain.repository

import com.luna.womenshealth.data.local.entity.DailyLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface DailyLogRepository {

    suspend fun saveDailyLog(log: DailyLog)

    suspend fun updateDailyLog(log: DailyLog)

    suspend fun deleteDailyLog(log: DailyLog)

    suspend fun getDailyLog(date: LocalDate): DailyLog?

    fun observeDailyLog(date: LocalDate): Flow<DailyLog?>

    fun observeAllDailyLogs(): Flow<List<DailyLog>>

    fun observeDailyLogsBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyLog>>

    suspend fun getDailyLogCount(): Int
}