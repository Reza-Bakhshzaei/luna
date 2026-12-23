
package com.luna.womenshealth.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.luna.womenshealth.data.local.converter.DateConverters
import com.luna.womenshealth.data.local.dao.CycleDao
import com.luna.womenshealth.data.local.dao.DailyLogDao
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.data.local.entity.DailyLog

@Database(
    entities = [
        CycleRecord::class,
        DailyLog::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(DateConverters::class)
abstract class LunaDatabase : RoomDatabase() {

    abstract fun cycleDao(): CycleDao

    abstract fun dailyLogDao(): DailyLogDao
}
