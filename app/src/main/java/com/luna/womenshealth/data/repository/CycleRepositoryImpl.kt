package com.luna.womenshealth.data.repository

import com.luna.womenshealth.data.local.dao.CycleDao
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CycleRepositoryImpl @Inject constructor(
    private val cycleDao: CycleDao
) : CycleRepository {

    override fun observeAllCycles(): Flow<List<CycleRecord>> {
        return cycleDao.observeAll()
    }

    override suspend fun getCycleById(id: Long): CycleRecord? {
        return cycleDao.getById(id)
    }

    override suspend fun getLatestCycle(): CycleRecord? {
        return cycleDao.getLatest()
    }

    override suspend fun insertCycle(cycle: CycleRecord): Long {
        return cycleDao.insert(cycle)
    }

    override suspend fun updateCycle(cycle: CycleRecord) {
        cycleDao.update(cycle)
    }

    override suspend fun deleteCycle(cycle: CycleRecord) {
        cycleDao.delete(cycle)
    }

    override suspend fun getCycleCount(): Int {
        return cycleDao.getCount()
    }
}