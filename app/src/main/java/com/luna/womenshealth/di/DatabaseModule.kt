package com.luna.womenshealth.di

import android.content.Context
import androidx.room.Room
import com.luna.womenshealth.data.local.LunaDatabase
import com.luna.womenshealth.data.local.dao.CycleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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
        ).build()
    }

    @Provides
    fun provideCycleDao(
        database: LunaDatabase
    ): CycleDao {
        return database.cycleDao()
    }
}