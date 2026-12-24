package com.luna.womenshealth.di

import com.luna.womenshealth.data.repository.CycleRepositoryImpl
import com.luna.womenshealth.data.repository.DailyLogRepositoryImpl
import com.luna.womenshealth.data.repository.PregnancyRepositoryImpl
import com.luna.womenshealth.data.repository.PregnancyAppointmentRepositoryImpl
import com.luna.womenshealth.domain.repository.CycleRepository
import com.luna.womenshealth.domain.repository.DailyLogRepository
import com.luna.womenshealth.domain.repository.PregnancyRepository
import com.luna.womenshealth.domain.repository.PregnancyAppointmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCycleRepository(
        implementation: CycleRepositoryImpl
    ): CycleRepository

    @Binds
    @Singleton
    abstract fun bindDailyLogRepository(
        implementation: DailyLogRepositoryImpl
    ): DailyLogRepository

    @Binds
    @Singleton
    abstract fun bindPregnancyRepository(
        implementation: PregnancyRepositoryImpl
    ): PregnancyRepository

    @Binds
    @Singleton
    abstract fun bindPregnancyAppointmentRepository(
        implementation: PregnancyAppointmentRepositoryImpl
    ): PregnancyAppointmentRepository
}