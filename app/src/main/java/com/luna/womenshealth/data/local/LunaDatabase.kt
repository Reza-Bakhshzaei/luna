
package com.luna.womenshealth.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.luna.womenshealth.data.local.converter.DateConverters
import com.luna.womenshealth.data.local.dao.CycleDao
import com.luna.womenshealth.data.local.dao.DailyLogDao
import com.luna.womenshealth.data.local.dao.PregnancyDao
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.data.local.entity.DailyLog
import com.luna.womenshealth.data.local.entity.PregnancyProfile

@Database(
    entities = [
        CycleRecord::class,
        DailyLog::class,
        PregnancyProfile::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(DateConverters::class)
abstract class LunaDatabase : RoomDatabase() {

    abstract fun cycleDao(): CycleDao

    abstract fun dailyLogDao(): DailyLogDao

    abstract fun pregnancyDao(): PregnancyDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pregnancy_profiles (
                        id INTEGER NOT NULL,
                        lastMenstrualPeriod INTEGER NOT NULL,
                        dueDate INTEGER NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
