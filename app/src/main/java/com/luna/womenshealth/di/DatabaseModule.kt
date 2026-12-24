
package com.luna.womenshealth.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.luna.womenshealth.data.local.LunaDatabase
import com.luna.womenshealth.data.local.dao.CycleDao
import com.luna.womenshealth.data.local.dao.DailyLogDao
import com.luna.womenshealth.data.local.dao.PregnancyAppointmentDao
import com.luna.womenshealth.data.local.dao.PregnancyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS daily_logs (
                date INTEGER NOT NULL,
                bleedingIntensity TEXT,
                symptoms TEXT NOT NULL,
                mood TEXT,
                energyLevel INTEGER,
                sleepQuality INTEGER,
                note TEXT,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(date)
            )
            """.trimIndent()
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideLunaDatabase(
        @ApplicationContext context: Context
    ): LunaDatabase {
        return Room.databaseBuilder(
            context,
            LunaDatabase::class.java,
            "luna_database"
        )
            .addMigrations(
                MIGRATION_1_2,
                LunaDatabase.MIGRATION_2_3,
                LunaDatabase.MIGRATION_3_4
            )
            .build()
    }

    @Provides
    fun provideCycleDao(
        database: LunaDatabase
    ): CycleDao {
        return database.cycleDao()
    }

    @Provides
    fun provideDailyLogDao(
        database: LunaDatabase
    ): DailyLogDao {
        return database.dailyLogDao()
    }

    @Provides
    fun providePregnancyDao(
        database: LunaDatabase
    ): PregnancyDao {
        return database.pregnancyDao()
    }

    @Provides
    fun providePregnancyAppointmentDao(
        database: LunaDatabase
    ): PregnancyAppointmentDao {
        return database.pregnancyAppointmentDao()
    }
}
