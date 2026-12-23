package com.luna.womenshealth.data.repository

import com.luna.womenshealth.data.local.dao.DailyLogDao
import com.luna.womenshealth.data.local.entity.DailyLog
import com.luna.womenshealth.domain.repository.DailyLogRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class DailyLogRepositoryImpl @Inject constructor(
    private val dailyLogDao: DailyLogDao
) : DailyLogRepository {

    override suspend fun saveDailyLog(log: DailyLog) {
        dailyLogDao.insertOrReplace(
            log.copy(updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun updateDailyLog(log: DailyLog) {
        dailyLogDao.update(
            log.copy(updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun deleteDailyLog(log: DailyLog) {
        dailyLogDao.delete(log)
    }

    override suspend fun getDailyLog(date: LocalDate): DailyLog? {
        return dailyLogDao.getByDate(date)
    }

    override fun observeDailyLog(date: LocalDate): Flow<DailyLog?> {
        return dailyLogDao.observeByDate(date)
    }

    override fun observeAllDailyLogs(): Flow<List<DailyLog>> {
        return dailyLogDao.observeAll()
    }

    override fun observeDailyLogsBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyLog>> {
        return dailyLogDao.observeBetween(startDate, endDate)
    }

    override suspend fun getDailyLogCount(): Int {
        return dailyLogDao.getCount()
    }
}